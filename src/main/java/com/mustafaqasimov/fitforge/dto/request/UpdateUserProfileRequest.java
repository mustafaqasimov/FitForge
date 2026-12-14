package com.mustafaqasimov.fitforge.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class UpdateUserProfileRequest {

    @Size(min = 1, max = 50, message = "Name must be between 1 and 50 characters")
    private String name;

    @Size(max = 50, message = "Level must be at most 50 characters")
    private String level;

    @Size(max = 100, message = "Active plan must be at most 100 characters")
    private String activePlan;

    @Min(value = 1, message = "Workouts target must be >= 1")
    private Integer workoutsTarget;

    @Valid
    private DailyTargetsUpdate dailyTargets;

    @Getter
    @Setter
    @NoArgsConstructor
    public static class DailyTargetsUpdate {
        @Min(value = 0, message = "Calories must be >= 0")
        private Integer calories;

        @Min(value = 0, message = "Protein must be >= 0")
        private Integer proteinG;

        @Min(value = 0, message = "Carbs must be >= 0")
        private Integer carbsG;

        @Min(value = 0, message = "Fats must be >= 0")
        private Integer fatsG;

        @Min(value = 0, message = "Water target must be >= 0")
        private Integer waterMl;
    }
}
