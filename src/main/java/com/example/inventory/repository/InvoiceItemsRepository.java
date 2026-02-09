package com.example.inventory.repository;

import com.example.inventory.model.InvoiceItems;
import org.springframework.data.jpa.repository.JpaRepository;

public interface InvoiceItemsRepository extends JpaRepository<InvoiceItems, Long> {
}
