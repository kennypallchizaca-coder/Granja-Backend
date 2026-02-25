package com.example.sistema.reportes.dtos;

import java.math.BigDecimal;

public class MonthlyTrendItem {

	private String month;
	private BigDecimal totalIncome;
	private BigDecimal totalExpense;
	private BigDecimal balance;

	public MonthlyTrendItem(String month, BigDecimal totalIncome, BigDecimal totalExpense, BigDecimal balance) {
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
