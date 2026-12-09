package com.mustafaqasimov.fitforge.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

import java.time.Instant;

@Getter
@Builder
@AllArgsConstructor
public class PersonalRecordResponse {
    private final Long id;
    private final Long exerciseId;
    private final String exerciseName;
    private final String muscleGroup;
    private final Double weightKg;
    private final Integer reps;
    private final Instant achievedAt;
}
