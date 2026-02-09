package com.example.inventory.config;

import com.example.inventory.model.AppPage;
import com.example.inventory.model.User;
import com.example.inventory.repository.AppPageRepository;
import com.example.inventory.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Component
public class DataInitializer implements CommandLineRunner {

    @Autowired
    private AppPageRepository pageRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private org.springframework.security.crypto.password.PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public void run(String... args) throws Exception {
        seedPages();
        seedUsers();
    }

    private void seedPages() {
        // Dashboard
        createPageIfNotFound("Dashboard", "/dashboard", "/dashboard", "Dashboard", "fas fa-th-large");

        // Core Business Modules
        // Merging "Inventory" and "Products". Using generic "Inventory" label but
        // detailed patterns.
        createPageIfNotFound("Inventory", "/page/**,/,/new,/save,/edit/**,/delete/**,/product/**", "/", "Inventory",
                "fas fa-boxes");

        createPageIfNotFound("Sales", "/sales/**", "/sales/list", "Sales", "fas fa-cash-register");
        createPageIfNotFound("Returns", "/returns/**", "/returns/list", "Returns", "fas fa-undo");
        createPageIfNotFound("Purchase Orders", "/po/**", "/po/list", "Purchase Orders", "fas fa-truck");
        createPageIfNotFound("Invoices", "/invoice/**", "/invoice/list", "Invoices", "fas fa-file-invoice");
        createPageIfNotFound("Stock Ledger", "/stock-ledger/**", "/stock-ledger", "Stock Ledger", "fas fa-book");

        // Zepto Shop
        createPageIfNotFound("Shop Order", "/store,/shop/**", "/store", "Shop Order", "fas fa-shopping-cart");

        // Entities / Admin
        createPageIfNotFound("Vendors", "/vendor/**", "/vendor/list", "Vendors", "fas fa-building");
        createPageIfNotFound("Users", "/users/**", "/users/list", "Users", "fas fa-users");
        createPageIfNotFound("Page Master", "/pages/**", "/pages/list", "Page Master", "fas fa-cogs");
    }

    private void seedUsers() {
        // 1. Ensure Admin User Exists
        User admin = userRepository.findByUsername("admin").orElse(null);
        if (admin == null) {
            System.out.println("DEBUG: Creating new 'admin' user.");
            admin = new User();
            admin.setUsername("admin");
            admin.setPassword(passwordEncoder.encode("password")); // Default password
            admin.setFullName("Administrator");
            admin.setRole("ADMIN");
            admin.setAccessiblePages(new java.util.HashSet<>(pageRepository.findAll()));
            userRepository.save(admin);
            System.out.println("DEBUG: 'admin' user created.");
        } else {
            System.out.println("DEBUG: Updating existing 'admin' user.");
            // Ensure admin has access to ALL pages (including new ones)
            admin.getAccessiblePages().addAll(pageRepository.findAll());
            userRepository.save(admin);
            System.out.println("DEBUG: 'admin' user updated with all pages.");
        }

        // 2. Ensure Standard User Exists
        if (userRepository.findByUsername("user").isEmpty()) {
            System.out.println("DEBUG: Creating new 'user' user.");
            User user = new User();
            user.setUsername("user");
            user.setPassword(passwordEncoder.encode("user123"));
            user.setFullName("Standard User");
            user.setRole("USER");
            userRepository.save(user);
        }
    }

    private void createPageIfNotFound(String name, String urlPattern, String linkUrl, String label, String iconClass) {
        AppPage page = pageRepository.findByName(name);
        if (page == null) {
            page = new AppPage();
            page.setName(name);
            page.setUrlPattern(urlPattern);
            page.setLinkUrl(linkUrl);
            page.setLabel(label);
            page.setIconClass(iconClass);
            pageRepository.save(page);
            System.out.println("Created page: " + name);
        } else {
            boolean changed = false;
            // Update fields if they differ (to keep legacy pages up to date)
            if (!urlPattern.equals(page.getUrlPattern())) {
                page.setUrlPattern(urlPattern);
                changed = true;
            }
            if (linkUrl != null && !linkUrl.equals(page.getLinkUrl())) {
                page.setLinkUrl(linkUrl);
                changed = true;
            }
            if (label != null && !label.equals(page.getLabel())) {
                page.setLabel(label);
                changed = true;
            }
            if (iconClass != null && !iconClass.equals(page.getIconClass())) {
                page.setIconClass(iconClass);
                changed = true;
            }
            if (changed) {
                pageRepository.save(page);
                System.out.println("Updated page: " + name);
            }
        }
    }
}
