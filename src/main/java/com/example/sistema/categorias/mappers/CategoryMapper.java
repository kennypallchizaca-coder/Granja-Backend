package com.example.sistema.categorias.mappers;

import com.example.sistema.categorias.dtos.CategoryResponse;
import com.example.sistema.categorias.entities.Category;

public class CategoryMapper {

	public CategoryResponse toResponse(Category category) {
		return new CategoryResponse(category.getId(), category.getName(), category.getDescription(),
				category.getType(), category.getCreatedAt(), category.getUpdatedAt());
	}
}
