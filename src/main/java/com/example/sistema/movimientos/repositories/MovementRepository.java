package com.example.sistema.movimientos.repositories;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.example.sistema.movimientos.entities.Movement;
import com.example.sistema.movimientos.entities.MovementType;

public interface MovementRepository extends JpaRepository<Movement, Long>, JpaSpecificationExecutor<Movement> {

	Optional<Movement> findByIdAndUserId(Long id, Long userId);

	boolean existsByCategoryIdAndUserId(Long categoryId, Long userId);

	List<Movement> findByUserIdAndDateBetween(Long userId, LocalDate start, LocalDate end);

	@Query("select coalesce(sum(m.amount), 0) from Movement m where m.user.id = :userId and m.type = :type and m.date between :start and :end")
	BigDecimal sumByUserAndTypeBetween(@Param("userId") Long userId, @Param("type") MovementType type,
			@Param("start") LocalDate start, @Param("end") LocalDate end);

	@Query("select coalesce(sum(m.amount), 0) from Movement m where m.user.id = :userId and m.type = 'EXPENSE' and m.category.id = :categoryId and m.date between :start and :end")
	BigDecimal sumExpensesByCategoryAndMonth(@Param("userId") Long userId, @Param("categoryId") Long categoryId,
			@Param("start") LocalDate start, @Param("end") LocalDate end);
}
