package com.mustafaqasimov.fitforge.entity.entities;

import com.mustafaqasimov.fitforge.entity.base.BaseEntity;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.FieldDefaults;
import lombok.experimental.SuperBuilder;

@Entity
@Table(name = "workout_sets")
@SuperBuilder
@Getter
@Setter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@FieldDefaults(level = AccessLevel.PRIVATE)
public class WorkoutSet extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "session_exercise_id", nullable = false)
    SessionExercise sessionExercise;

    @Column(name = "set_order", nullable = false)
    Integer setOrder;

    @Builder.Default
    @Column(name = "weight_kg", nullable = false)
    Double weightKg = 0.0;

    @Builder.Default
    @Column(nullable = false)
    Integer reps = 0;

    @Builder.Default
    @Column(nullable = false)
    Boolean completed = false;
}
