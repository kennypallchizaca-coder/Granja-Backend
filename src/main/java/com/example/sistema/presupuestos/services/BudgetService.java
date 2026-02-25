package com.example.sistema.presupuestos.services;

import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.sistema.presupuestos.dtos.BudgetRequest;
import com.example.sistema.presupuestos.dtos.BudgetResponse;
import com.example.sistema.presupuestos.entities.Budget;
import com.example.sistema.presupuestos.mappers.BudgetMapper;
import com.example.sistema.presupuestos.repositories.BudgetRepository;
import com.example.sistema.categorias.entities.Category;
import com.example.sistema.categorias.repositories.CategoryRepository;
import com.example.sistema.common.exceptions.BadRequestException;
import com.example.sistema.common.exceptions.NotFoundException;
import com.example.sistema.datos.entities.ActionType;
import com.example.sistema.datos.services.ActionLogService;
import com.example.sistema.movimientos.repositories.MovementRepository;
import com.example.sistema.usuarios.entities.User;
import com.example.sistema.usuarios.services.UserService;

@Service
public class BudgetService {

	private final BudgetRepository budgetRepository;
	private final CategoryRepository categoryRepository;
	private final MovementRepository movementRepository;
	private final UserService userService;
	private final ActionLogService actionLogService;
	private final BudgetMapper mapper = new BudgetMapper();

	public BudgetService(BudgetRepository budgetRepository, CategoryRepository categoryRepository,
			MovementRepository movementRepository, UserService userService, ActionLogService actionLogService) {
		this.budgetRepository = budgetRepository;
		this.categoryRepository = categoryRepository;
		this.movementRepository = movementRepository;
		this.userService = userService;
		this.actionLogService = actionLogService;
	}

	@Transactional(readOnly = true)
	public List<BudgetResponse> list() {
		User user = userService.getCurrentUserEntity();
		return budgetRepository.findByUserId(user.getId()).stream()
				.map(mapper::toResponse)
				.collect(Collectors.toList());
	}

	@Transactional(readOnly = true)
	public BudgetResponse get(Long id) {
		User user = userService.getCurrentUserEntity();
		Budget budget = budgetRepository.findByIdAndUserId(id, user.getId())
				.orElseThrow(() -> new NotFoundException("Presupuesto no encontrado"));
		return mapper.toResponse(budget);
	}

	@Transactional
	public BudgetResponse create(BudgetRequest request) {
		User user = userService.getCurrentUserEntity();
		YearMonth month = parseMonth(request.getMonth());
		if (budgetRepository.existsByUserIdAndCategoryIdAndMonth(user.getId(), request.getCategoryId(), month)) {
			throw new BadRequestException("Ya existe un presupuesto para esta categoria y mes");
		}
		Category category = categoryRepository.findByIdAndUserId(request.getCategoryId(), user.getId())
				.orElseThrow(() -> new NotFoundException("Categoria no encontrada"));
		Budget budget = new Budget();
		budget.setUser(user);
		budget.setCategory(category);
		budget.setMonth(month);
		budget.setAmount(request.getAmount());
		Budget saved = budgetRepository.save(budget);
		actionLogService.logAction(user, ActionType.CREATE, "BUDGET", saved.getId(), "Presupuesto creado");
		return mapper.toResponse(saved);
	}

	@Transactional
	public BudgetResponse update(Long id, BudgetRequest request) {
		User user = userService.getCurrentUserEntity();
		Budget budget = budgetRepository.findByIdAndUserId(id, user.getId())
				.orElseThrow(() -> new NotFoundException("Presupuesto no encontrado"));
		YearMonth month = parseMonth(request.getMonth());
		if (!budget.getCategory().getId().equals(request.getCategoryId()) || !budget.getMonth().equals(month)) {
			if (budgetRepository.existsByUserIdAndCategoryIdAndMonth(user.getId(), request.getCategoryId(), month)) {
				throw new BadRequestException("Ya existe un presupuesto para esta categoria y mes");
			}
		}
		Category category = categoryRepository.findByIdAndUserId(request.getCategoryId(), user.getId())
				.orElseThrow(() -> new NotFoundException("Categoria no encontrada"));
		budget.setCategory(category);
		budget.setMonth(month);
		budget.setAmount(request.getAmount());
		Budget saved = budgetRepository.save(budget);
		actionLogService.logAction(user, ActionType.UPDATE, "BUDGET", saved.getId(), "Presupuesto actualizado");
		return mapper.toResponse(saved);
	}

	@Transactional
	public void delete(Long id) {
		User user = userService.getCurrentUserEntity();
		Budget budget = budgetRepository.findByIdAndUserId(id, user.getId())
				.orElseThrow(() -> new NotFoundException("Presupuesto no encontrado"));
		budgetRepository.delete(budget);
		actionLogService.logAction(user, ActionType.DELETE, "BUDGET", id, "Presupuesto eliminado");
	}

	@Transactional(readOnly = true)
	public boolean isBudgetExceeded(Long userId, Long categoryId, LocalDate date) {
		YearMonth month = YearMonth.from(date);
		Budget budget = budgetRepository.findByUserIdAndCategoryIdAndMonth(userId, categoryId, month).orElse(null);
		if (budget == null) {
			return false;
		}
		LocalDate start = month.atDay(1);
		LocalDate end = month.atEndOfMonth();
		return movementRepository.sumExpensesByCategoryAndMonth(userId, categoryId, start, end)
				.compareTo(budget.getAmount()) > 0;
	}

	private YearMonth parseMonth(String value) {
		try {
			return YearMonth.parse(value);
		} catch (DateTimeParseException ex) {
			throw new BadRequestException("Formato de mes invalido. Use YYYY-MM");
		}
	}
}
