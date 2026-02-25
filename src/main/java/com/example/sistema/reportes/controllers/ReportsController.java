package com.example.sistema.reportes.controllers;

import java.time.LocalDate;
import java.util.List;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.sistema.movimientos.entities.MovementType;
import com.example.sistema.reportes.dtos.CategoryTotalResponse;
import com.example.sistema.reportes.dtos.MonthlyBalanceResponse;
import com.example.sistema.reportes.dtos.MonthlyTrendResponse;
import com.example.sistema.reportes.dtos.ReportSummaryResponse;
import com.example.sistema.reportes.services.ReportsService;

@RestController
@RequestMapping("/api/reports")
@Validated
public class ReportsController {

	private final ReportsService reportsService;

	public ReportsController(ReportsService reportsService) {
		this.reportsService = reportsService;
	}

	@GetMapping("/summary")
	public ReportSummaryResponse summary(
			@RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateFrom,
			@RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateTo,
			@RequestParam(required = false, defaultValue = "month") String groupBy) {
		return reportsService.getSummary(dateFrom, dateTo, groupBy);
	}

	@GetMapping("/monthly-balance")
	public MonthlyBalanceResponse monthlyBalance(@RequestParam String month) {
		return reportsService.getMonthlyBalance(month);
	}

	@GetMapping("/category-totals")
	public List<CategoryTotalResponse> categoryTotals(@RequestParam String month,
			@RequestParam(required = false) MovementType type) {
		return reportsService.getCategoryTotals(month, type);
	}

	@GetMapping("/monthly-trend")
	public MonthlyTrendResponse monthlyTrend(@RequestParam String from, @RequestParam String to) {
		return reportsService.getMonthlyTrend(from, to);
	}
}
