package com.example.inventory.model;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Data
public class PoItems extends Auditable<String> {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "product_id")
    private Product product;

    private Integer quantity;

    private Double rate;

    private Double amount;

    @ManyToOne
    @JoinColumn(name = "po_entry_id")
    private PoEntry poEntry;
}
