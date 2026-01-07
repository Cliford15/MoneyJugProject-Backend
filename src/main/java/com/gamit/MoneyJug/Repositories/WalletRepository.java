package com.gamit.MoneyJug.Repositories;

import com.gamit.MoneyJug.Models.Wallet;
import org.springframework.data.jpa.repository.JpaRepository;

public interface WalletRepository extends JpaRepository<Wallet, Long> {
}
