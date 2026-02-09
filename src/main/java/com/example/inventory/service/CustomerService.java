package com.example.inventory.service;

import com.example.inventory.model.Customer;
import com.example.inventory.repository.CustomerRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class CustomerService {
    @Autowired
    private CustomerRepository customerRepository;

    public List<Customer> searchCustomer(String keyword) {
        if (keyword == null || keyword.isEmpty()) {
            return new ArrayList<>();
        }
        // Try searching by mobile first
        List<Customer> byMobile = customerRepository.findByMobileContaining(keyword);
        if (!byMobile.isEmpty()) {
            return byMobile;
        }
        // Then by name
        return customerRepository.findByNameContainingIgnoreCase(keyword);
    }

    public List<Customer> findLast10Customers() {
        return customerRepository.findTop10ByOrderByLastModifiedDateDesc();
    }

    public Customer saveCustomer(Customer customer) {
        // Simple logic: if mobile exists, update that one? Or let ID handle it.
        // For now, relies on ID being present for update, or new record creation.
        // We could add a check: if new (id null) and mobile exists, return existing.
        if (customer.getId() == null && customer.getMobile() != null) {
            Customer existing = customerRepository.findByMobile(customer.getMobile());
            if (existing != null) {
                return existing; // Or throw error? For now, we return existing to avoid duplicates
            }
        }
        return customerRepository.save(customer);
    }

    public Customer getCustomer(Long id) {
        return customerRepository.findById(id).orElse(null);
    }

    public org.springframework.data.domain.Page<Customer> findPaginated(int pageNo, int pageSize, String sortField,
            String sortDir, String keyword) {
        org.springframework.data.domain.Sort sort = sortDir
                .equalsIgnoreCase(org.springframework.data.domain.Sort.Direction.ASC.name())
                        ? org.springframework.data.domain.Sort.by(sortField).ascending()
                        : org.springframework.data.domain.Sort.by(sortField).descending();

        org.springframework.data.domain.Pageable pageable = org.springframework.data.domain.PageRequest.of(pageNo - 1,
                pageSize, sort);

        if (keyword != null && !keyword.isEmpty()) {
            return customerRepository.search(keyword, pageable);
        }
        return customerRepository.findAll(pageable);
    }
}
