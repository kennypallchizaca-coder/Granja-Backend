package com.example.sistema.presupuestos.dtos;

import java.math.BigDecimal;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class BudgetRequest {

	@NotNull(message = "La categoria es obligatoria")
	private Long categoryId;

	@NotBlank(message = "El mes es obligatorio (YYYY-MM)")
	private String month;

	@NotNull(message = "El monto es obligatorio")
	@DecimalMin(value = "0.01", message = "El monto debe ser mayor a cero")
	private BigDecimal amount;

	public Long getCategoryId() {
		return categoryId;
	}

	public void setCategoryId(Long categoryId) {
		this.categoryId = categoryId;
	}

	public String getMonth() {
		return month;
	}

	public void setMonth(String month) {
		this.month = month;
	}

	public BigDecimal getAmount() {
		return amount;
	}

	public void setAmount(BigDecimal amount) {
		this.amount = amount;
	}
}
