package com.example.milkstore.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.milkstore.entity.Orders;


public interface OrderRepository extends JpaRepository<Orders, Long> {


    List<Orders> findByUserName(String name);

}