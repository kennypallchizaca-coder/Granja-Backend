package com.example.sistema.datos.dtos;

import java.time.Instant;

import com.example.sistema.datos.entities.ActionType;

public class ActionLogResponse {

	private Long id;
	private ActionType action;
	private String entityType;
	private Long entityId;
	private String details;
	private Long userId;
	private Instant createdAt;
	private String createdBy;

	public ActionLogResponse(Long id, ActionType action, String entityType, Long entityId, String details,
			Long userId, Instant createdAt, String createdBy) {
		this.id = id;
		this.action = action;
		this.entityType = entityType;
		this.entityId = entityId;
		this.details = details;
		this.userId = userId;
		this.createdAt = createdAt;
		this.createdBy = createdBy;
	}

	public Long getId() {
		return id;
	}

	public ActionType getAction() {
		return action;
	}

	public String getEntityType() {
		return entityType;
	}

	public Long getEntityId() {
		return entityId;
	}

	public String getDetails() {
		return details;
	}

	public Long getUserId() {
		return userId;
	}

	public Instant getCreatedAt() {
		return createdAt;
	}

	public String getCreatedBy() {
		return createdBy;
	}
}
