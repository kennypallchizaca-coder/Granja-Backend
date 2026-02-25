package com.example.sistema.movimientos.dtos;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Set;

import com.example.sistema.movimientos.entities.MovementStatus;
import com.example.sistema.movimientos.entities.MovementType;
import com.example.sistema.movimientos.entities.PaymentMethod;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

public class MovementRequest {

	@NotNull(message = "El monto es obligatorio")
	@DecimalMin(value = "0.01", message = "El monto debe ser mayor a cero")
	private BigDecimal amount;

	@NotNull(message = "La fecha es obligatoria")
	private LocalDate date;

	@NotNull(message = "El tipo es obligatorio")
	private MovementType type;

	@NotNull(message = "La categoria es obligatoria")
	private Long categoryId;

	private String description;

	private PaymentMethod paymentMethod;

	private Set<String> tags;

	private MovementStatus status;

	public BigDecimal getAmount() {
		return amount;
	}

	public void setAmount(BigDecimal amount) {
		this.amount = amount;
	}

	public LocalDate getDate() {
		return date;
	}

	public void setDate(LocalDate date) {
		this.date = date;
	}

	public MovementType getType() {
		return type;
	}

	public void setType(MovementType type) {
		this.type = type;
	}

	public Long getCategoryId() {
		return categoryId;
	}

	public void setCategoryId(Long categoryId) {
		this.categoryId = categoryId;
	}

	public String getDescription() {
		return description;
	}

	public void setDescription(String description) {
		this.description = description;
	}

	public PaymentMethod getPaymentMethod() {
		return paymentMethod;
	}

	public void setPaymentMethod(PaymentMethod paymentMethod) {
		this.paymentMethod = paymentMethod;
	}

	public Set<String> getTags() {
		return tags;
	}

	public void setTags(Set<String> tags) {
		this.tags = tags;
	}

	public MovementStatus getStatus() {
		return status;
	}

	public void setStatus(MovementStatus status) {
		this.status = status;
	}
}
