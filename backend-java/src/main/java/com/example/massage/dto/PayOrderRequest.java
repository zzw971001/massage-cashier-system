package com.example.massage.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import java.math.BigDecimal;

@Data
public class PayOrderRequest {
    @NotBlank
    private String paymentMethod;

    private BigDecimal receivedAmount;
    private String operatorName;
    private String remark;
}
