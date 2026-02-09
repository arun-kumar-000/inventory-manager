package com.example.inventory.model;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Data
@Table(name = "sale_items")
public class SaleItem extends Auditable<String> {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "product_id")
    private Product product;

    private Integer quantity;
    private Double rate;
    private Double amount;

    // Optional: store tax/discount per item if needed, but for now keeping it
    // simple as per plan

    @ManyToOne
    @JoinColumn(name = "sale_id")
    @com.fasterxml.jackson.annotation.JsonIgnore
    @lombok.ToString.Exclude
    @lombok.EqualsAndHashCode.Exclude
    private Sale sale;
}
