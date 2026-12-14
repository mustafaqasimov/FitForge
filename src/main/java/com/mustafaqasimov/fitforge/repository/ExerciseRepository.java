package com.mustafaqasimov.fitforge.repository;

import com.mustafaqasimov.fitforge.entity.entities.Exercise;
import com.mustafaqasimov.fitforge.enums.ActiveStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ExerciseRepository extends JpaRepository<Exercise, Long> {

    Optional<Exercise> findBySlugAndActiveStatus(String slug, ActiveStatus activeStatus);

    Optional<Exercise> findByIdAndActiveStatus(Long id, ActiveStatus activeStatus);

    List<Exercise> findByActiveStatusOrderByNameAsc(ActiveStatus activeStatus);
}
