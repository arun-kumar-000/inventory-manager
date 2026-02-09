package com.example.inventory.service;

import com.example.inventory.model.Product;
import com.example.inventory.model.Sale;
import com.example.inventory.model.SaleItem;
import com.example.inventory.repository.ProductRepository;
import com.example.inventory.repository.SaleRepository;
import com.example.inventory.repository.UserRepository;
import org.springframework.security.core.context.SecurityContextHolder;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class SaleService {
    @Autowired
    private SaleRepository saleRepository;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private StockTransactionService transactionService;

    @Autowired
    private UserRepository userRepository;

    @Transactional
    public Sale saveSale(Sale sale) {
        // Get Current User
        String currentUsername = org.springframework.security.core.context.SecurityContextHolder.getContext()
                .getAuthentication().getName();
        com.example.inventory.model.User currentUser = userRepository.findByUsername(currentUsername).orElse(null);

        // 1. Save Sale (Cascade will save items, but we need to set the relationship)
        if (sale.getItems() != null) {
            for (SaleItem item : sale.getItems()) {
                item.setSale(sale);

                // 2. Update Stock
                if (item.getProduct() != null && item.getProduct().getId() != null) {
                    Optional<Product> prodOpt = productRepository.findById(item.getProduct().getId());
                    if (prodOpt.isPresent()) {
                        Product prod = prodOpt.get();
                        int newStock = prod.getCurrentStock() - item.getQuantity();
                        prod.setCurrentStock(newStock);
                        productRepository.save(prod);

                        // 3. Log Transaction (Negative Quantity for Sale)
                        transactionService.logTransaction(currentUser, prod, -item.getQuantity(), "SALE", sale.getId()); // ID
                                                                                                                         // might
                                                                                                                         // be
                                                                                                                         // null

                        // Transaction logging moved to post-save loop to ensure ID exists
                    }
                }
            }
        }
        Sale saved = saleRepository.save(sale);

        // Log transactions after save to ensure we have ID
        if (saved.getItems() != null) {
            for (SaleItem item : saved.getItems()) {
                transactionService.logTransaction(currentUser, item.getProduct(), -item.getQuantity(), "SALE",
                        saved.getId());
            }
        }
        return saved;
    }

    public org.springframework.data.domain.Page<Sale> findPaginated(int pageNo, int pageSize, String sortField,
            String sortDir, java.time.LocalDate fromDate, java.time.LocalDate toDate) {
        org.springframework.data.domain.Sort sort = sortDir
                .equalsIgnoreCase(org.springframework.data.domain.Sort.Direction.ASC.name())
                        ? org.springframework.data.domain.Sort.by(sortField).ascending()
                        : org.springframework.data.domain.Sort.by(sortField).descending();

        org.springframework.data.domain.Pageable pageable = org.springframework.data.domain.PageRequest.of(pageNo - 1,
                pageSize, sort);

        // If dates are provided, use date range query, else findAll
        if (fromDate != null || toDate != null) {
            return saleRepository.findByDateRange(fromDate, toDate, pageable);
        }
        return saleRepository.findAll(pageable);
    }

    public org.springframework.data.domain.Page<Sale> searchSalesPaginated(String keyword, int pageNo, int pageSize,
            String sortField, String sortDir, java.time.LocalDate fromDate, java.time.LocalDate toDate) {
        org.springframework.data.domain.Sort sort = sortDir
                .equalsIgnoreCase(org.springframework.data.domain.Sort.Direction.ASC.name())
                        ? org.springframework.data.domain.Sort.by(sortField).ascending()
                        : org.springframework.data.domain.Sort.by(sortField).descending();

        org.springframework.data.domain.Pageable pageable = org.springframework.data.domain.PageRequest.of(pageNo - 1,
                pageSize, sort);

        return saleRepository.searchSalesWithDate(keyword, fromDate, toDate, pageable);
    }

    public Sale getSaleById(Long id) {
        return saleRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Sale not found for id :: " + id));
    }
}
