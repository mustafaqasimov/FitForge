package com.mustafaqasimov.fitforge.repository;

import com.mustafaqasimov.fitforge.entity.entities.WorkoutSession;
import com.mustafaqasimov.fitforge.enums.ActiveStatus;
import com.mustafaqasimov.fitforge.enums.SessionStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

public interface WorkoutSessionRepository extends JpaRepository<WorkoutSession, Long> {

    Optional<WorkoutSession> findFirstByUserIdAndStatusAndActiveStatusOrderByStartedAtDesc(
            Long userId, SessionStatus status, ActiveStatus activeStatus);

    Optional<WorkoutSession> findFirstByUserIdAndStatusAndActiveStatusAndIdNotOrderByEndedAtDesc(
            Long userId, SessionStatus status, ActiveStatus activeStatus, Long excludeId);

    Optional<WorkoutSession> findByIdAndActiveStatus(Long id, ActiveStatus activeStatus);

    List<WorkoutSession> findByUserIdAndStatusAndActiveStatusAndStartedAtBetweenOrderByStartedAtAsc(
            Long userId, SessionStatus status, ActiveStatus activeStatus, Instant start, Instant end);

    List<WorkoutSession> findByUserIdAndActiveStatusOrderByStartedAtDesc(Long userId, ActiveStatus activeStatus);
}
