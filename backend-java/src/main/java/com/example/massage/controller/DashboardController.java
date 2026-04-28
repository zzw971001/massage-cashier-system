package com.example.massage.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.example.massage.common.R;
import com.example.massage.entity.CashierOrder;
import com.example.massage.entity.Member;
import com.example.massage.entity.Room;
import com.example.massage.entity.Technician;
import com.example.massage.mapper.CashierOrderMapper;
import com.example.massage.mapper.MemberMapper;
import com.example.massage.mapper.RoomMapper;
import com.example.massage.mapper.TechnicianMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/dashboard")
public class DashboardController {
    private final CashierOrderMapper orderMapper;
    private final MemberMapper memberMapper;
    private final RoomMapper roomMapper;
    private final TechnicianMapper technicianMapper;

    @GetMapping("/summary")
    public R<Map<String, Object>> summary() {
        LocalDateTime dayStart = LocalDate.now().atStartOfDay();
        LocalDateTime dayEnd = dayStart.plusDays(1);

        Map<String, Object> data = new HashMap<>();
        data.put("todayRevenue", sumPayable(dayStart, dayEnd));
        data.put("todayOrderCount", orderMapper.selectCount(Wrappers.<CashierOrder>lambdaQuery()
                .eq(CashierOrder::getStatus, "PAID")
                .ge(CashierOrder::getPaidAt, dayStart)
                .lt(CashierOrder::getPaidAt, dayEnd)));
        data.put("unpaidOrderCount", orderMapper.selectCount(Wrappers.<CashierOrder>lambdaQuery()
                .eq(CashierOrder::getStatus, "UNPAID")));
        data.put("memberCount", memberMapper.selectCount(Wrappers.<Member>lambdaQuery().eq(Member::getStatus, 1)));
        data.put("freeRoomCount", roomMapper.selectCount(Wrappers.<Room>lambdaQuery().eq(Room::getStatus, "FREE")));
        data.put("busyRoomCount", roomMapper.selectCount(Wrappers.<Room>lambdaQuery().eq(Room::getStatus, "USING")));
        data.put("availableTechnicianCount", technicianMapper.selectCount(Wrappers.<Technician>lambdaQuery()
                .eq(Technician::getStatus, "ON_DUTY")));
        return R.ok(data);
    }

    private BigDecimal sumPayable(LocalDateTime start, LocalDateTime end) {
        QueryWrapper<CashierOrder> wrapper = new QueryWrapper<CashierOrder>()
                .select("COALESCE(SUM(payable_amount), 0) AS total")
                .eq("status", "PAID")
                .ge("paid_at", start)
                .lt("paid_at", end);
        List<Map<String, Object>> rows = orderMapper.selectMaps(wrapper);
        if (rows.isEmpty() || rows.get(0).get("total") == null) {
            return BigDecimal.ZERO;
        }
        return new BigDecimal(rows.get(0).get("total").toString());
    }
}
