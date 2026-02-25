package com.example.sistema.dashboard.dtos;

import java.math.BigDecimal;
import java.util.List;

import com.example.sistema.movimientos.dtos.MovementResponse;
import com.example.sistema.presupuestos.dtos.BudgetResponse;

public class DashboardMetrics {

    private BigDecimal totalIncome;
    private BigDecimal totalExpense;
    private BigDecimal balance;
    private List<MonthlyDataPoint> monthlyData;
    private List<CategoryBreakdown> categoryBreakdown;
    private List<MovementResponse> recentMovements;
    private List<BudgetResponse> budgetAlerts;

    public DashboardMetrics(BigDecimal totalIncome, BigDecimal totalExpense, BigDecimal balance,
            List<MonthlyDataPoint> monthlyData, List<CategoryBreakdown> categoryBreakdown,
            List<MovementResponse> recentMovements, List<BudgetResponse> budgetAlerts) {
        this.totalIncome = totalIncome;
        this.totalExpense = totalExpense;
        this.balance = balance;
        this.monthlyData = monthlyData;
        this.categoryBreakdown = categoryBreakdown;
        this.recentMovements = recentMovements;
        this.budgetAlerts = budgetAlerts;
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

    public List<MonthlyDataPoint> getMonthlyData() {
        return monthlyData;
    }

    public List<CategoryBreakdown> getCategoryBreakdown() {
        return categoryBreakdown;
    }

    public List<MovementResponse> getRecentMovements() {
        return recentMovements;
    }

    public List<BudgetResponse> getBudgetAlerts() {
        return budgetAlerts;
    }

    // Inner types
    public static class MonthlyDataPoint {
        private String month;
        private BigDecimal income;
        private BigDecimal expense;

        public MonthlyDataPoint(String month, BigDecimal income, BigDecimal expense) {
            this.month = month;
            this.income = income;
            this.expense = expense;
        }

        public String getMonth() {
            return month;
        }

        public BigDecimal getIncome() {
            return income;
        }

        public BigDecimal getExpense() {
            return expense;
        }
    }

    public static class CategoryBreakdown {
        private String name;
        private BigDecimal value;
        private String color;

        public CategoryBreakdown(String name, BigDecimal value, String color) {
            this.name = name;
            this.value = value;
            this.color = color;
        }

        public String getName() {
            return name;
        }

        public BigDecimal getValue() {
            return value;
        }

        public String getColor() {
            return color;
        }
    }
}
