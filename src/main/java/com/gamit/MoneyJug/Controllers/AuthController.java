package com.gamit.MoneyJug.Controllers;

import com.gamit.MoneyJug.DTOs.UserDTO;
import com.gamit.MoneyJug.Models.User;
import com.gamit.MoneyJug.Repositories.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping({"/api/auth", "/auth"})
@RequiredArgsConstructor
public class AuthController {

    private final UserRepository userRepository;
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody Map<String, String> body) {
        try {
            String username = body.get("username");
            String password = body.get("password");
            if (username == null || password == null) {
                return ResponseEntity.badRequest().body(Map.of("error", "Missing credentials"));
            }

            var opt = userRepository.findByUserName(username);
            if (opt.isEmpty()) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("error", "Invalid credentials"));
            }

            User user = opt.get();
            if (!passwordEncoder.matches(password, user.getPassword())) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("error", "Invalid credentials"));
            }

            UserDTO dto = new UserDTO();
            dto.setId(user.getId());
            dto.setUserName(user.getUserName());
            dto.setFirstName(user.getFirstName());
            dto.setMiddleName(user.getMiddleName());
            dto.setLastName(user.getLastName());
            dto.setEmail(user.getEmail());
            dto.setCreatedAt(user.getCreatedAt());
            dto.setUpdatedAt(user.getUpdatedAt());
            if (user.getWallet() != null) {
                dto.setWalletId(user.getWallet().getId());
                dto.setWalletBalance(user.getWallet().getBalance());
            }

            return ResponseEntity.ok(dto);
        } catch (Exception ex) {
            System.err.println("AuthController.login error: " + ex.getMessage());
            ex.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of("error", "Internal Server Error", "message", ex.getMessage()));
        }
    }
}
