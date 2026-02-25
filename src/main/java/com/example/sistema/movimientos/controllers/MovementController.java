package com.example.sistema.movimientos.controllers;

import java.time.LocalDate;

import org.springframework.data.domain.Pageable;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.example.sistema.common.utils.PageResponse;
import com.example.sistema.movimientos.dtos.MovementRequest;
import com.example.sistema.movimientos.dtos.MovementResponse;
import com.example.sistema.movimientos.entities.MovementType;
import com.example.sistema.movimientos.services.MovementService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/movements")
@Validated
public class MovementController {

	private final MovementService movementService;

	public MovementController(MovementService movementService) {
		this.movementService = movementService;
	}

	@GetMapping
	public PageResponse<MovementResponse> list(
			@RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
			@RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
			@RequestParam(required = false) MovementType type,
			@RequestParam(required = false) Long categoryId,
			@RequestParam(required = false) String tag,
			Pageable pageable) {
		return movementService.list(from, to, type, categoryId, tag, pageable);
	}

	@GetMapping("/{id}")
	public MovementResponse get(@PathVariable Long id) {
		return movementService.get(id);
	}

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	public MovementResponse create(@Valid @RequestBody MovementRequest request) {
		return movementService.create(request);
	}

	@PutMapping("/{id}")
	public MovementResponse update(@PathVariable Long id, @Valid @RequestBody MovementRequest request) {
		return movementService.update(id, request);
	}

	@DeleteMapping("/{id}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void delete(@PathVariable Long id) {
		movementService.delete(id);
	}
}
