package com.example.inventory.repository;

import com.example.inventory.model.AppPage;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AppPageRepository extends JpaRepository<AppPage, Long> {
    AppPage findByName(String name);
}
