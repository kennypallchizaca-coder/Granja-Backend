package com.example.sistema.categorias.services;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.sistema.categorias.dtos.CategoryRequest;
import com.example.sistema.categorias.dtos.CategoryResponse;
import com.example.sistema.categorias.entities.Category;
import com.example.sistema.categorias.mappers.CategoryMapper;
import com.example.sistema.categorias.repositories.CategoryRepository;
import com.example.sistema.categorias.utils.CategoryUtils;
import com.example.sistema.common.exceptions.BadRequestException;
import com.example.sistema.common.exceptions.NotFoundException;
import com.example.sistema.datos.entities.ActionType;
import com.example.sistema.datos.services.ActionLogService;
import com.example.sistema.movimientos.repositories.MovementRepository;
import com.example.sistema.usuarios.entities.User;
import com.example.sistema.usuarios.services.UserService;

@Service
@SuppressWarnings("null")
public class CategoryService {

	private final CategoryRepository categoryRepository;
	private final UserService userService;
	private final MovementRepository movementRepository;
	private final ActionLogService actionLogService;
	private final CategoryMapper mapper = new CategoryMapper();

	public CategoryService(CategoryRepository categoryRepository, UserService userService,
			MovementRepository movementRepository, ActionLogService actionLogService) {
		this.categoryRepository = categoryRepository;
		this.userService = userService;
		this.movementRepository = movementRepository;
		this.actionLogService = actionLogService;
	}

	@Transactional(readOnly = true)
	public List<CategoryResponse> list() {
		User user = userService.getCurrentUserEntity();
		return categoryRepository.findByUserId(user.getId()).stream()
				.map(mapper::toResponse)
				.collect(Collectors.toList());
	}

	@Transactional(readOnly = true)
	public CategoryResponse get(Long id) {
		User user = userService.getCurrentUserEntity();
		Category category = categoryRepository.findByIdAndUserId(id, user.getId())
				.orElseThrow(() -> new NotFoundException("Categoria no encontrada"));
		return mapper.toResponse(category);
	}

	@Transactional
	public CategoryResponse create(CategoryRequest request) {
		User user = userService.getCurrentUserEntity();
		String normalizedName = CategoryUtils.normalizeName(request.getName());
		if (categoryRepository.existsByUserIdAndNameIgnoreCase(user.getId(), normalizedName)) {
			throw new BadRequestException("La categoria ya existe");
		}
		Category category = new Category();
		category.setName(normalizedName);
		category.setDescription(request.getDescription());
		category.setType(request.getType());
		category.setUser(user);
		Category saved = categoryRepository.save(category);
		actionLogService.logAction(user, ActionType.CREATE, "CATEGORY", saved.getId(),
				"Categoria creada: " + saved.getName());
		return mapper.toResponse(saved);
	}

	@Transactional
	public CategoryResponse update(Long id, CategoryRequest request) {
		User user = userService.getCurrentUserEntity();
		Category category = categoryRepository.findByIdAndUserId(id, user.getId())
				.orElseThrow(() -> new NotFoundException("Categoria no encontrada"));
		String normalizedName = CategoryUtils.normalizeName(request.getName());
		if (!category.getName().equalsIgnoreCase(normalizedName)
				&& categoryRepository.existsByUserIdAndNameIgnoreCase(user.getId(), normalizedName)) {
			throw new BadRequestException("La categoria ya existe");
		}
		category.setName(normalizedName);
		category.setDescription(request.getDescription());
		category.setType(request.getType());
		Category saved = categoryRepository.save(category);
		actionLogService.logAction(user, ActionType.UPDATE, "CATEGORY", saved.getId(),
				"Categoria actualizada: " + saved.getName());
		return mapper.toResponse(saved);
	}

	@Transactional
	public void delete(Long id) {
		User user = userService.getCurrentUserEntity();
		Category category = categoryRepository.findByIdAndUserId(id, user.getId())
				.orElseThrow(() -> new NotFoundException("Categoria no encontrada"));
		if (movementRepository.existsByCategoryIdAndUserId(id, user.getId())) {
			throw new BadRequestException("No se puede eliminar la categoria con movimientos asociados");
		}
		categoryRepository.delete(category);
		actionLogService.logAction(user, ActionType.DELETE, "CATEGORY", id,
				"Categoria eliminada: " + category.getName());
	}
}
