package com.example.sistema.categorias.services;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.example.sistema.categorias.dtos.CategoryRequest;
import com.example.sistema.categorias.entities.Category;
import com.example.sistema.categorias.entities.CategoryType;
import com.example.sistema.categorias.repositories.CategoryRepository;
import com.example.sistema.datos.entities.ActionType;
import com.example.sistema.datos.services.ActionLogService;
import com.example.sistema.movimientos.repositories.MovementRepository;
import com.example.sistema.usuarios.entities.User;
import com.example.sistema.usuarios.services.UserService;

@ExtendWith(MockitoExtension.class)
@SuppressWarnings("null")
class CategoryServiceTest {

	@Mock
	private CategoryRepository categoryRepository;

	@Mock
	private UserService userService;

	@Mock
	private MovementRepository movementRepository;

	@Mock
	private ActionLogService actionLogService;

	@InjectMocks
	private CategoryService categoryService;

	@Test
	void createCategoryStoresEntity() {
		User user = new User();
		user.setId(1L);
		CategoryRequest request = new CategoryRequest();
		request.setName("Servicios");
		request.setDescription("Pagos");
		request.setType(CategoryType.EXPENSE);

		when(userService.getCurrentUserEntity()).thenReturn(user);
		when(categoryRepository.existsByUserIdAndNameIgnoreCase(1L, "Servicios")).thenReturn(false);
		when(categoryRepository.save(any(Category.class))).thenAnswer(invocation -> {
			Category category = invocation.getArgument(0);
			category.setId(10L);
			return category;
		});

		var response = categoryService.create(request);

		assertThat(response.getId()).isEqualTo(10L);
		assertThat(response.getName()).isEqualTo("Servicios");
		verify(actionLogService).logAction(eq(user), eq(ActionType.CREATE), eq("CATEGORY"), eq(10L), any());
	}
}
