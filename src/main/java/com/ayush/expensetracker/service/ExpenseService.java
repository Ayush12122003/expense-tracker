package com.ayush.expensetracker.service;

import com.ayush.expensetracker.dto.ExpenseRequest;
import com.ayush.expensetracker.dto.ExpenseResponse;
import com.ayush.expensetracker.entity.Expense;
import com.ayush.expensetracker.entity.User;
import com.ayush.expensetracker.repository.ExpenseRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class ExpenseService {

    private final ExpenseRepository repo;

    public ExpenseService(ExpenseRepository repo) { this.repo = repo; }

    public List<ExpenseResponse> list(User user) {
        return repo.findByUserOrderByDateDesc(user).stream().map(ExpenseResponse::from).toList();
    }

    public ExpenseResponse create(User user, ExpenseRequest r) {
        Expense e = new Expense();
        e.setUser(user);
        apply(e, r);
        return ExpenseResponse.from(repo.save(e));
    }

    public ExpenseResponse update(User user, Long id, ExpenseRequest r) {
        Expense e = find(user, id);
        apply(e, r);
        return ExpenseResponse.from(repo.save(e));
    }

    public void delete(User user, Long id) {
        repo.delete(find(user, id));
    }

    public Map<String, BigDecimal> categoryTotals(User user) {
        Map<String, BigDecimal> out = new LinkedHashMap<>();
        for (Object[] row : repo.totalsByCategory(user)) out.put((String) row[0], (BigDecimal) row[1]);
        return out;
    }

    public Map<String, BigDecimal> monthlyTotals(User user) {
        Map<String, BigDecimal> out = new LinkedHashMap<>();
        for (Object[] row : repo.totalsByMonth(user)) {
            out.put(String.format("%d-%02d", ((Number) row[0]).intValue(), ((Number) row[1]).intValue()), (BigDecimal) row[2]);
        }
        return out;
    }

    private Expense find(User user, Long id) {
        return repo.findByIdAndUser(id, user)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Expense not found"));
    }

    private void apply(Expense e, ExpenseRequest r) {
        e.setTitle(r.title());
        e.setCategory(r.category());
        e.setAmount(r.amount());
        e.setDate(r.date());
        e.setNotes(r.notes());
    }
}
