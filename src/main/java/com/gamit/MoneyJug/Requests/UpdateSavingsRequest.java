package com.gamit.MoneyJug.Requests;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
public class UpdateSavingsRequest {
    private String name;
    private BigDecimal goalAmount;
    private Boolean isFinished;
}