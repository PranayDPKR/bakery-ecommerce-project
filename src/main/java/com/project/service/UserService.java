package com.project.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.project.entity.User;
import com.project.repository.UserRepository;

@Service
public class UserService {

    @Autowired
    private UserRepository urepo;

    public void save(User u) {
        urepo.save(u);
    }

    public User findByEmail(String email) {
        return urepo.findByEmail(email);
    }
}
