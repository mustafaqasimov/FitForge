package com.mustafaqasimov.fitforge.repository;

import com.mustafaqasimov.fitforge.entity.entities.PersonalRecord;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface PersonalRecordRepository extends JpaRepository<PersonalRecord, Long> {

    @EntityGraph(attributePaths = {"exercise"})
    List<PersonalRecord> findByUserIdOrderByAchievedAtDesc(Long userId);

    Optional<PersonalRecord> findByUserIdAndExerciseId(Long userId, Long exerciseId);
}
