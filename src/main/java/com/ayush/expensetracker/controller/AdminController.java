package com.ayush.expensetracker.controller;

import com.ayush.expensetracker.repository.ExpenseRepository;
import com.ayush.expensetracker.repository.UserRepository;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.*;

/** Role-based access control: only ROLE_ADMIN reaches these (see SecurityConfig). */
@RestController
@RequestMapping("/api/admin")
public class AdminController {

    private final UserRepository users;
    private final ExpenseRepository expenses;

    public AdminController(UserRepository users, ExpenseRepository expenses) {
        this.users = users;
        this.expenses = expenses;
    }

    @GetMapping("/users")
    public List<Map<String, Object>> users() {
        Map<Long, Object[]> stats = new HashMap<>();
        for (Object[] r : expenses.summaryByUser()) stats.put((Long) r[0], r);

        return users.findAll().stream().map(u -> {
            Object[] s = stats.get(u.getId());
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("id", u.getId());
            m.put("name", u.getName());
            m.put("email", u.getEmail());
            m.put("role", u.getRole().name());
            m.put("expenseCount", s == null ? 0L : s[1]);
            m.put("totalSpent", s == null ? BigDecimal.ZERO : s[2]);
            return m;
        }).toList();
    }

    @GetMapping("/expenses")
    public List<Map<String, Object>> allExpenses() {
        return expenses.findAllWithUser().stream().map(e -> {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("id", e.getId());
            m.put("date", e.getDate());
            m.put("userName", e.getUser().getName());
            m.put("userEmail", e.getUser().getEmail());
            m.put("title", e.getTitle());
            m.put("category", e.getCategory());
            m.put("amount", e.getAmount());
            return m;
        }).toList();
    }
}