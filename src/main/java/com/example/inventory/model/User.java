package com.example.inventory.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Entity
@Getter
@Setter
@ToString(exclude = "accessiblePages")
@Table(name = "users")
public class User extends Auditable<String> {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String username;

    private String password;

    @Column(nullable = false)
    private String fullName;

    private String email;

    private String mobile;

    private String role; // ADMIN, USER

    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(name = "user_page_access", joinColumns = @JoinColumn(name = "user_id"), inverseJoinColumns = @JoinColumn(name = "page_id"))
    private java.util.Set<AppPage> accessiblePages = new java.util.HashSet<>();
}
