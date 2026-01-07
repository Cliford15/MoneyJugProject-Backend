package com.gamit.MoneyJug.Controllers;

import com.gamit.MoneyJug.DTOs.WalletDTO;
import com.gamit.MoneyJug.Services.WalletService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.validation.annotation.Validated;

import java.math.BigDecimal;

@RestController
@RequestMapping("/api/wallets")
@Validated
public class WalletController {

    private final WalletService walletService;

    public WalletController(WalletService walletService) {
        this.walletService = walletService;
    }

    @GetMapping("/{walletId}")
    public ResponseEntity<WalletDTO> getWalletById(@PathVariable Long walletId) {
        return ResponseEntity.ok(walletService.getWalletById(walletId));
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<WalletDTO> getWalletByUserId(@PathVariable Long userId) {
        return ResponseEntity.ok(walletService.getWalletByUserId(userId));
    }

    @PostMapping("/{walletId}/deposit")
    public ResponseEntity<WalletDTO> deposit(
            @PathVariable Long walletId,
            @RequestParam @jakarta.validation.constraints.Positive(message = "Deposit amount must be greater than zero") BigDecimal amount
    ) {
        return ResponseEntity.ok(walletService.deposit(walletId, amount));
    }

    @PostMapping("/{walletId}/withdraw")
    public ResponseEntity<WalletDTO> withdraw(
            @PathVariable Long walletId,
            @RequestParam @jakarta.validation.constraints.Positive(message = "Withdraw amount must be greater than zero") BigDecimal amount
    ) {
        return ResponseEntity.ok(walletService.withdraw(walletId, amount));
    }
}