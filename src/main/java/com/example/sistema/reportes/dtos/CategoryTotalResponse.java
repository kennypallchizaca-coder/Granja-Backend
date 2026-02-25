package com.example.sistema.reportes.dtos;

import java.math.BigDecimal;

public class CategoryTotalResponse {

	private Long categoryId;
	private String categoryName;
	private BigDecimal total;

	public CategoryTotalResponse(Long categoryId, String categoryName, BigDecimal total) {
		this.categoryId = categoryId;
		this.categoryName = categoryName;
		this.total = total;
	}

	public Long getCategoryId() {
		return categoryId;
	}

	public String getCategoryName() {
		return categoryName;
	}

	public BigDecimal getTotal() {
		return total;
	}
}
