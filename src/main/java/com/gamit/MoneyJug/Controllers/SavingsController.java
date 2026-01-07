package com.gamit.MoneyJug.Controllers;

import com.gamit.MoneyJug.DTOs.SavingsDTO;
import com.gamit.MoneyJug.Requests.CreateSavingsRequest;
import com.gamit.MoneyJug.Services.SavingsService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.math.BigDecimal;
import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/savings")
@RequiredArgsConstructor
public class SavingsController {

    private final SavingsService savingsService;

    @PostMapping
    public ResponseEntity<SavingsDTO> createSavings(@Valid @RequestBody CreateSavingsRequest request) {
        SavingsDTO createdSavings = savingsService.createSavings(request);
        URI location = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(createdSavings.getId())
                .toUri();
        return ResponseEntity.created(location).body(createdSavings);
    }

    @GetMapping
    public ResponseEntity<List<SavingsDTO>> getAllSavings() {
        return ResponseEntity.ok(savingsService.getAllSavings());
    }

    @GetMapping("/wallet/{walletId}")
    public ResponseEntity<List<SavingsDTO>> getSavingsByWallet(@PathVariable Long walletId) {
        return ResponseEntity.ok(savingsService.getSavingsByWalletId(walletId));
    }

    @GetMapping("/{id}")
    public ResponseEntity<SavingsDTO> getSavings(@PathVariable Long id) {
        return ResponseEntity.ok(savingsService.getSavingsById(id));
    }

    @PostMapping("/{id}/deposit")
    public ResponseEntity<SavingsDTO> deposit(
            @PathVariable Long id,
            @RequestParam BigDecimal amount
    ) {
        return ResponseEntity.ok(savingsService.depositToSavings(id, amount));
    }

    @PostMapping("/{id}/break")
    public ResponseEntity<SavingsDTO> breakSavings(@PathVariable Long id) {
        return ResponseEntity.ok(savingsService.breakSavings(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<SavingsDTO> updateSavings(@PathVariable Long id, @RequestBody com.gamit.MoneyJug.Requests.UpdateSavingsRequest request) {
        return ResponseEntity.ok(savingsService.updateSavings(id, request));
    }
}   