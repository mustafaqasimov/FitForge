package com.mustafaqasimov.fitforge.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

import java.util.List;

@Getter
@Builder
@AllArgsConstructor
public class WorkoutCompleteResponse {

    private final Long sessionId;
    private final String status;
    private final long durationSeconds;
    private final double totalVolumeKg;
    private final int completedSets;
    private final int totalSets;
    private final List<NewPersonalRecord> newPersonalRecords;
    private final int updatedStreakDays;

    @Getter
    @Builder
    @AllArgsConstructor
    public static class NewPersonalRecord {
        private final String exercise;
        private final double weightKg;
        private final int reps;
    }
}
