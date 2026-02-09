package com.example.inventory.repository;

import com.example.inventory.model.Customer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import java.util.List;

public interface CustomerRepository extends JpaRepository<Customer, Long> {
    List<Customer> findByNameContainingIgnoreCase(String name);

    List<Customer> findByMobileContaining(String mobile);

    List<Customer> findTop10ByOrderByLastModifiedDateDesc();

    Customer findByMobile(String mobile);

    @Query("SELECT c FROM Customer c WHERE CONCAT(c.name, ' ', c.mobile, ' ', c.address) LIKE %?1%")
    Page<Customer> search(String keyword, Pageable pageable);
}
