package com.gamit.MoneyJug.DTOs;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
public class SavingsDTO {
    private Long id;
    private String name;
    private BigDecimal currentAmount;
    private BigDecimal goalAmount;
    private Boolean isBroken;   
    private Boolean isFinished; 
    private Long walletId;
    private Long designId;
    private String designPath;
    private Integer slot;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}