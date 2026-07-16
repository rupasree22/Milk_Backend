package com.example.milkstore.service;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.example.milkstore.entity.Orders;
import com.example.milkstore.entity.Product;
import com.example.milkstore.entity.User;
import com.example.milkstore.repository.OrderRepository;
import com.example.milkstore.repository.ProductRepository;
import com.example.milkstore.repository.UserRepository;


@Service
public class MilkServiceImpl implements MilkService {


    @Autowired
    private UserRepository userRepo;


    @Autowired
    private ProductRepository productRepo;


    @Autowired
    private OrderRepository orderRepo;




    // ---------------- REGISTER USER ----------------

    @Override
    public User register(User u) {


        u.setRole("USER");

        u.setWallet(0.0);


        return userRepo.save(u);

    }





 // ---------------- ADD MONEY BY USER NAME ----------------

    @Override
    public User addMoney(String userName, Double amt) {


        User user = userRepo.findByName(userName)
                .orElseThrow(() ->
                new RuntimeException(
                "User Not Found : " + userName));


        user.setWallet(
                user.getWallet() + amt
        );


        return userRepo.save(user);

    }





    // ---------------- BUY PRODUCT BY NAME ----------------

    @Override
    public String buy(
            String userName,
            String productName,
            int qty) {



        // Find user by name

        User user = userRepo.findByName(userName)
                .orElseThrow(() ->
                new RuntimeException(
                "User Not Found : " + userName));




        // Find product by name

        Product product = productRepo.findByName(productName)
                .orElseThrow(() ->
                new RuntimeException(
                "Product Not Found : " + productName));





        double total =
                product.getPrice() * qty;





        // Check wallet balance

        if(user.getWallet() < total) {

            return "Insufficient Wallet Balance";
        }





        // Check stock

        if(product.getStock() < qty) {

            return "Product Out Of Stock";
        }





        // Deduct money

        user.setWallet(
                user.getWallet() - total
        );





        // Reduce stock

        product.setStock(
                product.getStock() - qty
        );





        userRepo.save(user);

        productRepo.save(product);





        // Save order

        Orders order = new Orders();


        order.setUser(user);


        order.setProductId(
                product.getId()
        );


        order.setQty(qty);


        order.setTotal(total);


        order.setOrderDate(
                LocalDateTime.now()
        );



        orderRepo.save(order);



        return "Product Purchased Successfully";

    }







    // ---------------- GET WALLET BY EMAIL ----------------

    @Override
    public Double getWalletByEmail(String email) {


        System.out.println(
                "Searching Email : " + email);



        User user = userRepo.findByEmail(email)
                .orElseThrow(() ->
                new RuntimeException(
                "User Not Found : " + email));



        return user.getWallet();

    }







    // ---------------- GET ALL USERS ----------------

    @Override
    public List<User> getAllUsers() {


        return userRepo.findAll();

    }

}