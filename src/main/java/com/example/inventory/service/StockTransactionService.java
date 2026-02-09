package com.example.inventory.service;

import com.example.inventory.model.Product;
import com.example.inventory.model.StockTransaction;
import com.example.inventory.model.User;
import com.example.inventory.repository.StockTransactionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.Date;

@Service
public class StockTransactionService {

    @Autowired
    private StockTransactionRepository repo;

    public void logTransaction(User user, Product product, int quantity, String type, Long refId) {
        StockTransaction trans = new StockTransaction();
        trans.setUser(user);
        trans.setProduct(product);
        trans.setQuantity(quantity);
        trans.setTransactionType(type);
        trans.setReferenceId(refId);
        trans.setTransactionDate(new Date());

        repo.save(trans);
    }

    public Page<StockTransaction> listTransactions(int pageNum, int pageSize, String sortField, String sortDir,
            String keyword, Date fromDate, Date toDate) {
        Sort sort = sortDir.equalsIgnoreCase("asc") ? Sort.by(sortField).ascending() : Sort.by(sortField).descending();
        Pageable pageable = PageRequest.of(pageNum - 1, pageSize, sort);

        if (keyword != null && !keyword.isEmpty()) {
            return repo.searchTransactionsWithDate(keyword, fromDate, toDate, pageable);
        }
        return repo.findAllByDateRange(fromDate, toDate, pageable);
    }
}
