package com.example.milkstore.entity;

import java.time.LocalDateTime;

import jakarta.persistence.*;

@Entity
@Table(name = "orders")
public class Orders {


    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;


    // Link order with User table
    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false)
    private User user;


    private Long productId;


    private Integer qty;


    private Double total;


    @Column(nullable = false)
    private LocalDateTime orderDate;



    // Automatically set order date before insert
    @PrePersist
    public void prePersist() {

        if(orderDate == null) {
            orderDate = LocalDateTime.now();
        }
    }




    // ---------------- Getters & Setters ----------------


    public Long getId() {
        return id;
    }


    public void setId(Long id) {
        this.id = id;
    }



    public User getUser() {
        return user;
    }


    public void setUser(User user) {
        this.user = user;
    }



    public Long getProductId() {
        return productId;
    }


    public void setProductId(Long productId) {
        this.productId = productId;
    }



    public Integer getQty() {
        return qty;
    }


    public void setQty(Integer qty) {
        this.qty = qty;
    }



    public Double getTotal() {
        return total;
    }


    public void setTotal(Double total) {
        this.total = total;
    }



    public LocalDateTime getOrderDate() {
        return orderDate;
    }


    public void setOrderDate(LocalDateTime orderDate) {
        this.orderDate = orderDate;
    }

}