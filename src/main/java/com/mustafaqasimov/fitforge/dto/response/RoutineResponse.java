package com.mustafaqasimov.fitforge.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

import java.time.Instant;
import java.util.List;

@Getter
@Builder
@AllArgsConstructor
public class RoutineResponse {

    private final Long id;
    private final String name;
    private final String subtitle;
    private final String difficulty;
    private final Integer estimatedDurationMin;
    private final String focusTags;
    private final Instant createdAt;
    private final List<RoutineExerciseDetail> exercises;

    @Getter
    @Builder
    @AllArgsConstructor
    public static class RoutineExerciseDetail {
        private final Long id;
        private final Long exerciseId;
        private final String exerciseSlug;
        private final String exerciseName;
        private final String muscleGroup;
        private final String equipment;
        private final Integer orderIndex;
        private final Integer targetSets;
        private final String targetReps;
        private final Double targetWeightKg;
    }
}
