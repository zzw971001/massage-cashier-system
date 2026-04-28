package com.example.massage.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("member_balance_log")
public class MemberBalanceLog {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long memberId;
    private String changeType;
    private BigDecimal amount;
    private BigDecimal balanceAfter;
    private Long relatedOrderId;
    private String remark;
    private LocalDateTime createTime;
}
