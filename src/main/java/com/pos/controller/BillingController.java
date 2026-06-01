package com.pos.controller;

import com.pos.dto.BillRequest;
import com.pos.entity.BillHeader;
import com.pos.repository.ProductRepository;
import com.pos.service.BillingService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/billing")
public class BillingController {

    private final BillingService billingService;
    private final ProductRepository productRepo;

    public BillingController(BillingService billingService, ProductRepository productRepo) {
        this.billingService = billingService;
        this.productRepo = productRepo;
    }

    @GetMapping
    public String billingPage(Model model) {
        model.addAttribute("products", productRepo.findByActiveTrue());
        return "billing/billing";
    }

    @PostMapping("/submit")
    public String submitBill(@ModelAttribute BillRequest request,
                             @AuthenticationPrincipal UserDetails auth,
                             Model model) {
        BillHeader bill = billingService.saveBill(request.getItems(), request.getAmountReceived(), auth.getUsername());
        return "redirect:/billing/confirm/" + bill.getId();
    }

    @GetMapping("/confirm/{id}")
    public String confirmation(@PathVariable Long id, Model model) {
        model.addAttribute("bill", billingService.findById(id));
        return "billing/confirm";
    }
}
