package com.gamit.MoneyJug.DTOs;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
public class UserDTO {
    private Long id;
    private String userName;
    private String firstName;
    private String middleName;
    private String lastName;
    private String email;

    private Long walletId;      
    private BigDecimal walletBalance;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}