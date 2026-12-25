package com.mustafaqasimov.fitforge.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

@Getter
@Builder
@AllArgsConstructor
public class UserDataExportResponse {

    private final Instant exportedAt;
    private final UserProfileResponse profile;
    private final List<RoutineResponse> routines;
    private final List<WorkoutSessionResponse> workoutSessions;
    private final List<PersonalRecordResponse> personalRecords;
    private final List<NutritionEntry> nutritionLogs;
    private final List<BodyWeightHistoryResponse.BodyWeightEntry> bodyWeightLogs;

    @Getter
    @Builder
    @AllArgsConstructor
    public static class NutritionEntry {
        private final LocalDate date;
        private final int proteinG;
        private final int carbsG;
        private final int fatsG;
        private final int waterMl;
    }
}
