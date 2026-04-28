package com.example.massage.dto;

import lombok.Data;

import javax.validation.constraints.NotNull;
import java.math.BigDecimal;

@Data
public class RechargeRequest {
    @NotNull
    private BigDecimal amount;

    private String paymentMethod;
    private String operatorName;
    private String remark;
}
