package com.example.sistema.datos.entities;

import com.example.sistema.common.entities.AuditableEntity;
import com.example.sistema.usuarios.entities.User;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "action_logs")
public class ActionLog extends AuditableEntity {

	@Enumerated(EnumType.STRING)
	@Column(nullable = false, length = 20)
	private ActionType action;

	@Column(name = "entity_type", nullable = false, length = 60)
	private String entityType;

	@Column(name = "entity_id")
	private Long entityId;

	@Column(length = 255)
	private String details;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "user_id")
	private User user;

	public ActionType getAction() {
		return action;
	}

	public void setAction(ActionType action) {
		this.action = action;
	}

	public String getEntityType() {
		return entityType;
	}

	public void setEntityType(String entityType) {
		this.entityType = entityType;
	}

	public Long getEntityId() {
		return entityId;
	}

	public void setEntityId(Long entityId) {
		this.entityId = entityId;
	}

	public String getDetails() {
		return details;
	}

	public void setDetails(String details) {
		this.details = details;
	}

	public User getUser() {
		return user;
	}

	public void setUser(User user) {
		this.user = user;
	}
}
