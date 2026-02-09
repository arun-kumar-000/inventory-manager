package com.example.inventory.repository;

import com.example.inventory.model.StockTransaction;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface StockTransactionRepository extends JpaRepository<StockTransaction, Long> {

    @Query("SELECT t FROM StockTransaction t WHERE " +
            "(LOWER(t.product.name) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
            "LOWER(t.transactionType) LIKE LOWER(CONCAT('%', :keyword, '%'))) AND " +
            "t.referenceId IS NOT NULL AND " +
            "t.transactionDate BETWEEN :fromDate AND :toDate")
    Page<StockTransaction> searchTransactionsWithDate(@Param("keyword") String keyword,
            @Param("fromDate") java.util.Date fromDate,
            @Param("toDate") java.util.Date toDate,
            Pageable pageable);

    @Query("SELECT t FROM StockTransaction t WHERE " +
            "t.referenceId IS NOT NULL AND " +
            "t.transactionDate BETWEEN :fromDate AND :toDate")
    Page<StockTransaction> findAllByDateRange(@Param("fromDate") java.util.Date fromDate,
            @Param("toDate") java.util.Date toDate,
            Pageable pageable);

    // Keep existing method for backward compatibility or direct calls without date
    // if needed,
    // although we plan to use the date-ranged ones by default.
    @Query("SELECT t FROM StockTransaction t WHERE " +
            "(LOWER(t.product.name) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
            "LOWER(t.transactionType) LIKE LOWER(CONCAT('%', :keyword, '%'))) AND " +
            "t.referenceId IS NOT NULL")
    Page<StockTransaction> searchTransactions(@Param("keyword") String keyword, Pageable pageable);

    Page<StockTransaction> findAllByReferenceIdIsNotNull(Pageable pageable);
}
