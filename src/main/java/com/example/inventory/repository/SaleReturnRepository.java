package com.example.inventory.repository;

import com.example.inventory.model.SaleReturn;
import org.springframework.data.jpa.repository.JpaRepository;

import com.example.inventory.model.Sale;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import java.time.LocalDate;

public interface SaleReturnRepository extends JpaRepository<SaleReturn, Long> {
    List<SaleReturn> findBySale(Sale sale);

    @Query("SELECT r FROM SaleReturn r LEFT JOIN r.customer c WHERE " +
            "(r.returnNumber LIKE %?1% OR c.name LIKE %?1%) AND r.returnDate BETWEEN ?2 AND ?3")
    Page<SaleReturn> findAllWithDate(String keyword, LocalDate fromDate, LocalDate toDate, Pageable pageable);

    @Query("SELECT r FROM SaleReturn r WHERE r.returnDate BETWEEN ?1 AND ?2")
    Page<SaleReturn> findByDateRange(LocalDate fromDate, LocalDate toDate, Pageable pageable);

    @Query("SELECT r FROM SaleReturn r LEFT JOIN r.customer c WHERE " +
            "r.returnNumber LIKE %?1% OR c.name LIKE %?1%")
    Page<SaleReturn> findAll(String keyword, Pageable pageable);
}
