package com.example.inventory.repository;

import com.example.inventory.model.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface ProductRepository extends JpaRepository<Product, Long> {

    @Query("SELECT SUM(p.currentStock) FROM Product p")
    public Long countTotalQuantity();

    @Query("SELECT SUM(p.purchasePrice * p.currentStock) FROM Product p")
    public Double countTotalValue();

    public java.util.List<Product> findByShowInShopTrue();

    @Query("SELECT p FROM Product p WHERE CONCAT(p.id, ' ', p.name, ' ', p.brand, ' ', p.category) LIKE %?1%")
    public org.springframework.data.domain.Page<Product> findAll(String keyword,
            org.springframework.data.domain.Pageable pageable);
}
