package com.project.controller;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;

import com.project.dto.ProductDT;
import com.project.entity.Category;
import com.project.entity.Orders;
import com.project.entity.Product;
import com.project.entity.User;
import com.project.service.AdminService;
import com.project.service.CategoryService;
import com.project.service.OrdersService;
import com.project.service.ProductService;
import com.project.service.UserService;

import jakarta.servlet.http.HttpSession;

@Controller
public class AdminController {

    @Autowired
    private CategoryService cservice;

    @Autowired
    private ProductService pservice;
    
    @Autowired
    private UserService uservice;
    
    @Autowired
    private AdminService aservice;
    
    public static String uploadDir =
            System.getProperty("user.dir")
            + "/src/main/resources/static/productimages";
    
    @GetMapping("/admin")
    public String admin() {
        return "redirect:/admin/dashboard";
    }
    
    @GetMapping("/login")
    public String login() {
    	return "login";
    }
    
    @PostMapping("/login")
    public String login(
            @RequestParam String email,
            @RequestParam String password,
            Model model,
            HttpSession session) {

        // Admin Login

    	if(email.equals("admin@gmail.com")
    	        && password.equals("admin123")) {

    	    return "redirect:/admin/dashboard";
    	}

        // User Login

        User user = uservice.findByEmail(email);

        if(user != null &&
        		   user.getPassword().equals(password)) {

        		    session.setAttribute("userEmail", email);

        		    return "redirect:/shop";
        }

        model.addAttribute("msg",
                "Invalid Email or Password");

        return "login";
    }
    @GetMapping("/admin/dashboard")
    public String adminDashboard() {
        return "admin";
    }
    @GetMapping("/register")
    public String showRegisterPage() {
        return "register";
    }
    
    @PostMapping("/register")
    public String register(
            @RequestParam String email,
            @RequestParam String password,
            Model model) {

        User user = uservice.findByEmail(email);

        if(user != null) {
            model.addAttribute("msg",
                    "Email already exists");
            return "register";
        }

        User u = new User();

        u.setEmail(email);
        u.setPassword(password);

        uservice.save(u);

        model.addAttribute("msg",
                "Registration Successful");

        return "login";
    }
    
    @GetMapping("/admin/categories")
    public String categoryPage(Model model) {
        List<Category> list = cservice.getAll();
        model.addAttribute("categories", list);
        return "categories";
    }

    @GetMapping("/admin/categories/add")
    public String addCategory(Model model) {
        Category c = new Category();
        model.addAttribute("category", c);
        return "categoriesAdd";
    }

    @PostMapping("/admin/categories/add")
    public String postAddCategory(@ModelAttribute("category") Category c) {
        cservice.saveCategory(c);
        return "redirect:/admin/categories";
    }

    @GetMapping("/admin/categories/delete/{id}")
    public String deleteCategory(@PathVariable("id") int id) {
        cservice.deleteById(id);
        return "redirect:/admin/categories";
    }

    @GetMapping("/admin/categories/update/{id}")
    public String updateCategory(@PathVariable("id") int id, Model model) {

        Optional<Category> category = cservice.getById(id);

        if (category.isPresent()) {
            model.addAttribute("category", category.get());
            return "categoriesAdd";
        } else {
            return "error";
        }
    }

    @GetMapping("/admin/products")
    public String productPage(Model model) {
        List<Product> list = pservice.getAll();
        model.addAttribute("products", list);
        return "products";
    }

    @GetMapping("/admin/products/add")
    public String addProduct(Model model) {

        ProductDT p = new ProductDT();

        model.addAttribute("productDTO", p);
        model.addAttribute("categories", cservice.getAll());

        return "productsAdd";
    }

    @PostMapping("/admin/products/add")
    public String postAddproduct(
            @ModelAttribute("productDTO") ProductDT p,
            @RequestParam("productImage") MultipartFile file,
            @RequestParam("imgName") String imgName) throws IOException {

        Product pro = new Product();

        pro.setId(p.getId());
        pro.setName(p.getName());
        pro.setPrice(p.getPrice());
        pro.setWeight(p.getWeight());
        pro.setDescription(p.getDescription());

        Category category = cservice.getById(p.getCategoryId())
                .orElseThrow(() -> new RuntimeException("Category not found"));

        pro.setCategory(category);

        String imageName;

        if (!file.isEmpty()) {

            // New image uploaded
            imageName = file.getOriginalFilename();

            File dir = new File(uploadDir);

            if (!dir.exists()) {
                dir.mkdirs();
            }

            Path path = Paths.get(uploadDir, imageName);
            Files.write(path, file.getBytes());

        } else {

            // No new image uploaded
            imageName = imgName;
        }

        pro.setImageName(imageName);

        pservice.saveProduct(pro);

        return "redirect:/admin/products";
    }
    
    @GetMapping("/admin/product/delete/{id}")
    public String deleteProduct(@PathVariable("id") long id) {
    	pservice.deleteById(id);
    	return "redirect:/admin/products";
    }
    
    @GetMapping("/admin/products/update/{id}")
    public String updateProduct(@PathVariable int id, Model model) {

        Product product = pservice.fetchById(id).get();

        ProductDT dto = new ProductDT();

        dto.setId(product.getId());
        dto.setName(product.getName());
        dto.setPrice(product.getPrice());
        dto.setWeight(product.getWeight());
        dto.setDescription(product.getDescription());
        dto.setCategoryId(product.getCategory().getId());
        dto.setImageName(product.getImageName());

        model.addAttribute("productDTO", dto);
        model.addAttribute("categories", cservice.getAll());

        return "productsAdd";
    }
    @Autowired
    private OrdersService ordersService;

    @GetMapping("/admin/orders")
    public String manageOrders(Model model){

        model.addAttribute("orders",
                ordersService.getAll());

        return "adminOrders";
    }
    @GetMapping("/admin/order/confirm/{id}")
    public String confirmOrder(@PathVariable int id){

        Orders order = ordersService.getById(id);

        order.setStatus("Confirmed");

        ordersService.save(order);

        return "redirect:/admin/orders";
    }
    @GetMapping("/admin/order/deliver/{id}")
    public String deliverOrder(@PathVariable int id){

        Orders order = ordersService.getById(id);

        order.setStatus("Delivered");

        ordersService.save(order);

        return "redirect:/admin/orders";
    }
    @GetMapping("/logout")
    public String logout(HttpSession session){

        session.invalidate();

        return "redirect:/login";
    }
}