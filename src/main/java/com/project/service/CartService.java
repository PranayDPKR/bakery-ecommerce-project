package com.project.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.project.entity.Cart;
import com.project.repository.CartRepository;

@Service
public class CartService {

    @Autowired
    private CartRepository crepo;

    public void save(Cart cart) {
        crepo.save(cart);
    }

    public List<Cart> getAll() {
        return crepo.findAll();
    }

    public void delete(int id) {
        crepo.deleteById(id);
    }

    public List<Cart> getByUserEmail(String email){
        return crepo.findByUserEmail(email);
    }

    public void deleteByUserEmail(String email){
        crepo.deleteByUserEmail(email);
    }
    public Cart getById(int id){
        return crepo.findById(id).get();
    }
    public Cart findByUserEmailAndProductId(String email,
            Long productId){

         return crepo.findByUserEmailAndProductId(email,productId);
    }
}