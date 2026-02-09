package com.example.inventory.controller;

import com.example.inventory.model.StockTransaction;
import com.example.inventory.service.StockTransactionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class StockTransactionController {

    @Autowired
    private StockTransactionService service;

    @GetMapping("/stock-ledger")
    public String viewHomePage(Model model) {
        return viewPage(1, 10, "transactionDate", "desc", null, null, null, model);
    }

    @GetMapping("/stock-ledger/page")
    public String viewPage(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "transactionDate") String sortField,
            @RequestParam(defaultValue = "desc") String sortDir,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) @org.springframework.format.annotation.DateTimeFormat(pattern = "yyyy-MM-dd") java.util.Date fromDate,
            @RequestParam(required = false) @org.springframework.format.annotation.DateTimeFormat(pattern = "yyyy-MM-dd") java.util.Date toDate,
            Model model) {

        try {
            if (fromDate == null) {
                // Default to today start of day
                java.util.Calendar cal = java.util.Calendar.getInstance();
                cal.set(java.util.Calendar.HOUR_OF_DAY, 0);
                cal.set(java.util.Calendar.MINUTE, 0);
                cal.set(java.util.Calendar.SECOND, 0);
                cal.set(java.util.Calendar.MILLISECOND, 0);
                fromDate = cal.getTime();
            }
            if (toDate == null) {
                // Default to today end of day
                java.util.Calendar cal = java.util.Calendar.getInstance();
                cal.set(java.util.Calendar.HOUR_OF_DAY, 23);
                cal.set(java.util.Calendar.MINUTE, 59);
                cal.set(java.util.Calendar.SECOND, 59);
                cal.set(java.util.Calendar.MILLISECOND, 999);
                toDate = cal.getTime();
            } else {
                // Ensure toDate covers the full day
                java.util.Calendar cal = java.util.Calendar.getInstance();
                cal.setTime(toDate);
                cal.set(java.util.Calendar.HOUR_OF_DAY, 23);
                cal.set(java.util.Calendar.MINUTE, 59);
                cal.set(java.util.Calendar.SECOND, 59);
                cal.set(java.util.Calendar.MILLISECOND, 999);
                toDate = cal.getTime();
            }

            Page<StockTransaction> pageTrans = service.listTransactions(page, size, sortField, sortDir, keyword,
                    fromDate, toDate);

            model.addAttribute("listTransactions", pageTrans.getContent());
            model.addAttribute("currentPage", page);
            model.addAttribute("totalPages", pageTrans.getTotalPages());
            model.addAttribute("totalItems", pageTrans.getTotalElements());
            model.addAttribute("sortField", sortField);
            model.addAttribute("sortDir", sortDir);
            model.addAttribute("keyword", keyword);
            model.addAttribute("fromDate", fromDate);
            model.addAttribute("toDate", toDate);
            model.addAttribute("reverseSortDir", sortDir.equals("asc") ? "desc" : "asc");
            model.addAttribute("activePage", "ledger");

            return "stock_ledger";
        } catch (Throwable e) {
            e.printStackTrace();
            model.addAttribute("errorMessage", "Critical Error: " + e.getMessage());
            model.addAttribute("listTransactions", java.util.Collections.emptyList());
            model.addAttribute("currentPage", 1);
            model.addAttribute("totalPages", 0);
            model.addAttribute("totalItems", 0);
            model.addAttribute("sortField", "transactionDate");
            model.addAttribute("sortDir", "desc");
            model.addAttribute("reverseSortDir", "asc");
            model.addAttribute("activePage", "ledger");
            return "stock_ledger";
        }
    }

    @GetMapping("/stock-ledger/export/excel")
    public void exportToExcel(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) @org.springframework.format.annotation.DateTimeFormat(pattern = "yyyy-MM-dd") java.util.Date fromDate,
            @RequestParam(required = false) @org.springframework.format.annotation.DateTimeFormat(pattern = "yyyy-MM-dd") java.util.Date toDate,
            jakarta.servlet.http.HttpServletResponse response) throws java.io.IOException {

        response.setContentType("application/octet-stream");
        String headerKey = "Content-Disposition";
        String headerValue = "attachment; filename=stock_ledger_"
                + new java.text.SimpleDateFormat("yyyy-MM-dd_HH-mm").format(new java.util.Date()) + ".xlsx";
        response.setHeader(headerKey, headerValue);

        if (fromDate == null) {
            java.util.Calendar cal = java.util.Calendar.getInstance();
            cal.set(java.util.Calendar.HOUR_OF_DAY, 0);
            cal.set(java.util.Calendar.MINUTE, 0);
            cal.set(java.util.Calendar.SECOND, 0);
            cal.set(java.util.Calendar.MILLISECOND, 0);
            fromDate = cal.getTime();
        }
        if (toDate == null) {
            java.util.Calendar cal = java.util.Calendar.getInstance();
            cal.set(java.util.Calendar.HOUR_OF_DAY, 23);
            cal.set(java.util.Calendar.MINUTE, 59);
            cal.set(java.util.Calendar.SECOND, 59);
            cal.set(java.util.Calendar.MILLISECOND, 999);
            toDate = cal.getTime();
        } else {
            java.util.Calendar cal = java.util.Calendar.getInstance();
            cal.setTime(toDate);
            cal.set(java.util.Calendar.HOUR_OF_DAY, 23);
            cal.set(java.util.Calendar.MINUTE, 59);
            cal.set(java.util.Calendar.SECOND, 59);
            cal.set(java.util.Calendar.MILLISECOND, 999);
            toDate = cal.getTime();
        }

        // Fetch all data (large page size)
        Page<StockTransaction> pageTrans = service.listTransactions(1, 100000, "transactionDate", "desc", keyword,
                fromDate, toDate);
        java.util.List<StockTransaction> listTrans = pageTrans.getContent();

        try (org.apache.poi.xssf.usermodel.XSSFWorkbook workbook = new org.apache.poi.xssf.usermodel.XSSFWorkbook()) {
            org.apache.poi.ss.usermodel.Sheet sheet = workbook.createSheet("Stock Ledger");

            // Header
            org.apache.poi.ss.usermodel.Row headerRow = sheet.createRow(0);
            String[] headers = { "Date", "Product ID", "Product", "Type", "Ref #", "Quantity", "Performed By" };
            for (int i = 0; i < headers.length; i++) {
                org.apache.poi.ss.usermodel.Cell cell = headerRow.createCell(i);
                cell.setCellValue(headers[i]);
            }

            // Data
            int rowIdx = 1;
            for (StockTransaction trans : listTrans) {
                org.apache.poi.ss.usermodel.Row row = sheet.createRow(rowIdx++);

                row.createCell(0)
                        .setCellValue(trans.getTransactionDate() != null ? trans.getTransactionDate().toString() : "");
                row.createCell(1)
                        .setCellValue(trans.getProduct() != null ? String.valueOf(trans.getProduct().getId()) : "");
                row.createCell(2).setCellValue(trans.getProduct() != null ? trans.getProduct().getName() : "");
                row.createCell(3).setCellValue(trans.getTransactionType());
                row.createCell(4)
                        .setCellValue(trans.getReferenceId() != null ? String.valueOf(trans.getReferenceId()) : "");
                row.createCell(5).setCellValue(trans.getQuantity());
                row.createCell(6).setCellValue(trans.getUser() != null ? trans.getUser().getUsername() : "System");
            }

            workbook.write(response.getOutputStream());
        }
    }
}
