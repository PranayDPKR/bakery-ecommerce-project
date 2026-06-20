package com.project.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import com.project.entity.Cart;
import com.project.entity.Product;
import com.project.service.CartService;
import com.project.service.ProductService;

import jakarta.servlet.http.HttpSession;

@Controller
public class CartController {

    @Autowired
    private CartService cartService;

    @Autowired
    private ProductService pservice;

    @GetMapping("/cart")
    public String cart(Model model,
                       HttpSession session){

        String email =
            (String) session.getAttribute("userEmail");

        if(email == null){
            return "redirect:/login";
        }

        List<Cart> items =
        	    cartService.getByUserEmail(email);

        double total = 0;

        for(Cart c : items){
            total += c.getPrice() * c.getQuantity();
        }

        model.addAttribute("cartItems",items);
        model.addAttribute("total",total);

        return "cart";
    }
    
    @GetMapping("/cart/add/{id}")
    public String addToCart(@PathVariable Long id,
                            HttpSession session){

        String email = (String) session.getAttribute("userEmail");

        if(email == null){
            return "redirect:/login";
        }

        Product product = pservice.fetchById(id).get();

        Cart existingCart =
                cartService.findByUserEmailAndProductId(
                        email,
                        product.getId());

        if(existingCart != null){

            existingCart.setQuantity(
                    existingCart.getQuantity() + 1);

            cartService.save(existingCart);

        }else{

            Cart cart = new Cart();

            cart.setUserEmail(email);
            cart.setProductId(product.getId());
            cart.setProductName(product.getName());
            cart.setPrice(product.getPrice());
            cart.setQuantity(1);

            cartService.save(cart);
        }

        return "redirect:/cart";
    }

    @GetMapping("/cart/delete/{id}")
    public String deleteCartItem(@PathVariable int id) {

        cartService.delete(id);

        return "redirect:/cart";
    }
    @GetMapping("/cart/increase/{id}")
    public String increaseQuantity(@PathVariable int id){

        Cart cart = cartService.getById(id);

        cart.setQuantity(cart.getQuantity() + 1);

        cartService.save(cart);

        return "redirect:/cart";
    }
    @GetMapping("/cart/decrease/{id}")
    public String decreaseQuantity(@PathVariable int id){

        Cart cart = cartService.getById(id);

        if(cart.getQuantity() > 1){
            cart.setQuantity(cart.getQuantity() - 1);
            cartService.save(cart);
        }

        return "redirect:/cart";
    }
}