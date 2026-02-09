package com.example.inventory.repository;

import com.example.inventory.model.PoItems;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PoItemsRepository extends JpaRepository<PoItems, Long> {
}
