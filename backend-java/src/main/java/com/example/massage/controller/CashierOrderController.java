package com.example.massage.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.massage.common.R;
import com.example.massage.dto.CreateOrderRequest;
import com.example.massage.dto.PayOrderRequest;
import com.example.massage.entity.CashierOrder;
import com.example.massage.mapper.CashierOrderMapper;
import com.example.massage.service.OrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;
import java.util.Map;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/orders")
public class CashierOrderController {
    private final CashierOrderMapper orderMapper;
    private final OrderService orderService;

    @GetMapping
    public R<IPage<CashierOrder>> page(@RequestParam(defaultValue = "1") long current,
                                       @RequestParam(defaultValue = "20") long size,
                                       @RequestParam(required = false) String status,
                                       @RequestParam(required = false) String keyword) {
        IPage<CashierOrder> page = orderMapper.selectPage(new Page<>(current, size),
                Wrappers.<CashierOrder>lambdaQuery()
                        .eq(StringUtils.hasText(status), CashierOrder::getStatus, status)
                        .and(StringUtils.hasText(keyword), q -> q.like(CashierOrder::getOrderNo, keyword)
                                .or().like(CashierOrder::getMemberName, keyword)
                                .or().like(CashierOrder::getRoomName, keyword)
                                .or().like(CashierOrder::getTechnicianName, keyword))
                        .orderByDesc(CashierOrder::getId));
        return R.ok(page);
    }

    @GetMapping("/{id}")
    public R<Map<String, Object>> detail(@PathVariable Long id) {
        return R.ok(orderService.detail(id));
    }

    @PostMapping
    public R<Map<String, Object>> create(@Valid @RequestBody CreateOrderRequest request) {
        return R.ok(orderService.createOrder(request));
    }

    @PostMapping("/{id}/pay")
    public R<Map<String, Object>> pay(@PathVariable Long id, @Valid @RequestBody PayOrderRequest request) {
        return R.ok(orderService.payOrder(id, request));
    }

    @PostMapping("/{id}/cancel")
    public R<Void> cancel(@PathVariable Long id) {
        orderService.cancelOrder(id);
        return R.ok();
    }
}
