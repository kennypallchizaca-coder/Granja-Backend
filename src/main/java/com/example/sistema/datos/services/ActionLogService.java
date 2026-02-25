package com.example.sistema.datos.services;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.sistema.common.utils.PageResponse;
import com.example.sistema.datos.dtos.ActionLogResponse;
import com.example.sistema.datos.entities.ActionLog;
import com.example.sistema.datos.entities.ActionType;
import com.example.sistema.datos.mappers.ActionLogMapper;
import com.example.sistema.datos.repositories.ActionLogRepository;
import com.example.sistema.usuarios.entities.User;

@Service
@SuppressWarnings("null")
public class ActionLogService {

	private final ActionLogRepository actionLogRepository;
	private final ActionLogMapper mapper = new ActionLogMapper();

	public ActionLogService(ActionLogRepository actionLogRepository) {
		this.actionLogRepository = actionLogRepository;
	}

	@Transactional
	public void logAction(User user, ActionType action, String entityType, Long entityId, String details) {
		ActionLog log = new ActionLog();
		log.setAction(action);
		log.setEntityType(entityType);
		log.setEntityId(entityId);
		log.setDetails(details);
		log.setUser(user);
		actionLogRepository.save(log);
	}

	@Transactional(readOnly = true)
	public PageResponse<ActionLogResponse> list(Pageable pageable) {
		Page<ActionLogResponse> page = actionLogRepository.findAll(pageable).map(mapper::toResponse);
		return PageResponse.from(page);
	}
}
