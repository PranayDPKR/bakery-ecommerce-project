package com.project.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.project.entity.Orders;

public interface OrdersRepository
extends JpaRepository<Orders,Integer>{

    List<Orders> findByUserEmail(String userEmail);

}