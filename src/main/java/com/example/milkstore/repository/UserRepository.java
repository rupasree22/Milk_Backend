package com.example.milkstore.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.milkstore.entity.User;


public interface UserRepository extends JpaRepository<User, Long> {


    // Find user for login
    Optional<User> findByEmail(String email);


    // Check duplicate email during registration
    boolean existsByEmail(String email);


    // Find user by name for delete operation
    Optional<User> findByName(String name);
    

}