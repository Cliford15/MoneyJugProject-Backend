package com.gamit.MoneyJug.Services;

import com.gamit.MoneyJug.DTOs.WalletDTO;
import com.gamit.MoneyJug.Exception.ResourceNotFoundException;
import com.gamit.MoneyJug.Models.User;
import com.gamit.MoneyJug.Models.Wallet;
import com.gamit.MoneyJug.Repositories.UserRepository;
import com.gamit.MoneyJug.Repositories.WalletRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.dao.OptimisticLockingFailureException;
import com.gamit.MoneyJug.Exception.BusinessException;

import java.math.BigDecimal;

@Service
@Transactional
public class WalletService {

    private final WalletRepository walletRepository;
    private final UserRepository userRepository;

    public WalletService(WalletRepository walletRepository, UserRepository userRepository) {
        this.walletRepository = walletRepository;
        this.userRepository = userRepository;
    }

    private WalletDTO mapToDTO(Wallet wallet) {
        WalletDTO dto = new WalletDTO();
        dto.setId(wallet.getId());
        dto.setBalance(wallet.getBalance());
        
        if (wallet.getUser() != null) {
            dto.setUserId(wallet.getUser().getId());
        }
        dto.setCreatedAt(wallet.getCreatedAt());
        dto.setUpdatedAt(wallet.getUpdatedAt());
        return dto;
    }

    public WalletDTO getWalletById(Long walletId) {
        Wallet wallet = walletRepository.findById(walletId)
                .orElseThrow(() -> new ResourceNotFoundException("Wallet not found"));
        return mapToDTO(wallet);
    }

    public WalletDTO getWalletByUserId(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        Wallet wallet = user.getWallet();
        if (wallet == null) {
            throw new ResourceNotFoundException("Wallet not found for this user");
        }
        return mapToDTO(wallet);
    }

    public WalletDTO deposit(Long walletId, BigDecimal amount) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new BusinessException("Deposit amount must be greater than zero");
        }

        Wallet wallet = walletRepository.findById(walletId)
                .orElseThrow(() -> new ResourceNotFoundException("Wallet not found"));

        // ensure balance is not null
        if (wallet.getBalance() == null) {
            wallet.setBalance(BigDecimal.ZERO);
        }

        wallet.setBalance(wallet.getBalance().add(amount));
        try {
            walletRepository.save(wallet);
        } catch (OptimisticLockingFailureException ex) {
            throw new BusinessException("Wallet was modified concurrently. Please retry the operation.");
        }
        return mapToDTO(wallet);
    }

    public WalletDTO withdraw(Long walletId, BigDecimal amount) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new BusinessException("Withdraw amount must be greater than zero");
        }

        Wallet wallet = walletRepository.findById(walletId)
                .orElseThrow(() -> new ResourceNotFoundException("Wallet not found"));

        if (wallet.getBalance() == null) {
            wallet.setBalance(BigDecimal.ZERO);
        }

        if (wallet.getBalance().compareTo(amount) < 0) {
            throw new BusinessException("Insufficient balance");
        }

        wallet.setBalance(wallet.getBalance().subtract(amount));
        try {
            walletRepository.save(wallet);
        } catch (OptimisticLockingFailureException ex) {
            throw new BusinessException("Wallet was modified concurrently. Please retry the operation.");
        }
        return mapToDTO(wallet);
    }
}