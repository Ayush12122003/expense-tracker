package com.ayush.expensetracker.dto;

import com.ayush.expensetracker.entity.Expense;
import java.math.BigDecimal;
import java.time.LocalDate;

public record ExpenseResponse(Long id, String title, String category, BigDecimal amount, LocalDate date, String notes) {
    public static ExpenseResponse from(Expense e) {
        return new ExpenseResponse(e.getId(), e.getTitle(), e.getCategory(), e.getAmount(), e.getDate(), e.getNotes());
    }
}
