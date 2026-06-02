package com.pos.controller;

import com.lowagie.text.*;
import com.lowagie.text.Font;
import com.lowagie.text.pdf.*;
import com.pos.entity.BillHeader;
import com.pos.entity.BillItem;
import com.pos.repository.AuditLogRepository;
import com.pos.service.BillingService;
import com.pos.service.UserService;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.awt.Color;
import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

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

    @GetMapping("/sales/download")
    public void downloadSalesReport(@AuthenticationPrincipal UserDetails auth,
                                    @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
                                    @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
                                    @RequestParam(required = false) String user,
                                    HttpServletResponse response) throws IOException, DocumentException {

        boolean isAdmin = auth.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));

        LocalDate fromDate = (from != null) ? from : LocalDate.now();
        LocalDate toDate = (to != null) ? to : fromDate;
        LocalDateTime start = fromDate.atStartOfDay();
        LocalDateTime end = toDate.atTime(23, 59, 59);

        String billedBy = isAdmin ? (user != null && !user.isBlank() ? user : null) : auth.getUsername();
        List<BillHeader> bills = (billedBy != null)
                ? billingService.findByUserAndDateRange(billedBy, start, end)
                : billingService.findByDateRange(start, end);

        String filename = "sales-report-" + fromDate + "-to-" + toDate + ".pdf";
        response.setContentType("application/pdf");
        response.setHeader("Content-Disposition", "attachment; filename=\"" + filename + "\"");

        Document doc = new Document(PageSize.A4, 36, 36, 50, 36);
        PdfWriter.getInstance(doc, response.getOutputStream());
        doc.open();

        // Fonts
        Font titleFont   = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 18, new Color(108, 99, 255));
        Font subFont     = FontFactory.getFont(FontFactory.HELVETICA, 10, new Color(120, 120, 140));
        Font headFont    = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 9, Color.WHITE);
        Font cellFont    = FontFactory.getFont(FontFactory.HELVETICA, 9, new Color(40, 40, 60));
        Font boldCell    = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 9, new Color(40, 40, 60));
        Font summaryFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10, new Color(108, 99, 255));
        Font billFont    = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 11, new Color(40, 40, 60));

        // Header
        Paragraph title = new Paragraph("POS Pro — Sales Report", titleFont);
        title.setAlignment(Element.ALIGN_LEFT);
        doc.add(title);

        DateTimeFormatter dtf = DateTimeFormatter.ofPattern("dd MMM yyyy");
        String dateRange = fromDate.format(dtf) + " to " + toDate.format(dtf);
        String filterInfo = (billedBy != null) ? "User: " + billedBy : "All Users";
        Paragraph meta = new Paragraph("Period: " + dateRange + "   |   " + filterInfo + "   |   Generated by: " + auth.getUsername(), subFont);
        meta.setSpacingAfter(14);
        doc.add(meta);

        // Separator line
        PdfPTable separator = new PdfPTable(1);
        separator.setWidthPercentage(100);
        PdfPCell sep = new PdfPCell();
        sep.setBackgroundColor(new Color(108, 99, 255));
        sep.setFixedHeight(2);
        sep.setBorder(Rectangle.NO_BORDER);
        separator.addCell(sep);
        separator.setSpacingAfter(16);
        doc.add(separator);

        if (bills.isEmpty()) {
            Paragraph empty = new Paragraph("No sales found for the selected criteria.", subFont);
            empty.setAlignment(Element.ALIGN_CENTER);
            doc.add(empty);
        }

        Color headerBg  = new Color(108, 99, 255);
        Color rowAlt    = new Color(245, 245, 252);
        Color rowNormal = Color.WHITE;

        for (BillHeader bill : bills) {
            // Bill card title
            Paragraph billTitle = new Paragraph(
                "Bill #" + bill.getId() + "   |   " +
                bill.getBillDate().format(DateTimeFormatter.ofPattern("dd MMM yyyy HH:mm")) +
                "   |   Billed by: " + bill.getBilledBy(), billFont);
            billTitle.setSpacingBefore(10);
            billTitle.setSpacingAfter(6);
            doc.add(billTitle);

            // Items table
            PdfPTable table = new PdfPTable(6);
            table.setWidthPercentage(100);
            table.setWidths(new float[]{1.5f, 3.5f, 1.8f, 1.5f, 1f, 1.5f});

            String[] headers = {"Item No", "Description", "Batch No", "Rate", "Qty", "Price"};
            for (String h : headers) {
                PdfPCell hCell = new PdfPCell(new Phrase(h, headFont));
                hCell.setBackgroundColor(headerBg);
                hCell.setPadding(6);
                hCell.setBorder(Rectangle.NO_BORDER);
                hCell.setHorizontalAlignment(Element.ALIGN_CENTER);
                table.addCell(hCell);
            }

            int rowIdx = 0;
            for (BillItem item : bill.getItems()) {
                Color bg = (rowIdx % 2 == 0) ? rowNormal : rowAlt;
                addCell(table, item.getItemNo(), cellFont, bg, Element.ALIGN_CENTER);
                addCell(table, item.getDescription(), cellFont, bg, Element.ALIGN_LEFT);
                addCell(table, item.getBatchNo() != null ? item.getBatchNo() : "-", cellFont, bg, Element.ALIGN_CENTER);
                addCell(table, "Rs. " + item.getRate(), cellFont, bg, Element.ALIGN_RIGHT);
                addCell(table, String.valueOf(item.getQuantity()), cellFont, bg, Element.ALIGN_CENTER);
                addCell(table, "Rs. " + item.getPrice(), boldCell, bg, Element.ALIGN_RIGHT);
                rowIdx++;
            }
            table.setSpacingAfter(4);
            doc.add(table);

            // Summary row
            PdfPTable summary = new PdfPTable(3);
            summary.setWidthPercentage(100);
            summary.setWidths(new float[]{1f, 1f, 1f});

            addSummaryCell(summary, "Total: Rs. " + bill.getTotalAmount(), summaryFont, new Color(235, 235, 250));
            addSummaryCell(summary, "Received: Rs. " + bill.getAmountReceived(), summaryFont, new Color(235, 250, 242));
            addSummaryCell(summary, "Balance: Rs. " + bill.getBalance(), summaryFont, new Color(235, 235, 250));
            summary.setSpacingAfter(18);
            doc.add(summary);
        }

        // Footer
        Paragraph footer = new Paragraph("Generated on " +
            LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd MMM yyyy HH:mm")) +
            " | POS Pro System", subFont);
        footer.setAlignment(Element.ALIGN_CENTER);
        footer.setSpacingBefore(10);
        doc.add(footer);

        doc.close();
    }

    private void addCell(PdfPTable table, String text, Font font, Color bg, int align) {
        PdfPCell cell = new PdfPCell(new Phrase(text, font));
        cell.setBackgroundColor(bg);
        cell.setPadding(5);
        cell.setBorderColor(new Color(220, 220, 230));
        cell.setBorderWidth(0.5f);
        cell.setHorizontalAlignment(align);
        table.addCell(cell);
    }

    private void addSummaryCell(PdfPTable table, String text, Font font, Color bg) {
        PdfPCell cell = new PdfPCell(new Phrase(text, font));
        cell.setBackgroundColor(bg);
        cell.setPadding(7);
        cell.setBorder(Rectangle.NO_BORDER);
        cell.setHorizontalAlignment(Element.ALIGN_CENTER);
        table.addCell(cell);
    }
}
