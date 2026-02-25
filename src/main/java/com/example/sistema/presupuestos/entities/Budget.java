package com.example.sistema.presupuestos.entities;

import java.math.BigDecimal;
import java.time.YearMonth;

import com.example.sistema.presupuestos.utils.YearMonthAttributeConverter;
import com.example.sistema.categorias.entities.Category;
import com.example.sistema.common.entities.AuditableEntity;
import com.example.sistema.usuarios.entities.User;

import jakarta.persistence.Column;
import jakarta.persistence.Convert;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

@Entity
@Table(name = "budgets", uniqueConstraints = {
		@UniqueConstraint(name = "uk_budget_user_category_month", columnNames = { "user_id", "category_id", "month" })
})
public class Budget extends AuditableEntity {

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "user_id", nullable = false)
	private User user;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "category_id", nullable = false)
	private Category category;

	@Convert(converter = YearMonthAttributeConverter.class)
	@Column(nullable = false, length = 7)
	private YearMonth month;

	@Column(nullable = false, precision = 19, scale = 2)
	private BigDecimal amount;

	public User getUser() {
		return user;
	}

	public void setUser(User user) {
		this.user = user;
	}

	public Category getCategory() {
		return category;
	}

	public void setCategory(Category category) {
		this.category = category;
	}

	public YearMonth getMonth() {
		return month;
	}

	public void setMonth(YearMonth month) {
		this.month = month;
	}

	public BigDecimal getAmount() {
		return amount;
	}

	public void setAmount(BigDecimal amount) {
		this.amount = amount;
	}
}
