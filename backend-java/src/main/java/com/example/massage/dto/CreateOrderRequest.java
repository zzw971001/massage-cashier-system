package com.example.massage.dto;

import lombok.Data;

import javax.validation.Valid;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.util.List;

@Data
public class CreateOrderRequest {
    private Long memberId;

    @NotNull
    private Long roomId;

    @NotNull
    private Long technicianId;

    @Valid
    @NotEmpty
    private List<OrderItemRequest> items;

    private BigDecimal discountAmount;
    private String remark;
}
