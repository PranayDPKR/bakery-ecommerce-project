package com.project.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import com.project.entity.Cart;
import com.project.service.CartService;

import jakarta.servlet.http.HttpSession;

@Controller
public class CheckoutController {

    @Autowired
    private CartService cartService;

    @GetMapping("/checkout")
    public String checkout(Model model,
                           HttpSession session) {

        String email =
            (String) session.getAttribute("userEmail");

        if(email == null){
            return "redirect:/login";
        }

        List<Cart> items =
            cartService.getByUserEmail(email);

        double total = 0;

        for(Cart c : items) {
            total += c.getPrice() * c.getQuantity();
        }

        model.addAttribute("total", total);

        return "checkout";
    }
}