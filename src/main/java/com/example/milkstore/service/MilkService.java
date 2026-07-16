package com.example.milkstore.service;

import java.util.List;

import com.example.milkstore.entity.User;

public interface MilkService {


    // Register User
    User register(User u);



    // Add Money using User Name
    User addMoney(String userName, Double amt);



    // Buy Product using User Name and Product Name
    String buy(String userName, String productName, int qty);



    // Get Wallet using Email
    Double getWalletByEmail(String email);



    // Get All Users
    List<User> getAllUsers();

}