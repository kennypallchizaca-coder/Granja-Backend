package com.example.sistema.reportes.services;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.sistema.common.exceptions.BadRequestException;
import com.example.sistema.movimientos.entities.Movement;
import com.example.sistema.movimientos.entities.MovementType;
import com.example.sistema.movimientos.repositories.MovementRepository;
import com.example.sistema.reportes.dtos.CategoryTotalResponse;
import com.example.sistema.reportes.dtos.MonthlyBalanceResponse;
import com.example.sistema.reportes.dtos.MonthlyTrendItem;
import com.example.sistema.reportes.dtos.MonthlyTrendResponse;
import com.example.sistema.reportes.dtos.ReportSummaryResponse;
import com.example.sistema.reportes.mappers.ReportsMapper;
import com.example.sistema.reportes.utils.ReportUtils;
import com.example.sistema.usuarios.entities.User;
import com.example.sistema.usuarios.services.UserService;

@Service
public class ReportsService {

	private final MovementRepository movementRepository;
	private final UserService userService;
	private final ReportsMapper mapper = new ReportsMapper();

	public ReportsService(MovementRepository movementRepository, UserService userService) {
		this.movementRepository = movementRepository;
		this.userService = userService;
	}

	@Transactional(readOnly = true)
	public ReportSummaryResponse getSummary(LocalDate from, LocalDate to, String groupBy) {
		User user = userService.getCurrentUserEntity();
		List<Movement> movements = movementRepository.findByUserIdAndDateBetween(user.getId(), from, to);
		BigDecimal totalIncome = movements.stream()
				.filter(m -> m.getType() == MovementType.INCOME)
				.map(Movement::getAmount)
				.reduce(BigDecimal.ZERO, BigDecimal::add);
		BigDecimal totalExpense = movements.stream()
				.filter(m -> m.getType() == MovementType.EXPENSE)
				.map(Movement::getAmount)
				.reduce(BigDecimal.ZERO, BigDecimal::add);
		BigDecimal balance = totalIncome.subtract(totalExpense);

		// Build grouped items
		Map<String, BigDecimal[]> grouped = new LinkedHashMap<>();
		for (Movement m : movements) {
			String key;
			if ("category".equals(groupBy)) {
				key = m.getCategory() != null ? m.getCategory().getName() : "Sin categoría";
			} else {
				key = m.getDate().getYear() + "-" + String.format("%02d", m.getDate().getMonthValue());
			}
			BigDecimal[] totals = grouped.computeIfAbsent(key,
					k -> new BigDecimal[] { BigDecimal.ZERO, BigDecimal.ZERO });
			if (m.getType() == MovementType.INCOME) {
				totals[0] = totals[0].add(m.getAmount());
			} else {
				totals[1] = totals[1].add(m.getAmount());
			}
		}
		var items = grouped.entrySet().stream()
				.map(e -> new ReportSummaryResponse.ReportItem(e.getKey(), e.getValue()[0], e.getValue()[1]))
				.collect(Collectors.toList());
		return new ReportSummaryResponse(totalIncome, totalExpense, balance, items);
	}

	@Transactional(readOnly = true)
	public MonthlyBalanceResponse getMonthlyBalance(String monthValue) {
		User user = userService.getCurrentUserEntity();
		YearMonth month = ReportUtils.parseMonth(monthValue);
		LocalDate start = month.atDay(1);
		LocalDate end = month.atEndOfMonth();
		BigDecimal income = movementRepository.sumByUserAndTypeBetween(user.getId(), MovementType.INCOME, start, end);
		BigDecimal expense = movementRepository.sumByUserAndTypeBetween(user.getId(), MovementType.EXPENSE, start, end);
		return mapper.toMonthlyBalance(month.toString(), income, expense);
	}

	@Transactional(readOnly = true)
	public List<CategoryTotalResponse> getCategoryTotals(String monthValue, MovementType type) {
		User user = userService.getCurrentUserEntity();
		YearMonth month = ReportUtils.parseMonth(monthValue);
		LocalDate start = month.atDay(1);
		LocalDate end = month.atEndOfMonth();
		List<Movement> movements = movementRepository.findByUserIdAndDateBetween(user.getId(), start, end);
		Map<Long, CategoryAggregate> aggregates = new HashMap<>();
		for (Movement movement : movements) {
			if (type != null && movement.getType() != type) {
				continue;
			}
			Long categoryId = movement.getCategory().getId();
			CategoryAggregate aggregate = aggregates.computeIfAbsent(categoryId,
					id -> new CategoryAggregate(id, movement.getCategory().getName()));
			aggregate.total = aggregate.total.add(movement.getAmount());
		}
		return aggregates.values().stream()
				.sorted(Comparator.comparing(CategoryAggregate::getCategoryName))
				.map(agg -> mapper.toCategoryTotal(agg.categoryId, agg.categoryName, agg.total))
				.collect(Collectors.toList());
	}

	@Transactional(readOnly = true)
	public MonthlyTrendResponse getMonthlyTrend(String fromValue, String toValue) {
		YearMonth from = ReportUtils.parseMonth(fromValue);
		YearMonth to = ReportUtils.parseMonth(toValue);
		if (from.isAfter(to)) {
			throw new BadRequestException("El rango de meses es invalido");
		}
		User user = userService.getCurrentUserEntity();
		LocalDate start = from.atDay(1);
		LocalDate end = to.atEndOfMonth();
		List<Movement> movements = movementRepository.findByUserIdAndDateBetween(user.getId(), start, end);
		Map<YearMonth, Totals> totalsByMonth = new HashMap<>();
		for (Movement movement : movements) {
			YearMonth month = YearMonth.from(movement.getDate());
			Totals totals = totalsByMonth.computeIfAbsent(month, key -> new Totals());
			if (movement.getType() == MovementType.INCOME) {
				totals.income = totals.income.add(movement.getAmount());
			} else {
				totals.expense = totals.expense.add(movement.getAmount());
			}
		}
		List<MonthlyTrendItem> items = new ArrayList<>();
		YearMonth cursor = from;
		while (!cursor.isAfter(to)) {
			Totals totals = totalsByMonth.getOrDefault(cursor, new Totals());
			items.add(mapper.toTrendItem(cursor.toString(), totals.income, totals.expense));
			cursor = cursor.plusMonths(1);
		}
		return new MonthlyTrendResponse(from.toString(), to.toString(), items);
	}

	private static class CategoryAggregate {
		private final Long categoryId;
		private final String categoryName;
		private BigDecimal total = BigDecimal.ZERO;

		private CategoryAggregate(Long categoryId, String categoryName) {
			this.categoryId = categoryId;
			this.categoryName = categoryName;
		}

		private String getCategoryName() {
			return categoryName;
		}
	}

	private static class Totals {
		private BigDecimal income = BigDecimal.ZERO;
		private BigDecimal expense = BigDecimal.ZERO;
	}
}
