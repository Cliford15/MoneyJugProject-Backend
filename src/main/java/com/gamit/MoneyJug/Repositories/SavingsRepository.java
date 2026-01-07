package com.gamit.MoneyJug.Repositories;

import com.gamit.MoneyJug.Models.Savings;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SavingsRepository extends JpaRepository<Savings, Long> {
	java.util.List<com.gamit.MoneyJug.Models.Savings> findByWalletId(Long walletId);
}
