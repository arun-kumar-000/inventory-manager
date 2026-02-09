package com.example.inventory.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.ToString;

@Entity
@Table(name = "app_pages")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString
public class AppPage {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String name; // e.g., "Sales", "Return"

    @Column(nullable = false)
    private String urlPattern; // e.g., "/sales/**", "/returns/**"

    private String linkUrl; // e.g. "/sales/list"

    // Optional: for sidebar
    private String label;
    private String iconClass;
}
