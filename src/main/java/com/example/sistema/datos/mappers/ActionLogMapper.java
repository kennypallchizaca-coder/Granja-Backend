package com.example.sistema.datos.mappers;

import com.example.sistema.datos.dtos.ActionLogResponse;
import com.example.sistema.datos.entities.ActionLog;

public class ActionLogMapper {

	public ActionLogResponse toResponse(ActionLog log) {
		Long userId = log.getUser() == null ? null : log.getUser().getId();
		return new ActionLogResponse(log.getId(), log.getAction(), log.getEntityType(), log.getEntityId(),
				log.getDetails(), userId, log.getCreatedAt(), log.getCreatedBy());
	}
}
