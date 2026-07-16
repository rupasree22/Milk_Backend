package com.example.milkstore.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import com.example.milkstore.entity.Product;
import com.example.milkstore.entity.User;
import com.example.milkstore.repository.ProductRepository;
import com.example.milkstore.repository.UserRepository;
import com.example.milkstore.service.MilkService;


@RestController
@RequestMapping("/api")
public class MilkController {


    @Autowired
    private MilkService service;


    @Autowired
    private ProductRepository productRepo;


    @Autowired
    private UserRepository userRepo;


 // ---------------- ADD MONEY BY USER NAME ----------------

    @PostMapping("/add-money")
    public User addMoney(
            @RequestParam String userName,
            @RequestParam Double amt) {

        return service.addMoney(userName, amt);
    }



    // ---------------- BUY PRODUCT BY NAME ----------------

    @PostMapping("/buy")
    public String buy(
            @RequestParam String userName,
            @RequestParam String productName,
            @RequestParam int qty) {


        return service.buy(
                userName,
                productName,
                qty
        );
    }





    // ---------------- ADD PRODUCT ----------------

    @PostMapping("/products")
    public Product addProduct(
            @RequestBody Product product) {


        product.setId(null);

        return productRepo.save(product);
    }





    // ---------------- GET ALL PRODUCTS ----------------

    @GetMapping("/products")
    public List<Product> getAllProducts() {

        return productRepo.findAll();
    }




 // ---------------- DELETE PRODUCT BY NAME ----------------

    @DeleteMapping("/products/{name}")
    public String deleteProduct(
            @PathVariable String name) {


        Product product = productRepo.findByName(name)
                .orElse(null);


        if (product == null) {

            return "Product Not Found";
        }


        productRepo.delete(product);


        return "Product Deleted Successfully";
    }




    // ---------------- GET WALLET BY EMAIL ----------------

    @GetMapping("/wallet")
    public Double getWallet(
            @RequestParam String email) {


        return service.getWalletByEmail(email);
    }





    // ---------------- GET ALL USERS (ADMIN) ----------------

    @GetMapping("/users")
    public List<User> getAllUsers() {

        return service.getAllUsers();
    }





    // ---------------- DELETE USER BY NAME (ADMIN) ----------------

    @DeleteMapping("/users/{name}")
    public String deleteUser(
            @PathVariable String name) {


        User user = userRepo.findByName(name)
                .orElse(null);



        if(user == null) {

            return "User Not Found";
        }



        // Prevent deleting admin account

        if("ADMIN".equals(user.getRole())) {

            return "Admin user cannot be deleted";
        }



        userRepo.delete(user);



        return "User Deleted Successfully";
    }

}