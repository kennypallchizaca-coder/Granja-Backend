package com.example.sistema.presupuestos.mappers;

import com.example.sistema.presupuestos.dtos.BudgetResponse;
import com.example.sistema.presupuestos.entities.Budget;

public class BudgetMapper {

	public BudgetResponse toResponse(Budget budget) {
		return new BudgetResponse(budget.getId(), budget.getCategory().getId(), budget.getCategory().getName(),
				budget.getMonth().toString(), budget.getAmount(), budget.getCreatedAt(), budget.getUpdatedAt());
	}
}
