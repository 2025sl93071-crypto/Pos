package com.pos.controller;

import com.pos.entity.User;
import com.pos.service.UserService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin")
public class AdminController {

    private final UserService userService;

    public AdminController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/users")
    public String listUsers(Model model) {
        model.addAttribute("users", userService.findAll());
        model.addAttribute("newUser", new User());
        return "admin/users";
    }

    @PostMapping("/users/create")
    public String createUser(@ModelAttribute User user, RedirectAttributes ra) {
        if (user.getUsername().isBlank() || user.getPassword().isBlank()) {
            ra.addFlashAttribute("error", "Username and password are required.");
            return "redirect:/admin/users";
        }
        userService.createUser(user);
        ra.addFlashAttribute("success", "User created.");
        return "redirect:/admin/users";
    }

    @PostMapping("/users/{id}/unlock")
    public String unlockUser(@PathVariable Long id, RedirectAttributes ra) {
        userService.unlockUser(id);
        ra.addFlashAttribute("success", "User unlocked.");
        return "redirect:/admin/users";
    }

    @PostMapping("/users/{id}/toggle")
    public String toggleUser(@PathVariable Long id, RedirectAttributes ra) {
        userService.toggleEnabled(id);
        ra.addFlashAttribute("success", "User status updated.");
        return "redirect:/admin/users";
    }
}
