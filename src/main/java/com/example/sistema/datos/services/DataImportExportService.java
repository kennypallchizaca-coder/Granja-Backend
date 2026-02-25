package com.example.sistema.datos.services;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVPrinter;
import org.apache.commons.csv.CSVRecord;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.example.sistema.categorias.entities.Category;
import com.example.sistema.categorias.entities.CategoryType;
import com.example.sistema.categorias.repositories.CategoryRepository;
import com.example.sistema.common.exceptions.BadRequestException;
import com.example.sistema.datos.dtos.ImportError;
import com.example.sistema.datos.dtos.ImportResult;
import com.example.sistema.datos.entities.ActionType;
import com.example.sistema.datos.utils.CsvUtils;
import com.example.sistema.movimientos.entities.Movement;
import com.example.sistema.movimientos.entities.MovementStatus;
import com.example.sistema.movimientos.entities.MovementType;
import com.example.sistema.movimientos.entities.PaymentMethod;
import com.example.sistema.movimientos.repositories.MovementRepository;
import com.example.sistema.movimientos.utils.MovementSpecifications;
import com.example.sistema.usuarios.entities.User;
import com.example.sistema.usuarios.services.UserService;

@Service
public class DataImportExportService {

	private static final Logger log = LoggerFactory.getLogger(DataImportExportService.class);

	private final CategoryRepository categoryRepository;
	private final MovementRepository movementRepository;
	private final UserService userService;
	private final ActionLogService actionLogService;
	private final int maxErrors;

	public DataImportExportService(CategoryRepository categoryRepository, MovementRepository movementRepository,
			UserService userService, ActionLogService actionLogService,
			@Value("${app.csv.max-errors}") int maxErrors) {
		this.categoryRepository = categoryRepository;
		this.movementRepository = movementRepository;
		this.userService = userService;
		this.actionLogService = actionLogService;
		this.maxErrors = maxErrors;
	}

	@Transactional
	public ImportResult importCategories(MultipartFile file) {
		User user = userService.getCurrentUserEntity();
		List<ImportError> errors = new ArrayList<>();
		int success = 0;
		int total = 0;
		CSVFormat format = CsvUtils.formatWithHeader("name", "type", "description");
		try (InputStreamReader reader = new InputStreamReader(file.getInputStream(), StandardCharsets.UTF_8);
				CSVParser parser = new CSVParser(reader, format)) {
			for (CSVRecord record : parser) {
				total++;
				try {
					String name = record.get("name");
					String typeValue = record.get("type");
					if (name == null || name.isBlank()) {
						throw new IllegalArgumentException("El nombre es obligatorio");
					}
					if (typeValue == null || typeValue.isBlank()) {
						throw new IllegalArgumentException("El tipo es obligatorio");
					}
					CategoryType type = CategoryType.valueOf(typeValue.trim().toUpperCase(Locale.ROOT));
					if (categoryRepository.existsByUserIdAndNameIgnoreCase(user.getId(), name.trim())) {
						throw new IllegalArgumentException("La categoria ya existe");
					}
					Category category = new Category();
					category.setName(name.trim());
					category.setDescription(record.get("description"));
					category.setType(type);
					category.setUser(user);
					categoryRepository.save(category);
					success++;
				} catch (Exception ex) {
					errors.add(new ImportError((int) record.getRecordNumber(), ex.getMessage()));
					if (errors.size() >= maxErrors) {
						break;
					}
				}
			}
		} catch (IOException ex) {
			throw new BadRequestException("No se pudo leer el archivo CSV");
		}
		actionLogService.logAction(user, ActionType.IMPORT, "CATEGORY", null, "Importacion de categorias");
		log.info("Importacion de categorias finalizada: total={}, success={}, failed={}", total, success,
				errors.size());
		return new ImportResult(total, success, errors.size(), errors);
	}

	@Transactional
	public ImportResult importMovements(MultipartFile file) {
		User user = userService.getCurrentUserEntity();
		List<ImportError> errors = new ArrayList<>();
		int success = 0;
		int total = 0;
		CSVFormat format = CsvUtils.formatWithHeader("amount", "date", "type", "category", "description",
				"paymentMethod", "tags", "status");
		try (InputStreamReader reader = new InputStreamReader(file.getInputStream(), StandardCharsets.UTF_8);
				CSVParser parser = new CSVParser(reader, format)) {
			for (CSVRecord record : parser) {
				total++;
				try {
					String amountValue = record.get("amount");
					String dateValue = record.get("date");
					String typeValue = record.get("type");
					String categoryName = record.get("category");
					if (amountValue == null || amountValue.isBlank()) {
						throw new IllegalArgumentException("El monto es obligatorio");
					}
					if (dateValue == null || dateValue.isBlank()) {
						throw new IllegalArgumentException("La fecha es obligatoria");
					}
					if (typeValue == null || typeValue.isBlank()) {
						throw new IllegalArgumentException("El tipo es obligatorio");
					}
					if (categoryName == null || categoryName.isBlank()) {
						throw new IllegalArgumentException("La categoria es obligatoria");
					}
					BigDecimal amount = new BigDecimal(amountValue.trim());
					if (amount.compareTo(BigDecimal.ZERO) <= 0) {
						throw new IllegalArgumentException("El monto debe ser mayor a cero");
					}
					LocalDate date = LocalDate.parse(dateValue.trim());
					MovementType type = MovementType.valueOf(typeValue.trim().toUpperCase(Locale.ROOT));
					Category category = categoryRepository
							.findByUserIdAndNameIgnoreCase(user.getId(), categoryName.trim())
							.orElseThrow(() -> new IllegalArgumentException("Categoria no encontrada"));
					Movement movement = new Movement();
					movement.setAmount(amount);
					movement.setDate(date);
					movement.setType(type);
					movement.setCategory(category);
					movement.setDescription(record.get("description"));
					movement.setPaymentMethod(parsePaymentMethod(record.get("paymentMethod")));
					MovementStatus status = parseStatus(record.get("status"));
					movement.setStatus(status == null ? MovementStatus.PENDING : status);
					movement.setTags(parseTags(record.get("tags")));
					movement.setUser(user);
					movementRepository.save(movement);
					success++;
				} catch (Exception ex) {
					errors.add(new ImportError((int) record.getRecordNumber(), ex.getMessage()));
					if (errors.size() >= maxErrors) {
						break;
					}
				}
			}
		} catch (IOException ex) {
			throw new BadRequestException("No se pudo leer el archivo CSV");
		}
		actionLogService.logAction(user, ActionType.IMPORT, "MOVEMENT", null, "Importacion de movimientos");
		log.info("Importacion de movimientos finalizada: total={}, success={}, failed={}", total, success,
				errors.size());
		return new ImportResult(total, success, errors.size(), errors);
	}

	@Transactional
	public byte[] exportCategories() {
		User user = userService.getCurrentUserEntity();
		try (Workbook workbook = new XSSFWorkbook();
				ByteArrayOutputStream out = new ByteArrayOutputStream()) {
			Sheet sheet = workbook.createSheet("Categorías");
			Row headerRow = sheet.createRow(0);
			headerRow.createCell(0).setCellValue("ID");
			headerRow.createCell(1).setCellValue("Nombre");
			headerRow.createCell(2).setCellValue("Tipo");
			headerRow.createCell(3).setCellValue("Descripción");

			int rowIdx = 1;
			for (Category category : categoryRepository.findByUserId(user.getId())) {
				Row row = sheet.createRow(rowIdx++);
				row.createCell(0).setCellValue(category.getId());
				row.createCell(1).setCellValue(category.getName());
				row.createCell(2).setCellValue(category.getType().name());
				row.createCell(3).setCellValue(category.getDescription() != null ? category.getDescription() : "");
			}
			workbook.write(out);
			actionLogService.logAction(user, ActionType.EXPORT, "CATEGORY", null, "Exportacion de categorias");
			log.info("Exportacion de categorias completada");
			return out.toByteArray();
		} catch (IOException ex) {
			throw new BadRequestException("No se pudo exportar Excel");
		}
	}

	@Transactional
	public byte[] exportMovements(LocalDate from, LocalDate to, MovementType type, Long categoryId, String tag) {
		User user = userService.getCurrentUserEntity();
		Specification<Movement> spec = Specification.where(MovementSpecifications.belongsToUser(user.getId()))
				.and(MovementSpecifications.dateFrom(from))
				.and(MovementSpecifications.dateTo(to))
				.and(MovementSpecifications.hasType(type))
				.and(MovementSpecifications.hasCategory(categoryId))
				.and(MovementSpecifications.hasTag(tag));
		List<Movement> movements = movementRepository.findAll(spec);
		try (Workbook workbook = new XSSFWorkbook();
				ByteArrayOutputStream out = new ByteArrayOutputStream()) {
			Sheet sheet = workbook.createSheet("Movimientos");
			Row headerRow = sheet.createRow(0);
			headerRow.createCell(0).setCellValue("ID");
			headerRow.createCell(1).setCellValue("Monto");
			headerRow.createCell(2).setCellValue("Fecha");
			headerRow.createCell(3).setCellValue("Tipo");
			headerRow.createCell(4).setCellValue("Categoría");
			headerRow.createCell(5).setCellValue("Descripción");
			headerRow.createCell(6).setCellValue("Método Pago");
			headerRow.createCell(7).setCellValue("Etiquetas");
			headerRow.createCell(8).setCellValue("Estado");

			int rowIdx = 1;
			for (Movement movement : movements) {
				Row row = sheet.createRow(rowIdx++);
				String tags = movement.getTags() == null ? "" : String.join(";", movement.getTags());
				row.createCell(0).setCellValue(movement.getId());
				row.createCell(1).setCellValue(movement.getAmount().doubleValue());
				row.createCell(2).setCellValue(movement.getDate().toString());
				row.createCell(3).setCellValue(movement.getType().name());
				row.createCell(4).setCellValue(movement.getCategory().getName());
				row.createCell(5).setCellValue(movement.getDescription() != null ? movement.getDescription() : "");
				row.createCell(6)
						.setCellValue(movement.getPaymentMethod() != null ? movement.getPaymentMethod().name() : "");
				row.createCell(7).setCellValue(tags);
				row.createCell(8).setCellValue(movement.getStatus() != null ? movement.getStatus().name() : "");
			}
			workbook.write(out);
			actionLogService.logAction(user, ActionType.EXPORT, "MOVEMENT", null, "Exportacion de movimientos");
			log.info("Exportacion de movimientos completada");
			return out.toByteArray();
		} catch (IOException ex) {
			throw new BadRequestException("No se pudo exportar Excel");
		}
	}

	private PaymentMethod parsePaymentMethod(String value) {
		if (value == null || value.isBlank()) {
			return null;
		}
		return PaymentMethod.valueOf(value.trim().toUpperCase(Locale.ROOT));
	}

	private MovementStatus parseStatus(String value) {
		if (value == null || value.isBlank()) {
			return null;
		}
		return MovementStatus.valueOf(value.trim().toUpperCase(Locale.ROOT));
	}

	private Set<String> parseTags(String value) {
		Set<String> tags = new HashSet<>();
		if (value == null || value.isBlank()) {
			return tags;
		}
		String[] parts = value.split(";");
		for (String part : parts) {
			String trimmed = part.trim();
			if (!trimmed.isEmpty()) {
				tags.add(trimmed);
			}
		}
		return tags;
	}
}
