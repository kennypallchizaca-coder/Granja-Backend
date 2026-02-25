package com.example.sistema.categorias.dtos;

import java.time.Instant;

import com.example.sistema.categorias.entities.CategoryType;

public class CategoryResponse {

	private Long id;
	private String name;
	private String description;
	private CategoryType type;
	private Instant createdAt;
	private Instant updatedAt;

	public CategoryResponse(Long id, String name, String description, CategoryType type, Instant createdAt,
			Instant updatedAt) {
		this.id = id;
		this.name = name;
		this.description = description;
		this.type = type;
		this.createdAt = createdAt;
		this.updatedAt = updatedAt;
	}

	public Long getId() {
		return id;
	}

	public String getName() {
		return name;
	}

	public String getDescription() {
		return description;
	}

	public CategoryType getType() {
		return type;
	}

	public Instant getCreatedAt() {
		return createdAt;
	}

	public Instant getUpdatedAt() {
		return updatedAt;
	}
}
