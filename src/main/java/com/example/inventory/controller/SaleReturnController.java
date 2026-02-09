package com.example.inventory.controller;

import com.example.inventory.model.SaleReturn;
import com.example.inventory.service.CustomerService;
import com.example.inventory.service.ProductService;
import com.example.inventory.service.SaleReturnService;
import com.example.inventory.service.SaleService;
import com.example.inventory.model.Sale;
import com.example.inventory.model.SaleItem;
import java.util.Map;
import java.util.HashMap;
import java.util.List;
import java.util.ArrayList;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDate;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/returns")
public class SaleReturnController {

    @Autowired
    private SaleReturnService returnService;

    @Autowired
    private ProductService productService;

    @Autowired
    private CustomerService customerService;

    @Autowired
    private SaleService saleService;

    @GetMapping("/new")
    public String newReturn(Model model) {
        model.addAttribute("saleReturn", new SaleReturn());
        model.addAttribute("listProducts", productService.listAll());
        return "returns"; // Template name
    }

    @PostMapping("/save")
    @ResponseBody
    public Map<String, Object> saveReturn(@RequestBody SaleReturn saleReturn) {
        Map<String, Object> response = new HashMap<>();
        try {
            // Do NOT save customer here if only ID is present.
            // The service/JPA will handle linking if ID is set.
            SaleReturn saved = returnService.saveReturn(saleReturn);
            response.put("status", "SUCCESS");
            response.put("id", saved.getId());
        } catch (Exception e) {
            e.printStackTrace();
            // Get root cause
            Throwable root = e;
            while (root.getCause() != null && root.getCause() != root) {
                root = root.getCause();
            }
            response.put("status", "ERROR");
            response.put("message", root.getClass().getName() + ": " + root.getMessage());
        }
        return response;
    }

    @GetMapping("/print/{id}")
    public String printReturn(@PathVariable Long id, Model model) {
        SaleReturn saleReturn = returnService.getReturnById(id);
        model.addAttribute("saleReturn", saleReturn);
        return "returns_print";
    }

    @GetMapping("/list")
    public String listReturns(Model model,
            @RequestParam(defaultValue = "1") int pageNo,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(defaultValue = "id") String sortField,
            @RequestParam(defaultValue = "desc") String sortDir,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fromDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate toDate) {

        if (pageNo < 1)
            pageNo = 1;

        Page<SaleReturn> page;
        if (keyword != null && !keyword.isEmpty()) {
            page = returnService.searchReturnsPaginated(keyword, pageNo, pageSize, sortField, sortDir, fromDate,
                    toDate);
            model.addAttribute("keyword", keyword);
        } else {
            page = returnService.findPaginated(pageNo, pageSize, sortField, sortDir, fromDate, toDate);
        }

        model.addAttribute("listReturns", page.getContent());
        model.addAttribute("currentPage", pageNo);
        model.addAttribute("totalPages", page.getTotalPages() > 0 ? page.getTotalPages() : 1);
        model.addAttribute("totalItems", page.getTotalElements());
        model.addAttribute("sortField", sortField);
        model.addAttribute("sortDir", sortDir);
        model.addAttribute("reverseSortDir", sortDir.equals("asc") ? "desc" : "asc");
        model.addAttribute("fromDate", fromDate);
        model.addAttribute("toDate", toDate);

        return "returns_list";
    }

    @GetMapping("/api/sale-details")
    @ResponseBody
    public Map<String, Object> getSaleDetails(@RequestParam Long saleId) {
        Map<String, Object> response = new HashMap<>();
        try {
            Sale sale = saleService.getSaleById(saleId);
            Map<Long, Integer> returnedQtyMap = returnService.getReturnedQuantities(saleId);

            List<Map<String, Object>> items = new ArrayList<>();
            for (SaleItem item : sale.getItems()) {
                Map<String, Object> itemMap = new HashMap<>();
                itemMap.put("productId", item.getProduct().getId());
                itemMap.put("productName", item.getProduct().getName());
                itemMap.put("rate", item.getRate());
                itemMap.put("soldQty", item.getQuantity());
                itemMap.put("returnedQty", returnedQtyMap.getOrDefault(item.getProduct().getId(), 0));
                items.add(itemMap);
            }

            Map<String, Object> saleDto = new HashMap<>();
            saleDto.put("id", sale.getId());
            saleDto.put("saleNumber", sale.getSaleNumber());
            saleDto.put("saleDate", sale.getSaleDate());
            if (sale.getCustomer() != null) {
                Map<String, Object> custDto = new HashMap<>();
                custDto.put("id", sale.getCustomer().getId());
                custDto.put("name", sale.getCustomer().getName());
                custDto.put("mobile", sale.getCustomer().getMobile());
                saleDto.put("customer", custDto);
            }

            response.put("sale", saleDto);
            response.put("items", items);
            response.put("status", "SUCCESS");
        } catch (Exception e) {
            response.put("status", "ERROR");
            response.put("status", "ERROR");
            response.put("message", e.getMessage());
            e.printStackTrace(); // Log error to console
        }
        return response;
    }
}
