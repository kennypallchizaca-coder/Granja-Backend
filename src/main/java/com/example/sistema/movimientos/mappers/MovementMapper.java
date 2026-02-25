package com.example.sistema.movimientos.mappers;

import com.example.sistema.movimientos.dtos.MovementResponse;
import com.example.sistema.movimientos.entities.Movement;

public class MovementMapper {

	public MovementResponse toResponse(Movement movement, boolean budgetExceeded) {
		return new MovementResponse(movement.getId(), movement.getAmount(), movement.getDate(), movement.getType(),
				movement.getCategory().getId(), movement.getCategory().getName(), movement.getDescription(),
				movement.getPaymentMethod(), movement.getTags(), movement.getStatus(), movement.getCreatedAt(),
				movement.getUpdatedAt(), budgetExceeded);
	}
}
