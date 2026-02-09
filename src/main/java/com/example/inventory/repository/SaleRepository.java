package com.example.inventory.repository;

import com.example.inventory.model.Sale;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

@Repository
public interface SaleRepository extends JpaRepository<Sale, Long> {

        // Search with keyword and optional date range
        @Query("SELECT s FROM Sale s JOIN s.customer c WHERE " +
                        "(LOWER(s.saleNumber) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
                        "LOWER(c.name) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
                        "c.mobile LIKE CONCAT('%', :keyword, '%') OR " +
                        "CAST(s.id AS string) LIKE CONCAT('%', :keyword, '%') OR " +
                        "CAST(s.grandTotal AS string) LIKE CONCAT('%', :keyword, '%')) AND " +
                        "(:fromDate IS NULL OR s.saleDate >= :fromDate) AND " +
                        "(:toDate IS NULL OR s.saleDate <= :toDate)")
        Page<Sale> searchSalesWithDate(
                        @org.springframework.data.repository.query.Param("keyword") String keyword,
                        @org.springframework.data.repository.query.Param("fromDate") java.time.LocalDate fromDate,
                        @org.springframework.data.repository.query.Param("toDate") java.time.LocalDate toDate,
                        Pageable pageable);

        // Search without keyword (only dates)
        @Query("SELECT s FROM Sale s WHERE " +
                        "(:fromDate IS NULL OR s.saleDate >= :fromDate) AND " +
                        "(:toDate IS NULL OR s.saleDate <= :toDate)")
        Page<Sale> findByDateRange(
                        @org.springframework.data.repository.query.Param("fromDate") java.time.LocalDate fromDate,
                        @org.springframework.data.repository.query.Param("toDate") java.time.LocalDate toDate,
                        Pageable pageable);
}
