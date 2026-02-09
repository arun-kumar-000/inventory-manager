package com.example.inventory.controller;

import com.example.inventory.model.Vendor;
import com.example.inventory.service.VendorService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/vendor")
public class VendorController {

    @Autowired
    private VendorService service;

    @GetMapping("/list")
    public String listVendors(Model model,
            @RequestParam(defaultValue = "1") int pageNo,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(defaultValue = "name") String sortField,
            @RequestParam(defaultValue = "asc") String sortDir,
            @RequestParam(required = false) String keyword) {

        org.springframework.data.domain.Page<Vendor> page = service.findPaginated(pageNo, pageSize, sortField, sortDir,
                keyword);

        model.addAttribute("listVendors", page.getContent());
        model.addAttribute("currentPage", pageNo);
        model.addAttribute("totalPages", page.getTotalPages() > 0 ? page.getTotalPages() : 1);
        model.addAttribute("totalItems", page.getTotalElements());
        model.addAttribute("sortField", sortField);
        model.addAttribute("sortDir", sortDir);
        model.addAttribute("reverseSortDir", sortDir.equals("asc") ? "desc" : "asc");
        model.addAttribute("keyword", keyword);

        return "vendor_list";
    }

    @GetMapping("/new")
    public String showNewVendorForm(Model model) {
        model.addAttribute("vendor", new Vendor());
        return "vendor_entry";
    }

    @PostMapping("/save")
    public String saveVendor(@ModelAttribute("vendor") Vendor vendor) {
        service.save(vendor);
        return "redirect:/vendor/list";
    }

    @GetMapping("/edit/{id}")
    public String showEditVendorForm(@PathVariable("id") Long id, Model model) {
        Vendor vendor = service.get(id);
        model.addAttribute("vendor", vendor);
        return "vendor_entry";
    }

    @GetMapping("/delete/{id}")
    public String deleteVendor(@PathVariable("id") Long id) {
        service.delete(id);
        return "redirect:/vendor/list";
    }
}
