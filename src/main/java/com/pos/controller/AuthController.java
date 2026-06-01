package com.pos.controller;

import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class AuthController {

    @GetMapping("/login")
    public String loginPage(HttpSession session, Model model) {
        String error = (String) session.getAttribute("loginError");
        if (error != null) {
            model.addAttribute("loginError", error);
            session.removeAttribute("loginError");
        }
        String success = (String) session.getAttribute("loginSuccess");
        if (success != null) {
            model.addAttribute("loginSuccess", success);
            session.removeAttribute("loginSuccess");
        }
        return "login";
    }

    @GetMapping("/dashboard")
    public String dashboard() {
        return "dashboard";
    }
}
