package com.example.sistema.movimientos.dtos;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.Set;

import com.example.sistema.movimientos.entities.MovementStatus;
import com.example.sistema.movimientos.entities.MovementType;
import com.example.sistema.movimientos.entities.PaymentMethod;

public class MovementResponse {

	private Long id;
	private BigDecimal amount;
	private LocalDate date;
	private MovementType type;
	private Long categoryId;
	private String categoryName;
	private String description;
	private PaymentMethod paymentMethod;
	private Set<String> tags;
	private MovementStatus status;
	private Instant createdAt;
	private Instant updatedAt;
	private boolean budgetExceeded;

	public MovementResponse(Long id, BigDecimal amount, LocalDate date, MovementType type, Long categoryId,
			String categoryName, String description, PaymentMethod paymentMethod, Set<String> tags,
			MovementStatus status, Instant createdAt, Instant updatedAt, boolean budgetExceeded) {
		this.id = id;
		this.amount = amount;
		this.date = date;
		this.type = type;
		this.categoryId = categoryId;
		this.categoryName = categoryName;
		this.description = description;
		this.paymentMethod = paymentMethod;
		this.tags = tags;
		this.status = status;
		this.createdAt = createdAt;
		this.updatedAt = updatedAt;
		this.budgetExceeded = budgetExceeded;
	}

	public Long getId() {
		return id;
	}

	public BigDecimal getAmount() {
		return amount;
	}

	public LocalDate getDate() {
		return date;
	}

	public MovementType getType() {
		return type;
	}

	public Long getCategoryId() {
		return categoryId;
	}

	public String getCategoryName() {
		return categoryName;
	}

	public String getDescription() {
		return description;
	}

	public PaymentMethod getPaymentMethod() {
		return paymentMethod;
	}

	public Set<String> getTags() {
		return tags;
	}

	public MovementStatus getStatus() {
		return status;
	}

	public Instant getCreatedAt() {
		return createdAt;
	}

	public Instant getUpdatedAt() {
		return updatedAt;
	}

	public boolean isBudgetExceeded() {
		return budgetExceeded;
	}
}
