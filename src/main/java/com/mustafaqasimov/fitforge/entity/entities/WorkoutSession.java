package com.mustafaqasimov.fitforge.entity.entities;

import com.mustafaqasimov.fitforge.entity.base.BaseEntity;
import com.mustafaqasimov.fitforge.enums.SessionStatus;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.FieldDefaults;
import lombok.experimental.SuperBuilder;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "workout_sessions")
@SuperBuilder
@Getter
@Setter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@FieldDefaults(level = AccessLevel.PRIVATE)
public class WorkoutSession extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "routine_id")
    Routine routine;

    @Column(name = "routine_name", nullable = false, length = 100)
    String routineName;

    @Builder.Default
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    SessionStatus status = SessionStatus.IN_PROGRESS;

    @Builder.Default
    @Column(name = "started_at", nullable = false)
    Instant startedAt = Instant.now();

    @Column(name = "ended_at")
    Instant endedAt;

    @Builder.Default
    @Column(name = "total_volume_kg", nullable = false)
    Double totalVolumeKg = 0.0;

    @Builder.Default
    @OneToMany(mappedBy = "session", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("orderIndex ASC")
    List<SessionExercise> exercises = new ArrayList<>();
}
