package com.example.sistema.movimientos.services;

import java.time.LocalDate;
import java.util.HashSet;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.sistema.categorias.entities.Category;
import com.example.sistema.categorias.repositories.CategoryRepository;
import com.example.sistema.common.exceptions.NotFoundException;
import com.example.sistema.common.utils.PageResponse;
import com.example.sistema.datos.entities.ActionType;
import com.example.sistema.datos.services.ActionLogService;
import com.example.sistema.movimientos.dtos.MovementRequest;
import com.example.sistema.movimientos.dtos.MovementResponse;
import com.example.sistema.movimientos.entities.Movement;
import com.example.sistema.movimientos.entities.MovementStatus;
import com.example.sistema.movimientos.entities.MovementType;
import com.example.sistema.movimientos.mappers.MovementMapper;
import com.example.sistema.movimientos.repositories.MovementRepository;
import com.example.sistema.movimientos.utils.MovementSpecifications;
import com.example.sistema.usuarios.entities.User;
import com.example.sistema.usuarios.services.UserService;
import com.example.sistema.presupuestos.services.BudgetService;

@Service
@SuppressWarnings("null")
public class MovementService {

	private final MovementRepository movementRepository;
	private final CategoryRepository categoryRepository;
	private final UserService userService;
	private final BudgetService budgetService;
	private final ActionLogService actionLogService;
	private final MovementMapper mapper = new MovementMapper();

	public MovementService(MovementRepository movementRepository, CategoryRepository categoryRepository,
			UserService userService, BudgetService budgetService, ActionLogService actionLogService) {
		this.movementRepository = movementRepository;
		this.categoryRepository = categoryRepository;
		this.userService = userService;
		this.budgetService = budgetService;
		this.actionLogService = actionLogService;
	}

	@Transactional(readOnly = true)
	public PageResponse<MovementResponse> list(LocalDate from, LocalDate to, MovementType type, Long categoryId,
			String tag, Pageable pageable) {
		User user = userService.getCurrentUserEntity();
		Specification<Movement> spec = Specification.where(MovementSpecifications.belongsToUser(user.getId()))
				.and(MovementSpecifications.dateFrom(from))
				.and(MovementSpecifications.dateTo(to))
				.and(MovementSpecifications.hasType(type))
				.and(MovementSpecifications.hasCategory(categoryId))
				.and(MovementSpecifications.hasTag(tag));
		Page<MovementResponse> page = movementRepository.findAll(spec, pageable)
				.map(movement -> mapper.toResponse(movement, false));
		return PageResponse.from(page);
	}

	@Transactional(readOnly = true)
	public MovementResponse get(Long id) {
		User user = userService.getCurrentUserEntity();
		Movement movement = movementRepository.findByIdAndUserId(id, user.getId())
				.orElseThrow(() -> new NotFoundException("Movimiento no encontrado"));
		boolean exceeded = movement.getType() == MovementType.EXPENSE
				&& budgetService.isBudgetExceeded(user.getId(), movement.getCategory().getId(), movement.getDate());
		return mapper.toResponse(movement, exceeded);
	}

	@Transactional
	public MovementResponse create(MovementRequest request) {
		User user = userService.getCurrentUserEntity();
		Category category = categoryRepository.findByIdAndUserId(request.getCategoryId(), user.getId())
				.orElseThrow(() -> new NotFoundException("Categoria no encontrada"));
		Movement movement = new Movement();
		movement.setAmount(request.getAmount());
		movement.setDate(request.getDate());
		movement.setType(request.getType());
		movement.setCategory(category);
		movement.setDescription(request.getDescription());
		movement.setPaymentMethod(request.getPaymentMethod());
		movement.setStatus(request.getStatus() == null ? MovementStatus.PENDING : request.getStatus());
		movement.setTags(request.getTags() == null ? new HashSet<>() : new HashSet<>(request.getTags()));
		movement.setUser(user);
		Movement saved = movementRepository.save(movement);
		boolean exceeded = request.getType() == MovementType.EXPENSE
				&& budgetService.isBudgetExceeded(user.getId(), category.getId(), request.getDate());
		actionLogService.logAction(user, ActionType.CREATE, "MOVEMENT", saved.getId(),
				"Movimiento creado");
		return mapper.toResponse(saved, exceeded);
	}

	@Transactional
	public MovementResponse update(Long id, MovementRequest request) {
		User user = userService.getCurrentUserEntity();
		Movement movement = movementRepository.findByIdAndUserId(id, user.getId())
				.orElseThrow(() -> new NotFoundException("Movimiento no encontrado"));
		Category category = categoryRepository.findByIdAndUserId(request.getCategoryId(), user.getId())
				.orElseThrow(() -> new NotFoundException("Categoria no encontrada"));
		movement.setAmount(request.getAmount());
		movement.setDate(request.getDate());
		movement.setType(request.getType());
		movement.setCategory(category);
		movement.setDescription(request.getDescription());
		movement.setPaymentMethod(request.getPaymentMethod());
		if (request.getStatus() != null) {
			movement.setStatus(request.getStatus());
		}
		if (request.getTags() != null) {
			movement.setTags(new HashSet<>(request.getTags()));
		}
		Movement saved = movementRepository.save(movement);
		boolean exceeded = request.getType() == MovementType.EXPENSE
				&& budgetService.isBudgetExceeded(user.getId(), category.getId(), request.getDate());
		actionLogService.logAction(user, ActionType.UPDATE, "MOVEMENT", saved.getId(),
				"Movimiento actualizado");
		return mapper.toResponse(saved, exceeded);
	}

	@Transactional
	public void delete(Long id) {
		User user = userService.getCurrentUserEntity();
		Movement movement = movementRepository.findByIdAndUserId(id, user.getId())
				.orElseThrow(() -> new NotFoundException("Movimiento no encontrado"));
		movementRepository.delete(movement);
		actionLogService.logAction(user, ActionType.DELETE, "MOVEMENT", id, "Movimiento eliminado");
	}
}
