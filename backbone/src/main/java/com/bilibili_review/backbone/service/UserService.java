package com.bilibili_review.backbone.service;

import com.bilibili_review.backbone.entity.User;
import com.bilibili_review.backbone.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class UserService {
    @Autowired
    private UserRepository userRepository;

    public User login(String username, String password) {
        return userRepository.findByUsername(username)
                .filter(user -> user.getPassword().equals(password))
                .orElse(null);
    }

    public User register(User user) {
        if (userRepository.existsByUsername(user.getUsername())) {
            return null;
        }
        return userRepository.save(user);
    }
} 