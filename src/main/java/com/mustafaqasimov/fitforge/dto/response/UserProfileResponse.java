package com.mustafaqasimov.fitforge.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
@AllArgsConstructor
public class UserProfileResponse {

    private final Long id;
    private final String name;
    private final String email;
    private final Integer streakDays;
    private final String level;
    private final String activePlan;
    private final Integer workoutsTarget;
    private final DailyTargets dailyTargets;

    @Getter
    @Builder
    @AllArgsConstructor
    public static class DailyTargets {
        private final Integer calories;
        private final Integer proteinG;
        private final Integer carbsG;
        private final Integer fatsG;
        private final Integer waterMl;
    }
}
