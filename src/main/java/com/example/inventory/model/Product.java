package com.example.inventory.model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import lombok.Data;
import java.time.LocalDate;

@Entity
@Data
public class Product extends Auditable<String> {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;
    private String description;
    private String brand;
    private String category;
    private String packSize;

    // Pricing
    private double purchasePrice;
    private double sellingPrice;
    private double mrp;

    private boolean active = true;

    // Tax
    private double cgst;
    private double sgst;
    private double igst;

    // Additional Fields
    private String hsnCode;

    // Stock Management
    private String imagePath;
    private Boolean showInShop = false;
    private int currentStock;
    private int minQty;
    private int maxQty;
    private int reorderQty;

    @org.springframework.format.annotation.DateTimeFormat(pattern = "yyyy-MM-dd")
    private LocalDate expiryDate;

    // Vendors
    // Kept for backward compatibility if needed, else ignore
    @ManyToOne
    @JoinColumn(name = "vendor1_id")
    private Vendor vendor1;

    @ManyToOne
    @JoinColumn(name = "vendor2_id")
    private Vendor vendor2;

    @ManyToOne
    @JoinColumn(name = "vendor3_id")
    private Vendor vendor3;
}
