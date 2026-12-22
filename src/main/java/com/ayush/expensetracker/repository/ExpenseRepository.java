package com.ayush.expensetracker.repository;

import com.ayush.expensetracker.entity.Expense;
import com.ayush.expensetracker.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface ExpenseRepository extends JpaRepository<Expense, Long> {

    List<Expense> findByUserOrderByDateDesc(User user);

    Optional<Expense> findByIdAndUser(Long id, User user);

    @Query("select e.category, sum(e.amount) from Expense e where e.user = :user group by e.category order by sum(e.amount) desc")
    List<Object[]> totalsByCategory(@Param("user") User user);

    @Query("select year(e.date), month(e.date), sum(e.amount) from Expense e where e.user = :user " +
           "group by year(e.date), month(e.date) order by year(e.date), month(e.date)")
    List<Object[]> totalsByMonth(@Param("user") User user);

    @Query("select e from Expense e join fetch e.user order by e.date desc")
    List<Expense> findAllWithUser();

    @Query("select e.user.id, count(e), sum(e.amount) from Expense e group by e.user.id")
    List<Object[]> summaryByUser();
}
