package com.example.inventory.controller;

import com.example.inventory.model.AppPage;
import com.example.inventory.repository.AppPageRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/pages")
public class AppPageController {

    @Autowired
    private AppPageRepository pageRepository;

    @Autowired
    private com.example.inventory.service.UserService userService;

    @GetMapping("/list")
    public String listPages(Model model) {
        model.addAttribute("listPages", pageRepository.findAll());
        model.addAttribute("activePage", "pages");
        return "page_list";
    }

    @GetMapping("/new")
    public String showNewPageForm(Model model) {
        model.addAttribute("page", new AppPage());
        model.addAttribute("activePage", "pages");
        return "page_entry";
    }

    @PostMapping("/save")
    public String savePage(@ModelAttribute("page") AppPage page, Model model) {
        try {
            pageRepository.save(page);
            return "redirect:/pages/list";
        } catch (Exception e) {
            model.addAttribute("errorMessage", "Error saving page: " + e.getMessage());
            model.addAttribute("activePage", "pages");
            return "page_entry";
        }
    }

    @GetMapping("/edit/{id}")
    public String showEditPageForm(@PathVariable("id") Long id, Model model) {
        AppPage page = pageRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Invalid page Id:" + id));
        model.addAttribute("page", page);
        model.addAttribute("activePage", "pages");
        return "page_entry";
    }

    @GetMapping("/delete/{id}")
    public String deletePage(@PathVariable("id") Long id) {
        // First remove this page from any users who have access to it
        java.util.List<com.example.inventory.model.User> users = userService.listAll();
        for (com.example.inventory.model.User user : users) {
            boolean removed = user.getAccessiblePages().removeIf(p -> p.getId().equals(id));
            if (removed) {
                userService.save(user); // distinct from update, but save handles merge
            }
        }
        pageRepository.deleteById(id);
        return "redirect:/pages/list";
    }
}
