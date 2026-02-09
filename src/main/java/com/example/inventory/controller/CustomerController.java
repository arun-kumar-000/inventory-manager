package com.example.inventory.controller;

import com.example.inventory.model.Customer;
import com.example.inventory.service.CustomerService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller; // Or RestController for pure API
import org.springframework.web.bind.annotation.*;

import java.util.List;

import org.springframework.ui.Model;

@Controller
public class CustomerController {

    @Autowired
    private CustomerService customerService;

    @GetMapping("/api/customers/search")
    @ResponseBody
    public List<Customer> search(@RequestParam String term) {
        return customerService.searchCustomer(term);
    }

    @GetMapping("/api/customers/recent")
    @ResponseBody
    public List<Customer> getRecent() {
        return customerService.findLast10Customers();
    }

    @PostMapping("/api/customers/save")
    @ResponseBody
    public Customer save(@RequestBody Customer customer) {
        return customerService.saveCustomer(customer);
    }

    @GetMapping("/customers/list")
    public String listCustomers(Model model,
            @RequestParam(defaultValue = "1") int pageNo,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(defaultValue = "name") String sortField,
            @RequestParam(defaultValue = "asc") String sortDir,
            @RequestParam(required = false) String keyword) {

        org.springframework.data.domain.Page<Customer> page = customerService.findPaginated(pageNo, pageSize, sortField,
                sortDir, keyword);

        model.addAttribute("listCustomers", page.getContent());
        model.addAttribute("currentPage", pageNo);

        // Ensure totalPages is at least 1
        int totalPages = page.getTotalPages();
        model.addAttribute("totalPages", totalPages > 0 ? totalPages : 1);

        model.addAttribute("totalItems", page.getTotalElements());
        model.addAttribute("sortField", sortField);
        model.addAttribute("sortDir", sortDir);
        model.addAttribute("reverseSortDir", sortDir.equals("asc") ? "desc" : "asc");
        model.addAttribute("keyword", keyword);

        return "customer_list";
    }
}
