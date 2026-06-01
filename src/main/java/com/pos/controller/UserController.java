package com.pos.controller;

import com.pos.entity.User;
import com.pos.service.UserService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/user")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/profile")
    public String profile(@AuthenticationPrincipal UserDetails auth, Model model) {
        User user = userService.findByUsername(auth.getUsername());
        model.addAttribute("user", user);
        return "user/profile";
    }

    @PostMapping("/profile")
    public String updateProfile(@AuthenticationPrincipal UserDetails auth,
                                @RequestParam String fullName,
                                @RequestParam String email,
                                @RequestParam String phone,
                                RedirectAttributes ra) {
        User user = userService.findByUsername(auth.getUsername());
        userService.updateProfile(user.getId(), fullName, email, phone);
        ra.addFlashAttribute("success", "Profile updated successfully.");
        return "redirect:/user/profile";
    }

    @GetMapping("/change-password")
    public String changePasswordForm() {
        return "user/change-password";
    }

    @PostMapping("/change-password")
    public String changePassword(@AuthenticationPrincipal UserDetails auth,
                                 @RequestParam String currentPassword,
                                 @RequestParam String newPassword,
                                 @RequestParam String confirmPassword,
                                 RedirectAttributes ra) {
        if (!newPassword.equals(confirmPassword)) {
            ra.addFlashAttribute("error", "New passwords do not match.");
            return "redirect:/user/change-password";
        }
        User user = userService.findByUsername(auth.getUsername());
        userService.changePassword(user.getId(), newPassword);
        ra.addFlashAttribute("success", "Password changed successfully.");
        return "redirect:/user/profile";
    }
}
