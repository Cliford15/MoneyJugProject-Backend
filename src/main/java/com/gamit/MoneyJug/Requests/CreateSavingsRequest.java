package com.gamit.MoneyJug.Requests;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
public class CreateSavingsRequest {

    @NotBlank(message = "Savings name is required")
    private String name;

    @NotNull(message = "Goal amount is required")
    @Positive(message = "Goal amount must be greater than zero")
    private BigDecimal goalAmount;

    @NotNull(message = "Wallet ID is required")
    private Long walletId;

    private Long designId;
    private Integer slot;
}