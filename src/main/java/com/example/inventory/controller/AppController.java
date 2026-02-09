package com.example.inventory.controller;

import com.example.inventory.repository.ProductRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class AppController {

    @Autowired
    private ProductRepository productRepo;

    @GetMapping("/login")
    public String viewLoginPage() {
        return "login";
    }

    @GetMapping("/dashboard")
    public String viewDashboard(Model model) {
        long countProducts = productRepo.count();
        Long countQuantity = productRepo.countTotalQuantity();
        Double countValue = productRepo.countTotalValue();

        if (countQuantity == null)
            countQuantity = 0L;
        if (countValue == null)
            countValue = 0.0;

        model.addAttribute("countProducts", countProducts);
        model.addAttribute("countQuantity", countQuantity);
        model.addAttribute("countValue", countValue);

        return "dashboard";
    }
}
