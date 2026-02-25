package com.example.sistema.datos.controllers;

import java.time.LocalDate;

import org.springframework.data.domain.Pageable;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.example.sistema.common.utils.PageResponse;
import com.example.sistema.datos.dtos.ActionLogResponse;
import com.example.sistema.datos.dtos.ImportResult;
import com.example.sistema.datos.services.ActionLogService;
import com.example.sistema.datos.services.DataImportExportService;
import com.example.sistema.movimientos.entities.MovementType;

@RestController
@RequestMapping("/api/data")
@Validated
public class DataController {

	private final DataImportExportService dataService;
	private final ActionLogService actionLogService;

	public DataController(DataImportExportService dataService, ActionLogService actionLogService) {
		this.dataService = dataService;
		this.actionLogService = actionLogService;
	}

	@PostMapping("/import/categories")
	public ImportResult importCategories(@RequestParam("file") MultipartFile file) {
		return dataService.importCategories(file);
	}

	@PostMapping("/import/movements")
	public ImportResult importMovements(@RequestParam("file") MultipartFile file) {
		return dataService.importMovements(file);
	}

	@GetMapping(value = "/export/categories", produces = "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet")
	public ResponseEntity<byte[]> exportCategories() {
		byte[] excel = dataService.exportCategories();
		return ResponseEntity.ok()
				.header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=categories.xlsx")
				.contentType(
						MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
				.body(excel);
	}

	@GetMapping(value = "/export/movements", produces = "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet")
	public ResponseEntity<byte[]> exportMovements(
			@RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
			@RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
			@RequestParam(required = false) MovementType type,
			@RequestParam(required = false) Long categoryId,
			@RequestParam(required = false) String tag) {
		byte[] excel = dataService.exportMovements(from, to, type, categoryId, tag);
		return ResponseEntity.ok()
				.header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=movements.xlsx")
				.contentType(
						MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
				.body(excel);
	}

	@GetMapping("/logs")
	@PreAuthorize("hasRole('ADMIN')")
	public PageResponse<ActionLogResponse> logs(Pageable pageable) {
		return actionLogService.list(pageable);
	}
}
