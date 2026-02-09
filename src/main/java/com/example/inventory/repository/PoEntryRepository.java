package com.example.inventory.repository;

import com.example.inventory.model.PoEntry;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PoEntryRepository extends JpaRepository<PoEntry, Long> {
    org.springframework.data.domain.Page<PoEntry> findByPoNumberContainingIgnoreCaseOrVendorContainingIgnoreCase(
            String poNumber, String vendor, org.springframework.data.domain.Pageable pageable);
}
