package com.project.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.transaction.annotation.Transactional;

import com.project.entity.Cart;

public interface CartRepository extends JpaRepository<Cart,Integer>{

    List<Cart> findByUserEmail(String userEmail);

    Cart findByUserEmailAndProductId(String userEmail,
                                     Long productId);

    @Transactional
    @Modifying
    void deleteByUserEmail(String userEmail);
}