package com.gamit.MoneyJug.Repositories;

import com.gamit.MoneyJug.Models.User;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRepository extends JpaRepository<User, Long> {
	boolean existsByEmail(String email);
	boolean existsByUserName(String userName);

	java.util.Optional<com.gamit.MoneyJug.Models.User> findByUserName(String userName);
}
