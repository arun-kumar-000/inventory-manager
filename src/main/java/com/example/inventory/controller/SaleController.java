package com.example.inventory.controller;

import com.example.inventory.model.Sale;
import com.example.inventory.service.CustomerService;
import com.example.inventory.service.ProductService;
import com.example.inventory.service.SaleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/sales")
public class SaleController {

    @GetMapping
    public String index() {
        return "redirect:/sales/list";
    }

    @Autowired
    private SaleService saleService;

    @Autowired
    private ProductService productService;

    @Autowired
    private CustomerService customerService;

    @GetMapping("/new")
    public String newSaleForm(Model model) {
        model.addAttribute("sale", new Sale());
        model.addAttribute("listProducts", productService.listAll()); // For data attributes if needed
        return "sales";
    }

    @PostMapping("/save")
    @ResponseBody
    public org.springframework.http.ResponseEntity<?> saveSale(@RequestBody Sale sale) {
        try {
            if (sale.getCustomer() != null) {
                com.example.inventory.model.Customer savedCus = customerService.saveCustomer(sale.getCustomer());
                sale.setCustomer(savedCus);
            }
            Sale savedSale = saleService.saveSale(sale);
            return org.springframework.http.ResponseEntity.ok(savedSale);
        } catch (Exception e) {
            e.printStackTrace();
            return org.springframework.http.ResponseEntity.badRequest().body("ERROR: " + e.getMessage());
        }
    }

    @GetMapping("/print/{id}")
    public String printSale(@PathVariable Long id, Model model) {
        Sale sale = saleService.getSaleById(id);
        model.addAttribute("sale", sale);
        return "sales_print";
    }

    @GetMapping("/list")
    public String listSales(Model model,
            @RequestParam(defaultValue = "1") int pageNo,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(defaultValue = "id") String sortField,
            @RequestParam(defaultValue = "desc") String sortDir,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) @org.springframework.format.annotation.DateTimeFormat(iso = org.springframework.format.annotation.DateTimeFormat.ISO.DATE) java.time.LocalDate fromDate,
            @RequestParam(required = false) @org.springframework.format.annotation.DateTimeFormat(iso = org.springframework.format.annotation.DateTimeFormat.ISO.DATE) java.time.LocalDate toDate) {
        try {

            // Safety check for pageNo
            if (pageNo < 1)
                pageNo = 1;

            Page<Sale> page;
            if (keyword != null && !keyword.isEmpty()) {
                page = saleService.searchSalesPaginated(keyword, pageNo, pageSize, sortField, sortDir, fromDate,
                        toDate);
                model.addAttribute("keyword", keyword);
            } else {
                page = saleService.findPaginated(pageNo, pageSize, sortField, sortDir, fromDate, toDate);
            }

            model.addAttribute("listSales", page.getContent());
            model.addAttribute("currentPage", pageNo);
            // Ensure totalPages is at least 1 to avoid Thymeleaf sequence errors on empty
            // list
            int totalPages = page.getTotalPages();
            model.addAttribute("totalPages", totalPages > 0 ? totalPages : 1);
            model.addAttribute("totalItems", page.getTotalElements());
            model.addAttribute("sortField", sortField);
            model.addAttribute("sortDir", sortDir);
            model.addAttribute("reverseSortDir", sortDir.equals("asc") ? "desc" : "asc");
            model.addAttribute("fromDate", fromDate);
            model.addAttribute("toDate", toDate);

            return "sales_list";
        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException("Error listing sales: " + e.getMessage(), e);
        }
    }
}
