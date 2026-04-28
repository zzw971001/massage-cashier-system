package com.example.massage.dto;

import lombok.Data;

import javax.validation.constraints.Min;
import javax.validation.constraints.NotNull;

@Data
public class OrderItemRequest {
    @NotNull
    private Long serviceItemId;

    @Min(1)
    private Integer quantity;
}
