package com.gamit.MoneyJug.Services;

import com.gamit.MoneyJug.DTOs.SavingsDTO;
import com.gamit.MoneyJug.Exception.BusinessException;
import com.gamit.MoneyJug.Exception.ResourceNotFoundException;
import com.gamit.MoneyJug.Models.Design;
import com.gamit.MoneyJug.Models.Savings;
import com.gamit.MoneyJug.Models.Wallet;
import com.gamit.MoneyJug.Repositories.DesignRepository;
import com.gamit.MoneyJug.Repositories.SavingsRepository;
import com.gamit.MoneyJug.Repositories.WalletRepository;
import com.gamit.MoneyJug.Requests.CreateSavingsRequest;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ThreadLocalRandom;

@Service
@Transactional
public class SavingsService {

    private final SavingsRepository savingsRepository;
    private final WalletRepository walletRepository;
    private final DesignRepository designRepository;
    private final WalletService walletService;

    public SavingsService(SavingsRepository savingsRepository,
                          WalletRepository walletRepository,
                          DesignRepository designRepository,
                          WalletService walletService) {
        this.savingsRepository = savingsRepository;
        this.walletRepository = walletRepository;
        this.designRepository = designRepository;
        this.walletService = walletService;
    }

    public SavingsDTO createSavings(CreateSavingsRequest request) {
        Wallet wallet = walletRepository.findById(request.getWalletId())
                .orElseThrow(() -> new ResourceNotFoundException("Wallet not found"));
        Design design = null;
        if (request.getDesignId() != null) {
            design = designRepository.findById(request.getDesignId())
                    .orElseThrow(() -> new ResourceNotFoundException("Design not found"));
        } else {
            long count = designRepository.count();
            if (count == 0) {
                throw new BusinessException("No designs available");
            }
            
            int idx = ThreadLocalRandom.current().nextInt((int) count);
            Pageable p = PageRequest.of(idx, 1);
            List<Design> page = designRepository.findAll(p).getContent();
            if (page.isEmpty()) throw new BusinessException("No designs available");
            design = page.get(0);
        }

        Savings savings = new Savings();
        savings.setName(request.getName());
        savings.setSlot(request.getSlot());
        savings.setCurrentAmount(Optional.ofNullable(savings.getCurrentAmount()).orElse(BigDecimal.ZERO));
        savings.setGoalAmount(request.getGoalAmount());
        savings.setWallet(wallet);
        savings.setDesign(design);
        savings.setIsBroken(false);
        savings.setIsFinished(false);

        Savings saved = savingsRepository.save(savings);
        
        if (wallet.getSavingsList() != null) {
            wallet.getSavingsList().add(saved);
        }
        return mapToDTO(saved);
    }

    public SavingsDTO depositToSavings(Long id, BigDecimal amount) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Deposit amount must be greater than zero");
        }
        Savings savings = savingsRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Savings not found"));

        if (savings.getIsBroken()) {
            throw new RuntimeException("Cannot deposit to a broken savings");
        }

        if (savings.getCurrentAmount() == null) {
            savings.setCurrentAmount(BigDecimal.ZERO);
        }

        // withdraw from wallet first to ensure sufficient funds and persist change
        if (savings.getWallet() == null) throw new ResourceNotFoundException("Associated wallet not found");
        // this will throw BusinessException on insufficient funds
        walletService.withdraw(savings.getWallet().getId(), amount);

        // add to savings
        savings.setCurrentAmount(savings.getCurrentAmount().add(amount));

        if (savings.getGoalAmount() != null && savings.getCurrentAmount().compareTo(savings.getGoalAmount()) >= 0) {
            savings.setIsFinished(true);
        }

        return mapToDTO(savingsRepository.save(savings));
    }

    public SavingsDTO breakSavings(Long id) {
        Savings savings = savingsRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Savings not found"));
        // return funds to wallet if any
        if (savings.getCurrentAmount() != null && savings.getCurrentAmount().compareTo(java.math.BigDecimal.ZERO) > 0) {
            if (savings.getWallet() != null) {
                walletService.deposit(savings.getWallet().getId(), savings.getCurrentAmount());
            }
            savings.setCurrentAmount(java.math.BigDecimal.ZERO);
        }

        savings.setIsBroken(true);
        return mapToDTO(savingsRepository.save(savings));
    }

    public SavingsDTO updateSavings(Long id, com.gamit.MoneyJug.Requests.UpdateSavingsRequest request) {
        Savings savings = savingsRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Savings not found"));

        if (request.getName() != null) savings.setName(request.getName());
        if (request.getGoalAmount() != null) savings.setGoalAmount(request.getGoalAmount());
        if (request.getIsFinished() != null) savings.setIsFinished(request.getIsFinished());

        // If marked finished and current amount is less than goal, optionally set currentAmount to goal
        if (Boolean.TRUE.equals(request.getIsFinished()) && savings.getGoalAmount() != null) {
            if (savings.getCurrentAmount() == null) savings.setCurrentAmount(java.math.BigDecimal.ZERO);
            if (savings.getCurrentAmount().compareTo(savings.getGoalAmount()) < 0) {
                savings.setCurrentAmount(savings.getGoalAmount());
            }
        }

        return mapToDTO(savingsRepository.save(savings));
    }

    @Transactional(readOnly = true)
    public SavingsDTO getSavingsById(Long id) {
        Savings savings = savingsRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Savings not found"));
        return mapToDTO(savings);
    }

    @Transactional(readOnly = true)
    public List<SavingsDTO> getAllSavings() {
        return savingsRepository.findAll()
                .stream()
                .map(this::mapToDTO)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<SavingsDTO> getSavingsByWalletId(Long walletId) {
        return savingsRepository.findByWalletId(walletId).stream().map(this::mapToDTO).toList();
    }

    private SavingsDTO mapToDTO(Savings savings) {
        SavingsDTO dto = new SavingsDTO();
        dto.setId(savings.getId());
        dto.setName(savings.getName());
        dto.setCurrentAmount(savings.getCurrentAmount() == null ? java.math.BigDecimal.ZERO : savings.getCurrentAmount());
        dto.setGoalAmount(savings.getGoalAmount());
        dto.setIsBroken(savings.getIsBroken());
        dto.setIsFinished(savings.getIsFinished());
        if (savings.getWallet() != null) dto.setWalletId(savings.getWallet().getId());
        if (savings.getDesign() != null) dto.setDesignId(savings.getDesign().getId());
        if (savings.getDesign() != null) {
            // choose the correct design path based on broken state
            dto.setDesignPath(Boolean.TRUE.equals(savings.getIsBroken()) ? savings.getDesign().getBroken() : savings.getDesign().getFix());
        }
        dto.setCreatedAt(savings.getCreatedAt());
        dto.setUpdatedAt(savings.getUpdatedAt());
        dto.setSlot(savings.getSlot());
        return dto;
    }
}