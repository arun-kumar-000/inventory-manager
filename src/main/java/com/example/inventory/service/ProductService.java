package com.example.inventory.service;

import com.example.inventory.model.Product;
import com.example.inventory.repository.ProductRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ProductService {
    @Autowired
    private ProductRepository repo;

    public List<Product> listAll() {
        return repo.findAll();
    }

    public List<Product> listShopProducts() {
        return repo.findByShowInShopTrue();
    }

    public org.springframework.data.domain.Page<Product> findPaginated(int pageNo, int pageSize, String sortField,
            String sortDirection, String keyword) {
        org.springframework.data.domain.Sort sort = sortDirection
                .equalsIgnoreCase(org.springframework.data.domain.Sort.Direction.ASC.name())
                        ? org.springframework.data.domain.Sort.by(sortField).ascending()
                        : org.springframework.data.domain.Sort.by(sortField).descending();

        org.springframework.data.domain.Pageable pageable = org.springframework.data.domain.PageRequest.of(pageNo - 1,
                pageSize, sort);

        if (keyword != null) {
            return repo.findAll(keyword, pageable);
        }
        return repo.findAll(pageable);
    }

    public Product save(Product product) {
        return repo.save(product);
    }

    public Product get(Long id) {
        return repo.findById(id).get();
    }

    public void delete(Long id) {
        repo.deleteById(id);
    }
}
