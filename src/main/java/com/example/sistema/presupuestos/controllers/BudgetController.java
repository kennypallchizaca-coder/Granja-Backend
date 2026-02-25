package com.example.sistema.presupuestos.controllers;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.example.sistema.presupuestos.dtos.BudgetRequest;
import com.example.sistema.presupuestos.dtos.BudgetResponse;
import com.example.sistema.presupuestos.services.BudgetService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/budgets")
@Validated
public class BudgetController {

	private final BudgetService budgetService;

	public BudgetController(BudgetService budgetService) {
		this.budgetService = budgetService;
	}

	@GetMapping
	public List<BudgetResponse> list() {
		return budgetService.list();
	}

	@GetMapping("/{id}")
	public BudgetResponse get(@PathVariable Long id) {
		return budgetService.get(id);
	}

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	public BudgetResponse create(@Valid @RequestBody BudgetRequest request) {
		return budgetService.create(request);
	}

	@PutMapping("/{id}")
	public BudgetResponse update(@PathVariable Long id, @Valid @RequestBody BudgetRequest request) {
		return budgetService.update(id, request);
	}

	@DeleteMapping("/{id}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void delete(@PathVariable Long id) {
		budgetService.delete(id);
	}
}
