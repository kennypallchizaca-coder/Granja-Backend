package com.example.sistema.presupuestos.repositories;

import java.time.YearMonth;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.sistema.presupuestos.entities.Budget;

public interface BudgetRepository extends JpaRepository<Budget, Long> {

	List<Budget> findByUserId(Long userId);

	Optional<Budget> findByIdAndUserId(Long id, Long userId);

	Optional<Budget> findByUserIdAndCategoryIdAndMonth(Long userId, Long categoryId, YearMonth month);

	boolean existsByUserIdAndCategoryIdAndMonth(Long userId, Long categoryId, YearMonth month);
}
