package com.cashly.controller;

import com.cashly.service.ExportService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/export")
public class ExportController {

    private final ExportService exportService;

    public ExportController(ExportService exportService) {
        this.exportService = exportService;
    }

    @GetMapping("/csv")
    public ResponseEntity<String> exportTransactions() {
        return csvResponse(exportService.exportTransactions(), "transactions.csv");
    }

    @GetMapping("/debts")
    public ResponseEntity<String> exportDebts() {
        return csvResponse(exportService.exportDebts(), "debts.csv");
    }

    @GetMapping("/investments")
    public ResponseEntity<String> exportInvestments() {
        return csvResponse(exportService.exportInvestments(), "investments.csv");
    }

    @GetMapping("/all")
    public ResponseEntity<String> exportAll() {
        return csvResponse(exportService.exportAll(), "all-finance-data.csv");
    }

    private ResponseEntity<String> csvResponse(String csv, String filename) {
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + filename + "\"")
                .contentType(MediaType.parseMediaType("text/csv"))
                .body(csv);
    }
}
