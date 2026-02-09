package com.example.inventory.repository;

import com.example.inventory.model.InvoiceEntry;
import org.springframework.data.jpa.repository.JpaRepository;

public interface InvoiceEntryRepository extends JpaRepository<InvoiceEntry, Long> {

    @org.springframework.data.jpa.repository.Query("SELECT i FROM InvoiceEntry i WHERE " +
            "LOWER(i.invoiceNumber) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
            "LOWER(i.manualInvoiceNumber) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
            "LOWER(i.poEntry.poNumber) LIKE LOWER(CONCAT('%', :keyword, '%'))")
    org.springframework.data.domain.Page<InvoiceEntry> search(
            @org.springframework.data.repository.query.Param("keyword") String keyword,
            org.springframework.data.domain.Pageable pageable);
}
