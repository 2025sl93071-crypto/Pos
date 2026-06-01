package com.pos.controller;

import com.pos.repository.AuditLogRepository;
import com.pos.service.BillingService;
import com.pos.service.UserService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Controller
@RequestMapping("/reports")
public class ReportController {

    private final AuditLogRepository auditRepo;
    private final BillingService billingService;
    private final UserService userService;

    public ReportController(AuditLogRepository auditRepo, BillingService billingService, UserService userService) {
        this.auditRepo = auditRepo;
        this.billingService = billingService;
        this.userService = userService;
    }

    @GetMapping("/login")
    public String loginReport(@AuthenticationPrincipal UserDetails auth,
                              @RequestParam(required = false) String user,
                              Model model) {
        boolean isAdmin = auth.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));

        if (isAdmin) {
            model.addAttribute("users", userService.findAll());
            model.addAttribute("selectedUser", user);
            model.addAttribute("logs", (user != null && !user.isBlank())
                    ? auditRepo.findByUsernameOrderByTimestampDesc(user)
                    : auditRepo.findAllByOrderByTimestampDesc());
        } else {
            model.addAttribute("logs", auditRepo.findByUsernameOrderByTimestampDesc(auth.getUsername()));
        }

        model.addAttribute("isAdmin", isAdmin);
        return "report/login-report";
    }

    @GetMapping("/sales")
    public String salesReport(@AuthenticationPrincipal UserDetails auth,
                              @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
                              @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
                              @RequestParam(required = false) String user,
                              Model model) {
        boolean isAdmin = auth.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));

        if (isAdmin) {
            model.addAttribute("users", userService.findAll());
            model.addAttribute("selectedUser", user);
        }

        if (from != null) {
            LocalDate endDate = (to != null) ? to : from;
            LocalDateTime start = from.atStartOfDay();
            LocalDateTime end = endDate.atTime(23, 59, 59);

            String billedBy = isAdmin ? (user != null && !user.isBlank() ? user : null) : auth.getUsername();

            model.addAttribute("bills", billedBy != null
                    ? billingService.findByUserAndDateRange(billedBy, start, end)
                    : billingService.findByDateRange(start, end));
            model.addAttribute("from", from);
            model.addAttribute("to", endDate);
        }

        model.addAttribute("isAdmin", isAdmin);
        return "report/sales-report";
    }
}
