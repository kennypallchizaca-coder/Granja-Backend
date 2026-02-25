package com.example.sistema.categorias.dtos;

import com.example.sistema.categorias.entities.CategoryType;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class CategoryRequest {

	@NotBlank(message = "El nombre es obligatorio")
	@Size(max = 120, message = "El nombre supera el maximo permitido")
	private String name;

	@Size(max = 255, message = "La descripcion supera el maximo permitido")
	private String description;

	@NotNull(message = "El tipo es obligatorio")
	private CategoryType type;

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public String getDescription() {
		return description;
	}

	public void setDescription(String description) {
		this.description = description;
	}

	public CategoryType getType() {
		return type;
	}

	public void setType(CategoryType type) {
		this.type = type;
	}
}
