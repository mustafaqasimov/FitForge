package com.mustafaqasimov.fitforge.repository;

import com.mustafaqasimov.fitforge.entity.entities.SessionExercise;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface SessionExerciseRepository extends JpaRepository<SessionExercise, Long> {

    Optional<SessionExercise> findBySessionIdAndExerciseId(Long sessionId, Long exerciseId);
}
