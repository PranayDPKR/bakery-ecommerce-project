package com.project.controller;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.project.entity.Cart;
import com.project.entity.Orders;
import com.project.service.CartService;
import com.project.service.OrdersService;

import jakarta.servlet.http.HttpSession;

@Controller
public class OrderController {

    @Autowired
    private OrdersService ordersService;

    @Autowired
    private CartService cartService;

    @GetMapping("/placeorder")
    public String placeOrder(@RequestParam String address,
                             HttpSession session) {

        String email =
            (String) session.getAttribute("userEmail");

        if(email == null){
            return "redirect:/login";
        }

        double total = 0;

        String productNames = "";

        List<Cart> items =
            cartService.getByUserEmail(email);

        for(Cart c : items) {

            total += c.getPrice() * c.getQuantity();

            productNames +=
                c.getProductName()
                + " (Qty:"
                + c.getQuantity()
                + "), ";
        }

        Orders order = new Orders();

        order.setUserEmail(email);

        order.setProducts(productNames);

        order.setAmount(total);

        order.setStatus("Pending");

        order.setAddress(address);

        order.setOrderDate(LocalDateTime.now());

        ordersService.save(order);

        cartService.deleteByUserEmail(email);

        return "ordersuccess";
    }

    @GetMapping("/orders")
    public String orders(Model model,
                         HttpSession session){

        String email =
            (String) session.getAttribute("userEmail");

        if(email == null){
            return "redirect:/login";
        }

        model.addAttribute(
            "orders",
            ordersService.getByUserEmail(email)
        );

        return "orders";
    }
}