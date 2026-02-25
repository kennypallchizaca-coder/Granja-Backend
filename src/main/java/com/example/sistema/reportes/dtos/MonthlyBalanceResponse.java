package com.example.sistema.reportes.dtos;

import java.math.BigDecimal;

public class MonthlyBalanceResponse {

	private String month;
	private BigDecimal totalIncome;
	private BigDecimal totalExpense;
	private BigDecimal balance;

	public MonthlyBalanceResponse(String month, BigDecimal totalIncome, BigDecimal totalExpense, BigDecimal balance) {
		this.month = month;
		this.totalIncome = totalIncome;
		this.totalExpense = totalExpense;
		this.balance = balance;
	}

	public String getMonth() {
		return month;
	}

	public BigDecimal getTotalIncome() {
		return totalIncome;
	}

	public BigDecimal getTotalExpense() {
		return totalExpense;
	}

	public BigDecimal getBalance() {
		return balance;
	}
}
