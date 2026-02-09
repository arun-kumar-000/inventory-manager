package com.example.inventory.controller;

import com.example.inventory.model.User;
import com.example.inventory.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class AdminResetController {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @GetMapping("/reset-admin")
    public String resetAdmin() {
        try {
            User admin = userRepository.findByUsername("admin").orElse(null);
            if (admin != null) {
                admin.setPassword(passwordEncoder.encode("password"));
                userRepository.save(admin);
                return "Admin password reset to 'password' successfully.";
            } else {
                return "Admin user not found!";
            }
        } catch (Exception e) {
            return "Error resetting password: " + e.getMessage();
        }
    }
}
