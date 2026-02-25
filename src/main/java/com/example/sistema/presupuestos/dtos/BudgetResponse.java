package com.example.sistema.presupuestos.dtos;

import java.math.BigDecimal;
import java.time.Instant;

public class BudgetResponse {

	private Long id;
	private Long categoryId;
	private String categoryName;
	private String month;
	private BigDecimal amount;
	private Instant createdAt;
	private Instant updatedAt;

	public BudgetResponse(Long id, Long categoryId, String categoryName, String month, BigDecimal amount,
			Instant createdAt, Instant updatedAt) {
		this.id = id;
		this.categoryId = categoryId;
		this.categoryName = categoryName;
		this.month = month;
		this.amount = amount;
		this.createdAt = createdAt;
		this.updatedAt = updatedAt;
	}

	public Long getId() {
		return id;
	}

	public Long getCategoryId() {
		return categoryId;
	}

	public String getCategoryName() {
		return categoryName;
	}

	public String getMonth() {
		return month;
	}

	public BigDecimal getAmount() {
		return amount;
	}

	public Instant getCreatedAt() {
		return createdAt;
	}

	public Instant getUpdatedAt() {
		return updatedAt;
	}
}
