package com.example.massage.service;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.example.massage.common.BusinessException;
import com.example.massage.dto.CreateOrderRequest;
import com.example.massage.dto.OrderItemRequest;
import com.example.massage.dto.PayOrderRequest;
import com.example.massage.entity.CashierOrder;
import com.example.massage.entity.CashierOrderItem;
import com.example.massage.entity.Member;
import com.example.massage.entity.MemberBalanceLog;
import com.example.massage.entity.PaymentRecord;
import com.example.massage.entity.Room;
import com.example.massage.entity.ServiceItem;
import com.example.massage.entity.Technician;
import com.example.massage.mapper.CashierOrderItemMapper;
import com.example.massage.mapper.CashierOrderMapper;
import com.example.massage.mapper.MemberBalanceLogMapper;
import com.example.massage.mapper.MemberMapper;
import com.example.massage.mapper.PaymentRecordMapper;
import com.example.massage.mapper.RoomMapper;
import com.example.massage.mapper.ServiceItemMapper;
import com.example.massage.mapper.TechnicianMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;

@Service
@RequiredArgsConstructor
public class OrderService {
    private final CashierOrderMapper orderMapper;
    private final CashierOrderItemMapper orderItemMapper;
    private final ServiceItemMapper serviceItemMapper;
    private final RoomMapper roomMapper;
    private final TechnicianMapper technicianMapper;
    private final MemberMapper memberMapper;
    private final PaymentRecordMapper paymentRecordMapper;
    private final MemberBalanceLogMapper memberBalanceLogMapper;

    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> createOrder(CreateOrderRequest request) {
        LocalDateTime now = LocalDateTime.now();
        Room room = requireFreeRoom(request.getRoomId());
        Technician technician = requireOnDutyTechnician(request.getTechnicianId());
        Member member = request.getMemberId() == null ? null : memberMapper.selectById(request.getMemberId());
        if (request.getMemberId() != null && member == null) {
            throw new BusinessException("会员不存在");
        }

        List<CashierOrderItem> orderItems = new ArrayList<>();
        BigDecimal totalAmount = BigDecimal.ZERO;
        for (OrderItemRequest itemRequest : request.getItems()) {
            int quantity = itemRequest.getQuantity() == null ? 1 : itemRequest.getQuantity();
            if (quantity <= 0) {
                throw new BusinessException("项目数量必须大于0");
            }
            ServiceItem serviceItem = serviceItemMapper.selectById(itemRequest.getServiceItemId());
            if (serviceItem == null || serviceItem.getStatus() == null || serviceItem.getStatus() != 1) {
                throw new BusinessException("服务项目不可用");
            }
            BigDecimal lineAmount = serviceItem.getPrice().multiply(BigDecimal.valueOf(quantity));
            totalAmount = totalAmount.add(lineAmount);

            CashierOrderItem orderItem = new CashierOrderItem();
            orderItem.setServiceItemId(serviceItem.getId());
            orderItem.setServiceName(serviceItem.getName());
            orderItem.setUnitPrice(serviceItem.getPrice());
            orderItem.setQuantity(quantity);
            orderItem.setDurationMinutes(serviceItem.getDurationMinutes());
            orderItem.setLineAmount(lineAmount);
            orderItem.setCreateTime(now);
            orderItems.add(orderItem);
        }

        BigDecimal discountAmount = request.getDiscountAmount() == null ? BigDecimal.ZERO : request.getDiscountAmount();
        if (discountAmount.compareTo(BigDecimal.ZERO) < 0 || discountAmount.compareTo(totalAmount) > 0) {
            throw new BusinessException("优惠金额不正确");
        }

        CashierOrder order = new CashierOrder();
        order.setOrderNo(buildOrderNo(now));
        order.setMemberId(member == null ? null : member.getId());
        order.setMemberName(member == null ? null : member.getName());
        order.setRoomId(room.getId());
        order.setRoomName(room.getName());
        order.setTechnicianId(technician.getId());
        order.setTechnicianName(technician.getName());
        order.setStatus("UNPAID");
        order.setTotalAmount(totalAmount);
        order.setDiscountAmount(discountAmount);
        order.setPayableAmount(totalAmount.subtract(discountAmount));
        order.setPaidAmount(BigDecimal.ZERO);
        order.setRemark(request.getRemark());
        order.setCreatedAt(now);
        order.setCreateTime(now);
        order.setUpdateTime(now);
        orderMapper.insert(order);

        for (CashierOrderItem orderItem : orderItems) {
            orderItem.setOrderId(order.getId());
            orderItemMapper.insert(orderItem);
        }

        room.setStatus("USING");
        room.setCurrentOrderId(order.getId());
        room.setUpdateTime(now);
        roomMapper.updateById(room);

        technician.setStatus("BUSY");
        technician.setUpdateTime(now);
        technicianMapper.updateById(technician);
        return detail(order.getId());
    }

    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> payOrder(Long id, PayOrderRequest request) {
        CashierOrder order = orderMapper.selectById(id);
        if (order == null) {
            throw new BusinessException("订单不存在");
        }
        if (!"UNPAID".equals(order.getStatus())) {
            throw new BusinessException("只有待支付订单可以收款");
        }

        LocalDateTime now = LocalDateTime.now();
        BigDecimal payableAmount = order.getPayableAmount();
        BigDecimal receivedAmount = request.getReceivedAmount() == null ? payableAmount : request.getReceivedAmount();
        if (receivedAmount.compareTo(payableAmount) < 0) {
            throw new BusinessException("实收金额不能小于应收金额");
        }

        String paymentMethod = request.getPaymentMethod().trim().toUpperCase();
        if ("MEMBER_BALANCE".equals(paymentMethod)) {
            payByMemberBalance(order, payableAmount, now);
        } else if (order.getMemberId() != null) {
            increaseMemberConsume(order.getMemberId(), payableAmount, now);
        }

        order.setStatus("PAID");
        order.setPaidAmount(payableAmount);
        order.setPaymentMethod(paymentMethod);
        order.setPaidAt(now);
        order.setUpdateTime(now);
        orderMapper.updateById(order);

        PaymentRecord paymentRecord = new PaymentRecord();
        paymentRecord.setOrderId(order.getId());
        paymentRecord.setOrderNo(order.getOrderNo());
        paymentRecord.setMemberId(order.getMemberId());
        paymentRecord.setAmount(payableAmount);
        paymentRecord.setPaymentMethod(paymentMethod);
        paymentRecord.setOperatorName(StringUtils.hasText(request.getOperatorName()) ? request.getOperatorName() : "cashier");
        paymentRecord.setPaidAt(now);
        paymentRecord.setRemark(request.getRemark());
        paymentRecordMapper.insert(paymentRecord);

        releaseResource(order, now);
        return detail(order.getId());
    }

    @Transactional(rollbackFor = Exception.class)
    public void cancelOrder(Long id) {
        CashierOrder order = orderMapper.selectById(id);
        if (order == null) {
            throw new BusinessException("订单不存在");
        }
        if (!"UNPAID".equals(order.getStatus())) {
            throw new BusinessException("只有待支付订单可以取消");
        }

        LocalDateTime now = LocalDateTime.now();
        order.setStatus("CANCELED");
        order.setUpdateTime(now);
        orderMapper.updateById(order);
        releaseResource(order, now);
    }

    public Map<String, Object> detail(Long id) {
        CashierOrder order = orderMapper.selectById(id);
        if (order == null) {
            throw new BusinessException("订单不存在");
        }
        List<CashierOrderItem> items = orderItemMapper.selectList(
                Wrappers.<CashierOrderItem>lambdaQuery().eq(CashierOrderItem::getOrderId, id)
        );
        Map<String, Object> detail = new HashMap<>();
        detail.put("order", order);
        detail.put("items", items);
        return detail;
    }

    private Room requireFreeRoom(Long roomId) {
        Room room = roomMapper.selectById(roomId);
        if (room == null) {
            throw new BusinessException("房间不存在");
        }
        if (!"FREE".equals(room.getStatus())) {
            throw new BusinessException("房间不是空闲状态");
        }
        return room;
    }

    private Technician requireOnDutyTechnician(Long technicianId) {
        Technician technician = technicianMapper.selectById(technicianId);
        if (technician == null) {
            throw new BusinessException("技师不存在");
        }
        if (!"ON_DUTY".equals(technician.getStatus())) {
            throw new BusinessException("技师不是可接单状态");
        }
        return technician;
    }

    private void payByMemberBalance(CashierOrder order, BigDecimal amount, LocalDateTime now) {
        if (order.getMemberId() == null) {
            throw new BusinessException("散客订单不能使用会员余额");
        }
        Member member = memberMapper.selectById(order.getMemberId());
        if (member == null) {
            throw new BusinessException("会员不存在");
        }
        BigDecimal balance = safe(member.getBalance());
        if (balance.compareTo(amount) < 0) {
            throw new BusinessException("会员余额不足");
        }
        BigDecimal balanceAfter = balance.subtract(amount);
        member.setBalance(balanceAfter);
        member.setTotalConsume(safe(member.getTotalConsume()).add(amount));
        member.setUpdateTime(now);
        memberMapper.updateById(member);

        MemberBalanceLog log = new MemberBalanceLog();
        log.setMemberId(member.getId());
        log.setChangeType("CONSUME");
        log.setAmount(amount.negate());
        log.setBalanceAfter(balanceAfter);
        log.setRelatedOrderId(order.getId());
        log.setRemark("order=" + order.getOrderNo());
        log.setCreateTime(now);
        memberBalanceLogMapper.insert(log);
    }

    private void increaseMemberConsume(Long memberId, BigDecimal amount, LocalDateTime now) {
        Member member = memberMapper.selectById(memberId);
        if (member == null) {
            return;
        }
        member.setTotalConsume(safe(member.getTotalConsume()).add(amount));
        member.setUpdateTime(now);
        memberMapper.updateById(member);
    }

    private void releaseResource(CashierOrder order, LocalDateTime now) {
        Room room = roomMapper.selectById(order.getRoomId());
        if (room != null) {
            roomMapper.update(null, Wrappers.<Room>lambdaUpdate()
                    .set(Room::getStatus, "CLEANING")
                    .set(Room::getCurrentOrderId, null)
                    .set(Room::getUpdateTime, now)
                    .eq(Room::getId, room.getId()));
        }
        Technician technician = technicianMapper.selectById(order.getTechnicianId());
        if (technician != null) {
            technician.setStatus("ON_DUTY");
            technician.setUpdateTime(now);
            technicianMapper.updateById(technician);
        }
    }

    private String buildOrderNo(LocalDateTime now) {
        return "MO" + now.format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"))
                + ThreadLocalRandom.current().nextInt(100, 1000);
    }

    private BigDecimal safe(BigDecimal value) {
        return value == null ? BigDecimal.ZERO : value;
    }
}
