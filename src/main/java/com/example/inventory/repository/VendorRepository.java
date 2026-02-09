package com.example.inventory.repository;

import com.example.inventory.model.Vendor;
import org.springframework.data.jpa.repository.JpaRepository;

public interface VendorRepository extends JpaRepository<Vendor, Long> {
    @org.springframework.data.jpa.repository.Query("SELECT v FROM Vendor v WHERE v.name LIKE %?1% OR v.mobile LIKE %?1% OR v.email LIKE %?1%")
    public org.springframework.data.domain.Page<Vendor> findAll(String keyword,
            org.springframework.data.domain.Pageable pageable);
}
