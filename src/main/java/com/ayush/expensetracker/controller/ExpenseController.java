package com.ayush.expensetracker.controller;

import com.ayush.expensetracker.dto.ExpenseRequest;
import com.ayush.expensetracker.dto.ExpenseResponse;
import com.ayush.expensetracker.entity.User;
import com.ayush.expensetracker.service.ExpenseService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/expenses")
public class ExpenseController {

    private final ExpenseService service;

    public ExpenseController(ExpenseService service) { this.service = service; }

    @GetMapping
    public List<ExpenseResponse> list(@AuthenticationPrincipal User user) { return service.list(user); }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ExpenseResponse create(@AuthenticationPrincipal User user, @Valid @RequestBody ExpenseRequest r) {
        return service.create(user, r);
    }

    @PutMapping("/{id}")
    public ExpenseResponse update(@AuthenticationPrincipal User user, @PathVariable Long id,
                                  @Valid @RequestBody ExpenseRequest r) {
        return service.update(user, id, r);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@AuthenticationPrincipal User user, @PathVariable Long id) { service.delete(user, id); }
}
