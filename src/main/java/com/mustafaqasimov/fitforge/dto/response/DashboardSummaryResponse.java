package com.mustafaqasimov.fitforge.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

import java.util.List;

@Getter
@Builder
@AllArgsConstructor
public class DashboardSummaryResponse {

    private final Kpis kpis;
    private final TodayRoutine todayRoutine;

    @Getter
    @Builder
    @AllArgsConstructor
    public static class Kpis {
        private final double weeklyVolumeKg;
        private final double weeklyVolumeDeltaPct;
        private final int workoutsCompleted;
        private final int workoutsTarget;
        private final int activeCaloriesKcal;
        private final double currentBodyWeightKg;
        private final double weightDelta6wKg;
    }

    @Getter
    @Builder
    @AllArgsConstructor
    public static class TodayRoutine {
        private final Long id;
        private final String title;
        private final String subtitle;
        private final List<RoutineExerciseSummary> exercises;
    }

    @Getter
    @Builder
    @AllArgsConstructor
    public static class RoutineExerciseSummary {
        private final Long exerciseId;
        private final String name;
        private final String sets;
        private final String target;
    }
}
