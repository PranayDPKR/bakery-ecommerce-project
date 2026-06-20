package com.project.service;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.project.entity.Category;
import com.project.entity.Product;
import com.project.repository.CategoryRepository;
import com.project.repository.ProductRepository;

@Service
public class CategoryService {

    @Autowired
    private CategoryRepository crepo;

    @Autowired
    private ProductRepository prepo;

    public void saveCategory(Category category) {
        crepo.save(category);
    }

    public List<Category> getAll() {
        return crepo.findAll();
    }

    public void deleteById(int id) {

        List<Product> products = prepo.findAllByCategory_Id(id);

        prepo.deleteAll(products);

        crepo.deleteById(id);
    }

    public Optional<Category> getById(int id) {
        return crepo.findById(id);
    }
}