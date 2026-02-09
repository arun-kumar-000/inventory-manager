package com.example.inventory.controller;

import com.example.inventory.model.Product;
import com.example.inventory.service.ProductService;
import com.example.inventory.service.VendorService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.servlet.ModelAndView;

import java.util.List;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.RequestMethod;

@Controller
public class ProductController {
    @Autowired
    private ProductService service;

    @Autowired
    private VendorService vendorService;

    @RequestMapping("/")
    public String viewHomePage(Model model) {
        return findPaginated(1, "name", "asc", null, model);
    }

    @RequestMapping("/page/{pageNo}")
    public String findPaginated(@PathVariable(value = "pageNo") int pageNo,
            @org.springframework.web.bind.annotation.RequestParam("sortField") String sortField,
            @org.springframework.web.bind.annotation.RequestParam("sortDir") String sortDir,
            @org.springframework.web.bind.annotation.RequestParam(value = "keyword", required = false) String keyword,
            Model model) {
        if (keyword != null && keyword.trim().isEmpty()) {
            keyword = null;
        }
        int pageSize = 5;
        org.springframework.data.domain.Page<Product> page = service.findPaginated(pageNo, pageSize, sortField,
                sortDir, keyword);
        List<Product> listProducts = page.getContent();

        model.addAttribute("currentPage", pageNo);
        model.addAttribute("totalPages", page.getTotalPages());
        model.addAttribute("totalItems", page.getTotalElements());

        model.addAttribute("sortField", sortField);
        model.addAttribute("sortDir", sortDir);
        model.addAttribute("keyword", keyword);
        model.addAttribute("reverseSortDir", sortDir.equals("asc") ? "desc" : "asc");

        model.addAttribute("listProducts", listProducts);
        return "index";
    }

    @RequestMapping("/product/new")
    public String showNewProductForm(Model model) {
        Product product = new Product();
        model.addAttribute("product", product);
        model.addAttribute("listVendors", vendorService.listAll());
        return "new_product";
    }

    @RequestMapping(value = "/product/save", method = RequestMethod.POST)
    public String saveProduct(@ModelAttribute("product") Product product,
            org.springframework.validation.BindingResult result,
            Model model,
            @RequestParam("image") MultipartFile multipartFile) throws IOException {

        if (!multipartFile.isEmpty()) {
            String fileName = StringUtils.cleanPath(multipartFile.getOriginalFilename());
            product.setImagePath(fileName);
            Product savedProduct = service.save(product); // Save first to get ID if needed, or just save

            String uploadDir = "product-images/";
            saveFile(uploadDir, fileName, multipartFile);
        } else {
            // Keep existing image if not provided
            if (product.getId() != null) {
                Product existing = service.get(product.getId());
                if (existing != null) {
                    product.setImagePath(existing.getImagePath());
                }
            }
            service.save(product);
        }
        if (result.hasErrors()) {
            model.addAttribute("listVendors", vendorService.listAll());
            System.out.println("Save Validation Errors: " + result.getAllErrors());
            return "new_product";
        }
        return "redirect:/";
    }

    public static void saveFile(String uploadDir, String fileName,
            MultipartFile multipartFile) throws IOException {
        Path uploadPath = Paths.get(uploadDir);

        if (!Files.exists(uploadPath)) {
            Files.createDirectories(uploadPath);
        }

        try (java.io.InputStream inputStream = multipartFile.getInputStream()) {
            Path filePath = uploadPath.resolve(fileName);
            Files.copy(inputStream, filePath, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            throw new IOException("Could not save image file: " + fileName, e);
        }
    }

    @RequestMapping("/edit/{id}")
    public ModelAndView showEditProductForm(@PathVariable(name = "id") Long id) {
        ModelAndView mav = new ModelAndView("new_product");
        Product product = service.get(id);
        mav.addObject("product", product);
        mav.addObject("listVendors", vendorService.listAll());
        return mav;
    }

    @RequestMapping("/delete/{id}")
    public String deleteProduct(@PathVariable(name = "id") Long id,
            @org.springframework.web.bind.annotation.RequestParam(value = "page", required = false, defaultValue = "1") int page,
            @org.springframework.web.bind.annotation.RequestParam(value = "sortField", required = false, defaultValue = "name") String sortField,
            @org.springframework.web.bind.annotation.RequestParam(value = "sortDir", required = false, defaultValue = "asc") String sortDir,
            @org.springframework.web.bind.annotation.RequestParam(value = "keyword", required = false) String keyword) {
        service.delete(id);
        String redirectUrl = "redirect:/page/" + page + "?sortField=" + sortField + "&sortDir=" + sortDir;
        if (keyword != null) {
            redirectUrl += "&keyword=" + keyword;
        }
        return redirectUrl;
    }
}
