package com.example.sistema.movimientos.utils;

import java.time.LocalDate;

import org.springframework.data.jpa.domain.Specification;

import com.example.sistema.movimientos.entities.Movement;
import com.example.sistema.movimientos.entities.MovementType;

import jakarta.persistence.criteria.Join;

public final class MovementSpecifications {

	private MovementSpecifications() {
	}

	public static Specification<Movement> belongsToUser(Long userId) {
		return (root, query, cb) -> cb.equal(root.get("user").get("id"), userId);
	}

	public static Specification<Movement> dateFrom(LocalDate from) {
		return (root, query, cb) -> from == null ? null : cb.greaterThanOrEqualTo(root.get("date"), from);
	}

	public static Specification<Movement> dateTo(LocalDate to) {
		return (root, query, cb) -> to == null ? null : cb.lessThanOrEqualTo(root.get("date"), to);
	}

	public static Specification<Movement> hasType(MovementType type) {
		return (root, query, cb) -> type == null ? null : cb.equal(root.get("type"), type);
	}

	public static Specification<Movement> hasCategory(Long categoryId) {
		return (root, query, cb) -> categoryId == null ? null : cb.equal(root.get("category").get("id"), categoryId);
	}

	public static Specification<Movement> hasTag(String tag) {
		return (root, query, cb) -> {
			if (tag == null || tag.isBlank()) {
				return null;
			}
			if (query != null) {
				query.distinct(true);
			}
			Join<Movement, String> tags = root.join("tags");
			return cb.equal(tags, tag);
		};
	}
}
