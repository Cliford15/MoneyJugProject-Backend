package com.gamit.MoneyJug.DTOs;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
public class WalletDTO {

    private Long id;
    private BigDecimal balance;
    private Long userId;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}