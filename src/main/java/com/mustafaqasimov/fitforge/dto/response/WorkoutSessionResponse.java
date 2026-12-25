package com.mustafaqasimov.fitforge.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

import java.time.Instant;
import java.util.List;

@Getter
@Builder
@AllArgsConstructor
public class WorkoutSessionResponse {

    private final Long id;
    private final Long routineId;
    private final String routineName;
    private final String status;
    private final Instant startedAt;
    private final Instant endedAt;
    private final Double totalVolumeKg;
    private final List<SessionExerciseDto> exercises;

    @Getter
    @Builder
    @AllArgsConstructor
    public static class SessionExerciseDto {
        private final Long id;
        private final Long exerciseId;
        private final String exerciseName;
        private final String muscleGroup;
        private final String equipment;
        private final Integer orderIndex;
        private final List<WorkoutSetDto> sets;
    }

    @Getter
    @Builder
    @AllArgsConstructor
    public static class WorkoutSetDto {
        private final Long id;
        private final Integer setOrder;
        private final Double weightKg;
        private final Integer reps;
        private final Boolean completed;
    }
}
