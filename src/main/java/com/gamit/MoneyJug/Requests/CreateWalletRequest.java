package com.gamit.MoneyJug.Requests;

import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CreateWalletRequest {
    @NotNull
    private Long userId;
    private BigDecimal balance; 
}