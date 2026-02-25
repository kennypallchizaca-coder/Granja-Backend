package com.example.sistema.datos.repositories;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import com.example.sistema.datos.entities.ActionLog;

public interface ActionLogRepository extends JpaRepository<ActionLog, Long> {

	Page<ActionLog> findByUserId(Long userId, Pageable pageable);
}
