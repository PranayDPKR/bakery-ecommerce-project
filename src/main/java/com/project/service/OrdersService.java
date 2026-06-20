package com.project.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.project.entity.Orders;
import com.project.repository.OrdersRepository;

@Service
public class OrdersService {

    @Autowired
    private OrdersRepository orepo;

    public void save(Orders o){
        orepo.save(o);
    }

    public List<Orders> getAll(){
        return orepo.findAll();
    }

    public List<Orders> getByUserEmail(String email){
        return orepo.findByUserEmail(email);
    }

    public Orders getById(int id){
        return orepo.findById(id).get();
    }
}