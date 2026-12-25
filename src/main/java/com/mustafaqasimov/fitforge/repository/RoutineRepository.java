package com.mustafaqasimov.fitforge.repository;

import com.mustafaqasimov.fitforge.entity.entities.Routine;
import com.mustafaqasimov.fitforge.enums.ActiveStatus;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface RoutineRepository extends JpaRepository<Routine, Long> {

    @EntityGraph(attributePaths = {"exercises", "exercises.exercise"})
    List<Routine> findByUserIdAndActiveStatusOrderByCreatedAtDesc(Long userId, ActiveStatus activeStatus);

    @EntityGraph(attributePaths = {"exercises", "exercises.exercise"})
    Optional<Routine> findByIdAndActiveStatus(Long id, ActiveStatus activeStatus);
}
