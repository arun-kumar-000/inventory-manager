package com.example.inventory.controller;

import com.example.inventory.model.InvoiceEntry;
import com.example.inventory.model.PoEntry;
import com.example.inventory.model.PoItems;
import com.example.inventory.service.ProductService;
import com.example.inventory.service.TransactionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
public class TransactionController {

    @Autowired
    private TransactionService transactionService;

    @Autowired
    private ProductService productService;

    @Autowired
    private com.example.inventory.service.VendorService vendorService;

    @Autowired
    private com.example.inventory.repository.CategoryRepository categoryRepository;

    // Purchase Order Routes

    @GetMapping("/po/list")
    public String viewPoList(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id") String sortField,
            @RequestParam(defaultValue = "desc") String sortDir,
            @RequestParam(required = false) String keyword,
            Model model) {

        org.springframework.data.domain.Page<PoEntry> pagePos = transactionService.listPos(page, size, sortField,
                sortDir, keyword);

        model.addAttribute("listPos", pagePos.getContent());
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", pagePos.getTotalPages());
        model.addAttribute("totalItems", pagePos.getTotalElements());
        model.addAttribute("sortField", sortField);
        model.addAttribute("sortDir", sortDir);
        model.addAttribute("keyword", keyword);
        model.addAttribute("reverseSortDir", sortDir.equals("asc") ? "desc" : "asc");

        return "po_list";
    }

    @GetMapping("/po/new")
    public String showNewPoForm(Model model) {
        PoEntry po = new PoEntry();
        // Do not add initial item row, let user add via search
        model.addAttribute("po", po);
        List<com.example.inventory.model.Product> products = productService.listAll();
        model.addAttribute("listProducts", products);
        model.addAttribute("listVendors", vendorService.listAll());

        // Add Categories for Shop-Style UI
        List<com.example.inventory.model.Category> categories = categoryRepository.findAll();
        model.addAttribute("categories", categories);

        java.util.Set<String> definedCategoryNames = categories.stream()
                .map(com.example.inventory.model.Category::getName)
                .collect(java.util.stream.Collectors.toSet());

        List<String> missingCategories = products.stream()
                .map(com.example.inventory.model.Product::getCategory)
                .filter(cat -> cat != null && !cat.isEmpty() && !definedCategoryNames.contains(cat))
                .distinct()
                .sorted()
                .collect(java.util.stream.Collectors.toList());

        model.addAttribute("missingCategories", missingCategories);
        return "po_entry";
    }

    @PostMapping("/po/save")
    public String savePo(@ModelAttribute("po") PoEntry po) {
        // Remove empty items if any logic needed, or handled by UI
        transactionService.savePo(po);
        return "redirect:/po/list";
    }

    @GetMapping("/po/edit/{id}")
    public String showEditPoForm(@PathVariable("id") Long id, Model model) {
        PoEntry po = transactionService.getPo(id);
        model.addAttribute("po", po);
        List<com.example.inventory.model.Product> products = productService.listAll();
        model.addAttribute("listProducts", products);
        model.addAttribute("listVendors", vendorService.listAll());

        // Add Categories for Shop-Style UI
        List<com.example.inventory.model.Category> categories = categoryRepository.findAll();
        model.addAttribute("categories", categories);

        java.util.Set<String> definedCategoryNames = categories.stream()
                .map(com.example.inventory.model.Category::getName)
                .collect(java.util.stream.Collectors.toSet());

        List<String> missingCategories = products.stream()
                .map(com.example.inventory.model.Product::getCategory)
                .filter(cat -> cat != null && !cat.isEmpty() && !definedCategoryNames.contains(cat))
                .distinct()
                .sorted()
                .collect(java.util.stream.Collectors.toList());

        model.addAttribute("missingCategories", missingCategories);
        return "po_entry";
    }

    @GetMapping("/po/delete/{id}")
    public String deletePo(@PathVariable("id") Long id) {
        transactionService.deletePo(id);
        return "redirect:/po/list";
    }

    // Invoice Routes

    @GetMapping("/invoice/list")
    public String viewInvoiceList(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id") String sortField,
            @RequestParam(defaultValue = "desc") String sortDir,
            @RequestParam(required = false) String keyword,
            Model model) {

        org.springframework.data.domain.Page<InvoiceEntry> pageInvoices = transactionService.listInvoices(page, size,
                sortField, sortDir, keyword);

        model.addAttribute("listInvoices", pageInvoices.getContent());
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", pageInvoices.getTotalPages());
        model.addAttribute("totalItems", pageInvoices.getTotalElements());
        model.addAttribute("sortField", sortField);
        model.addAttribute("sortDir", sortDir);
        model.addAttribute("keyword", keyword);
        model.addAttribute("reverseSortDir", sortDir.equals("asc") ? "desc" : "asc");

        return "invoice_list";
    }

    @GetMapping("/invoice/new/{poId}")
    public String createInvoiceFromPo(@PathVariable("poId") Long poId, Model model) {
        InvoiceEntry invoice = transactionService.createInvoiceFromPo(poId);
        if (invoice == null) {
            return "redirect:/po/list"; // Handle error appropriately
        }
        model.addAttribute("invoice", invoice);
        model.addAttribute("listProducts", productService.listAll());
        return "invoice_entry";
    }

    @PostMapping("/invoice/save")
    public String saveInvoice(@ModelAttribute("invoice") InvoiceEntry invoice) {
        transactionService.saveInvoice(invoice);
        return "redirect:/invoice/list";
    }

    @GetMapping("/invoice/print/{id}")
    public String printInvoice(@PathVariable("id") Long id, Model model) {
        InvoiceEntry invoice = transactionService.getInvoice(id);
        if (invoice == null) {
            return "redirect:/invoice/list";
        }
        model.addAttribute("invoice", invoice);
        return "invoice_print";
    }
}
