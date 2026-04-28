package com.example.massage.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("cashier_order_item")
public class CashierOrderItem {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long orderId;
    private Long serviceItemId;
    private String serviceName;
    private BigDecimal unitPrice;
    private Integer quantity;
    private Integer durationMinutes;
    private BigDecimal lineAmount;
    private LocalDateTime createTime;
}
