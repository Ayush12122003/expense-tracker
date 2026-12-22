package com.ayush.expensetracker.controller;

import com.ayush.expensetracker.entity.User;
import com.ayush.expensetracker.service.ExpenseService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.Map;

/** RESTful endpoints that feed the Chart.js dashboards. */
@RestController
@RequestMapping("/api/analytics")
public class AnalyticsController {

    private final ExpenseService service;

    public AnalyticsController(ExpenseService service) { this.service = service; }

    @GetMapping("/category")
    public Map<String, BigDecimal> byCategory(@AuthenticationPrincipal User user) {
        return service.categoryTotals(user);
    }

    @GetMapping("/monthly")
    public Map<String, BigDecimal> monthly(@AuthenticationPrincipal User user) {
        return service.monthlyTotals(user);
    }
}
