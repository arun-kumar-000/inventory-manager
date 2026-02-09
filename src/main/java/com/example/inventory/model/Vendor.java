package com.example.inventory.model;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Data
public class Vendor extends Auditable<String> {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;
    private String mobile;
    private String email;
    private String address;
    private String city;
    private String state;
    private String stateCode;

    private boolean inactive;
}
