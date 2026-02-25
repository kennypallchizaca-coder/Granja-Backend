package com.example.sistema.dashboard.services;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.sistema.dashboard.dtos.DashboardMetrics;
import com.example.sistema.movimientos.dtos.MovementResponse;
import com.example.sistema.movimientos.entities.Movement;
import com.example.sistema.movimientos.entities.MovementType;
import com.example.sistema.movimientos.mappers.MovementMapper;
import com.example.sistema.movimientos.repositories.MovementRepository;
import com.example.sistema.movimientos.utils.MovementSpecifications;
import com.example.sistema.presupuestos.dtos.BudgetResponse;
import com.example.sistema.presupuestos.services.BudgetService;
import com.example.sistema.usuarios.entities.User;
import com.example.sistema.usuarios.services.UserService;

@Service
public class DashboardService {

	private final MovementRepository movementRepository;
	private final BudgetService budgetService;
	private final UserService userService;
	private final MovementMapper movementMapper = new MovementMapper();

	public DashboardService(MovementRepository movementRepository, BudgetService budgetService, UserService userService) {
		this.movementRepository = movementRepository;
		this.budgetService = budgetService;
		this.userService = userService;
	}

	@Transactional(readOnly = true)
	public DashboardMetrics getMetrics() {
		User user = userService.getCurrentUserEntity();
		Long userId = user.getId();

		YearMonth currentMonth = YearMonth.now();
		LocalDate start = currentMonth.atDay(1);
		LocalDate end = currentMonth.atEndOfMonth();

		BigDecimal totalIncome = movementRepository.sumByUserAndTypeBetween(userId, MovementType.INCOME, start, end);
		BigDecimal totalExpense = movementRepository.sumByUserAndTypeBetween(userId, MovementType.EXPENSE, start, end);
		BigDecimal balance = totalIncome.subtract(totalExpense);

		List<DashboardMetrics.MonthlyDataPoint> monthlyData = new ArrayList<>();
		for (int i = 5; i >= 0; i--) {
			YearMonth ym = currentMonth.minusMonths(i);
			LocalDate mStart = ym.atDay(1);
			LocalDate mEnd = ym.atEndOfMonth();
			BigDecimal inc = movementRepository.sumByUserAndTypeBetween(userId, MovementType.INCOME, mStart, mEnd);
			BigDecimal exp = movementRepository.sumByUserAndTypeBetween(userId, MovementType.EXPENSE, mStart, mEnd);
			String label = ym.format(DateTimeFormatter.ofPattern("MMM yy"));
			monthlyData.add(new DashboardMetrics.MonthlyDataPoint(label, inc, exp));
		}

		Specification<Movement> spec = MovementSpecifications.belongsToUser(userId);
		List<MovementResponse> recentMovements = movementRepository
				.findAll(spec, PageRequest.of(0, 6, Sort.by(Sort.Direction.DESC, "date")))
				.map(movement -> {
					boolean exceeded = movement.getType() == MovementType.EXPENSE
							&& budgetService.isBudgetExceeded(userId, movement.getCategory().getId(), movement.getDate());
					return movementMapper.toResponse(movement, exceeded);
				})
				.getContent();

		List<DashboardMetrics.CategoryBreakdown> categoryBreakdown = List.of();
		List<BudgetResponse> budgetAlerts = List.of();

		return new DashboardMetrics(totalIncome, totalExpense, balance, monthlyData, categoryBreakdown,
				recentMovements, budgetAlerts);
	}
}
