package com.mustafaqasimov.fitforge.repository;

import com.mustafaqasimov.fitforge.entity.entities.Exercise;
import com.mustafaqasimov.fitforge.enums.ActiveStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface ExerciseRepository extends JpaRepository<Exercise, Long> {

    Optional<Exercise> findBySlugAndActiveStatus(String slug, ActiveStatus activeStatus);

    Optional<Exercise> findByIdAndActiveStatus(Long id, ActiveStatus activeStatus);

    @Query("""
            SELECT e FROM Exercise e
            WHERE e.activeStatus = :status
              AND (:muscle IS NULL OR LOWER(e.muscleGroup) = LOWER(:muscle))
              AND (:equipment IS NULL OR LOWER(e.equipment) = LOWER(:equipment))
              AND (:q IS NULL OR LOWER(e.name) LIKE LOWER(CONCAT('%', :q, '%')))
            ORDER BY e.name ASC
            """)
    List<Exercise> search(
            @Param("status") ActiveStatus status,
            @Param("muscle") String muscle,
            @Param("equipment") String equipment,
            @Param("q") String q
    );
}
