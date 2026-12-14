package com.mustafaqasimov.fitforge.repository;

import com.mustafaqasimov.fitforge.entity.entities.DailyNutritionLog;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.Optional;

public interface DailyNutritionLogRepository extends JpaRepository<DailyNutritionLog, Long> {

    Optional<DailyNutritionLog> findByUserIdAndLogDate(Long userId, LocalDate logDate);

    java.util.List<DailyNutritionLog> findByUserIdOrderByLogDateDesc(Long userId);
}
