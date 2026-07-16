package com.example.milkstore.controller;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import com.example.milkstore.dto.LoginRequest;
import com.example.milkstore.entity.User;
import com.example.milkstore.repository.UserRepository;
import com.example.milkstore.security.JwtService;
import com.example.milkstore.service.MilkService;

@RestController
@RequestMapping("/api/admin")
public class AdminController {


    @Autowired
    private UserRepository userRepository;


    @Autowired
    private PasswordEncoder passwordEncoder;


    @Autowired
    private JwtService jwtService;


    @Autowired
    private MilkService milkService;



    // ================= ADMIN LOGIN =================

    @PostMapping("/login")
    public ResponseEntity<?> adminLogin(
            @RequestBody LoginRequest request) {


        Optional<User> optionalUser =
                userRepository.findByEmail(request.getEmail());


        if(optionalUser.isEmpty()) {

            return ResponseEntity
                    .badRequest()
                    .body("Admin not found");
        }


        User admin = optionalUser.get();



        if(!passwordEncoder.matches(
                request.getPassword(),
                admin.getPassword())) {


            return ResponseEntity
                    .badRequest()
                    .body("Invalid Password");
        }



        // Check ADMIN role

        if(!"ADMIN".equals(admin.getRole())) {

            return ResponseEntity
                    .status(403)
                    .body("Access Denied. Not an Admin.");
        }



        String token =
                jwtService.generateToken(admin);



        return ResponseEntity.ok(
                Map.of(
                "message","Admin Login Successful",
                "token",token,
                "userId",admin.getId(),
                "name",admin.getName(),
                "email",admin.getEmail(),
                "wallet",admin.getWallet(),
                "role",admin.getRole()
                )
        );

    }






}