package com.example.sistema.reportes.dtos;

import java.math.BigDecimal;
import java.util.List;

public class ReportSummaryResponse {

    private BigDecimal totalIncome;
    private BigDecimal totalExpense;
    private BigDecimal balance;
    private List<ReportItem> items;

    public ReportSummaryResponse(BigDecimal totalIncome, BigDecimal totalExpense, BigDecimal balance,
            List<ReportItem> items) {
        this.totalIncome = totalIncome;
        this.totalExpense = totalExpense;
        this.balance = balance;
        this.items = items;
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

    public List<ReportItem> getItems() {
        return items;
    }

    public static class ReportItem {
        private String label;
        private BigDecimal income;
        private BigDecimal expense;

        public ReportItem(String label, BigDecimal income, BigDecimal expense) {
            this.label = label;
            this.income = income;
            this.expense = expense;
        }

        public String getLabel() {
            return label;
        }

        public BigDecimal getIncome() {
            return income;
        }

        public BigDecimal getExpense() {
            return expense;
        }
    }
}
