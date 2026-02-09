package com.example.inventory.controller;

import com.example.inventory.model.User;
import com.example.inventory.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import java.util.List;

@Controller
public class UserController {

    @Autowired
    private UserService userService;

    @Autowired
    private com.example.inventory.repository.AppPageRepository pageRepository;

    @GetMapping("/users/list")
    public String listUsers(Model model) {
        return listByPage(model, 1, "id", "asc", null);
    }

    @GetMapping("/users/page/{pageNo}")
    public String listByPage(Model model,
            @PathVariable(value = "pageNo") int pageNo,
            @RequestParam(defaultValue = "id") String sortField,
            @RequestParam(defaultValue = "asc") String sortDir,
            @RequestParam(required = false) String keyword) {
        Page<User> page = userService.listByPage(pageNo, sortField, sortDir, keyword);
        List<User> listUsers = page.getContent();

        model.addAttribute("currentPage", pageNo);
        model.addAttribute("totalPages", page.getTotalPages());
        model.addAttribute("totalItems", page.getTotalElements());
        model.addAttribute("sortField", sortField);
        model.addAttribute("sortDir", sortDir);
        model.addAttribute("reverseSortDir", sortDir.equals("asc") ? "desc" : "asc");
        model.addAttribute("courseKeyword", keyword); // consistent naming if reused
        model.addAttribute("listUsers", listUsers);
        model.addAttribute("activePage", "users");

        return "user_list";
    }

    @GetMapping("/users/new")
    public String showNewUserForm(Model model) {
        User user = new User();
        user.setRole("USER"); // Default role
        model.addAttribute("user", user);
        model.addAttribute("listAllPages", pageRepository.findAll());
        model.addAttribute("activePage", "users");
        return "user_entry";
    }

    @PostMapping("/users/save")
    public String saveUser(@ModelAttribute("user") User user) {
        userService.save(user);
        return "redirect:/users/list";
    }

    @GetMapping("/users/edit/{id}")
    public String showEditUserForm(@PathVariable(name = "id") Long id, Model model) {
        User user = userService.get(id);
        model.addAttribute("user", user);
        model.addAttribute("listAllPages", pageRepository.findAll());
        model.addAttribute("activePage", "users");
        return "user_entry";
    }

    @GetMapping("/users/delete/{id}")
    public String deleteUser(@PathVariable(name = "id") Long id) {
        userService.delete(id);
        return "redirect:/users/list";
    }

    @GetMapping("/settings")
    public String showSettings(Model model, @AuthenticationPrincipal UserDetails customUser) {
        User user = userService.getByUsername(customUser.getUsername());
        // Do not send password to UI for safety, or keep it empty
        user.setPassword("");
        model.addAttribute("user", user);
        model.addAttribute("activePage", "settings");
        return "settings";
    }

    @PostMapping("/settings/save")
    public String saveSettings(@ModelAttribute("user") User user) {
        // Re-fetch logic or specific update handling
        userService.update(user);
        return "redirect:/settings?settingsSaved=true";
    }
}
