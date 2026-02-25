package com.example.sistema.reportes.mappers;

import java.math.BigDecimal;

import com.example.sistema.reportes.dtos.CategoryTotalResponse;
import com.example.sistema.reportes.dtos.MonthlyBalanceResponse;
import com.example.sistema.reportes.dtos.MonthlyTrendItem;

public class ReportsMapper {

	public MonthlyBalanceResponse toMonthlyBalance(String month, BigDecimal income, BigDecimal expense) {
		return new MonthlyBalanceResponse(month, income, expense, income.subtract(expense));
	}

	public MonthlyTrendItem toTrendItem(String month, BigDecimal income, BigDecimal expense) {
		return new MonthlyTrendItem(month, income, expense, income.subtract(expense));
	}

	public CategoryTotalResponse toCategoryTotal(Long categoryId, String categoryName, BigDecimal total) {
		return new CategoryTotalResponse(categoryId, categoryName, total);
	}
}
