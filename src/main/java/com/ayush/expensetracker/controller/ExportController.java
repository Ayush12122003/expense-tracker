package com.ayush.expensetracker.controller;

import com.ayush.expensetracker.entity.User;
import com.ayush.expensetracker.service.ExportService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;

@RestController
@RequestMapping("/api/export")
public class ExportController {

    private final ExportService export;

    public ExportController(ExportService export) { this.export = export; }

    @GetMapping("/pdf")
    public ResponseEntity<byte[]> pdf(@AuthenticationPrincipal User user) {
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=expenses.pdf")
                .contentType(MediaType.APPLICATION_PDF)
                .body(export.toPdf(user));
    }

    @GetMapping("/excel")
    public ResponseEntity<byte[]> excel(@AuthenticationPrincipal User user) throws IOException {
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=expenses.xlsx")
                .contentType(MediaType.parseMediaType(
                        "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
                .body(export.toExcel(user));
    }
}
