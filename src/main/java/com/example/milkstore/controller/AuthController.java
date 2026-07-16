package com.example.milkstore.controller;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import com.example.milkstore.dto.LoginRequest;
import com.example.milkstore.dto.RegisterRequest;
import com.example.milkstore.entity.User;
import com.example.milkstore.repository.UserRepository;
import com.example.milkstore.security.JwtService;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtService jwtService;

    // ---------------- REGISTER ----------------

    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody RegisterRequest request) {

        if (userRepository.existsByEmail(request.getEmail())) {
            return ResponseEntity.badRequest().body("Email already exists");
        }

        User user = new User();

        user.setName(request.getName());
        user.setEmail(request.getEmail());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setPhone(request.getPhone());
        user.setAddress(request.getAddress());

        user.setWallet(0.0);
        user.setRole("USER");
        user.setActive(true);
        user.setCreatedAt(LocalDateTime.now());

        userRepository.save(user);

        return ResponseEntity.ok(
                Map.of(
                        "message", "User Registered Successfully",
                        "userId", user.getId(),
                        "name", user.getName(),
                        "email", user.getEmail()));
    }

    // ---------------- USER LOGIN ----------------

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest request) {

        Optional<User> optionalUser = userRepository.findByEmail(request.getEmail());

        if (optionalUser.isEmpty()) {
            return ResponseEntity.badRequest().body("User not found");
        }

        User user = optionalUser.get();

        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            return ResponseEntity.badRequest().body("Invalid Password");
        }

        // Only USER can login here
        if (!"USER".equals(user.getRole())) {
            return ResponseEntity.status(403)
                    .body("Please login using /api/admin/login");
        }

        // Generate JWT Token
        String token = jwtService.generateToken(user);

        return ResponseEntity.ok(
                Map.of(
                        "message", "User Login Successful",
                        "token", token,
                        "userId", user.getId(),
                        "name", user.getName(),
                        "email", user.getEmail(),
                        "wallet", user.getWallet(),
                        "role", user.getRole()));
    }
}