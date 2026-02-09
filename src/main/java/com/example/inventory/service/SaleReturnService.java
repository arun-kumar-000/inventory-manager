package com.example.inventory.service;

import com.example.inventory.model.Product;
import com.example.inventory.model.SaleReturn;
import com.example.inventory.model.ReturnItem;
import com.example.inventory.repository.ProductRepository;
import com.example.inventory.repository.SaleReturnRepository;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Optional;
import java.util.Map;
import java.util.HashMap;
import java.util.List;
import com.example.inventory.model.Sale;
import com.example.inventory.repository.SaleRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import java.time.LocalDate;

@Service
public class SaleReturnService {
    @Autowired
    private SaleReturnRepository returnRepository;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private SaleRepository saleRepository;

    @Autowired
    private StockTransactionService transactionService;

    @Autowired
    private com.example.inventory.repository.UserRepository userRepository;

    @Transactional
    public SaleReturn saveReturn(SaleReturn saleReturn) {
        if (saleReturn.getReturnNumber() == null || saleReturn.getReturnNumber().isEmpty()) {
            saleReturn.setReturnNumber("RET-" + System.currentTimeMillis());
        }

        // Get Current User
        String currentUsername = org.springframework.security.core.context.SecurityContextHolder.getContext()
                .getAuthentication().getName();
        com.example.inventory.model.User currentUser = userRepository.findByUsername(currentUsername).orElse(null);

        SaleReturn saved = returnRepository.save(saleReturn); // Save first to get ID

        if (saleReturn.getItems() != null) {
            for (ReturnItem item : saleReturn.getItems()) {
                item.setSaleReturn(saved);

                // Update Stock (Increase for return)
                if (item.getProduct() != null && item.getProduct().getId() != null) {
                    Optional<Product> prodOpt = productRepository.findById(item.getProduct().getId());
                    if (prodOpt.isPresent()) {
                        Product prod = prodOpt.get();
                        int newStock = prod.getCurrentStock() + item.getQuantity();
                        prod.setCurrentStock(newStock);
                        productRepository.save(prod);

                        // Log Transaction (Positive Quantity for Return)
                        transactionService.logTransaction(currentUser, prod, item.getQuantity(), "RETURN",
                                saved.getId());
                    }
                }
            }
            // Need to save again to persist items if they weren't cascaded properly or
            // references needed update
            returnRepository.save(saved);
        }
        return saved;
    }

    public java.util.List<SaleReturn> listAll() {
        return returnRepository.findAll();
    }

    public Map<Long, Integer> getReturnedQuantities(Long saleId) {
        Map<Long, Integer> returnedMap = new HashMap<>();
        Optional<Sale> saleOpt = saleRepository.findById(saleId);
        if (saleOpt.isPresent()) {
            List<SaleReturn> returns = returnRepository.findBySale(saleOpt.get());
            for (SaleReturn ret : returns) {
                for (ReturnItem item : ret.getItems()) {
                    Long prodId = item.getProduct().getId();
                    returnedMap.put(prodId, returnedMap.getOrDefault(prodId, 0) + item.getQuantity());
                }
            }
        }
        return returnedMap;
    }

    public Page<SaleReturn> findPaginated(int pageNo, int pageSize, String sortField, String sortDir,
            LocalDate fromDate, LocalDate toDate) {
        Sort sort = sortDir.equalsIgnoreCase(Sort.Direction.ASC.name()) ? Sort.by(sortField).ascending()
                : Sort.by(sortField).descending();
        Pageable pageable = PageRequest.of(pageNo - 1, pageSize, sort);
        if (fromDate != null && toDate != null) {
            return returnRepository.findByDateRange(fromDate, toDate, pageable);
        }
        return returnRepository.findAll(pageable);
    }

    public Page<SaleReturn> searchReturnsPaginated(String keyword, int pageNo, int pageSize, String sortField,
            String sortDir, LocalDate fromDate, LocalDate toDate) {
        Sort sort = sortDir.equalsIgnoreCase(Sort.Direction.ASC.name()) ? Sort.by(sortField).ascending()
                : Sort.by(sortField).descending();
        Pageable pageable = PageRequest.of(pageNo - 1, pageSize, sort);
        if (fromDate != null && toDate != null) {
            return returnRepository.findAllWithDate(keyword, fromDate, toDate, pageable);
        }
        return returnRepository.findAll(keyword, pageable);
    }

    public SaleReturn getReturnById(Long id) {
        return returnRepository.findById(id).orElseThrow(() -> new RuntimeException("Return not found for id: " + id));
    }
}
