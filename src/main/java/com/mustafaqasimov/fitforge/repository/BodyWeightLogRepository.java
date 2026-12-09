package com.mustafaqasimov.fitforge.repository;

import com.mustafaqasimov.fitforge.entity.entities.BodyWeightLog;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.Instant;
import java.util.List;

public interface BodyWeightLogRepository extends JpaRepository<BodyWeightLog, Long> {

    List<BodyWeightLog> findByUserIdAndRecordedAtAfterOrderByRecordedAtAsc(Long userId, Instant after);

    List<BodyWeightLog> findByUserIdOrderByRecordedAtDesc(Long userId);
}
