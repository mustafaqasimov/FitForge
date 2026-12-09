package com.mustafaqasimov.fitforge.entity.entities;

import com.mustafaqasimov.fitforge.entity.base.BaseEntity;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.FieldDefaults;
import lombok.experimental.SuperBuilder;

@Entity
@Table(name = "routine_exercises")
@SuperBuilder
@Getter
@Setter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@FieldDefaults(level = AccessLevel.PRIVATE)
public class RoutineExercise extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "routine_id", nullable = false)
    Routine routine;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "exercise_id", nullable = false)
    Exercise exercise;

    @Column(name = "order_index", nullable = false)
    Integer orderIndex;

    @Builder.Default
    @Column(name = "target_sets", nullable = false)
    Integer targetSets = 3;

    @Builder.Default
    @Column(name = "target_reps", nullable = false, length = 30)
    String targetReps = "8-12";

    @Builder.Default
    @Column(name = "target_weight_kg", nullable = false)
    Double targetWeightKg = 0.0;
}
