package com.example.inventory.model;

import jakarta.persistence.*;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Data
public class PoEntry extends Auditable<String> {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String poNumber;

    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private LocalDate poDate;

    private String vendor;

    private String status; // OPEN, PENDING, CLOSED

    private Double totalAmount;

    @OneToMany(mappedBy = "poEntry", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<PoItems> items = new ArrayList<>();
}
