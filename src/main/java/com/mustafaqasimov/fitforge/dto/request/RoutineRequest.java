package com.mustafaqasimov.fitforge.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
public class RoutineRequest {

    @NotBlank(message = "Routine name is required")
    @Size(max = 100, message = "Routine name must be at most 100 characters")
    private String name;

    @Size(max = 200, message = "Subtitle must be at most 200 characters")
    private String subtitle;

    @Size(max = 30, message = "Difficulty must be at most 30 characters")
    private String difficulty;

    @Min(value = 1, message = "Estimated duration must be >= 1")
    private Integer estimatedDurationMin;

    @Size(max = 255, message = "Focus tags must be at most 255 characters")
    private String focusTags;

    @Valid
    private List<RoutineExerciseItem> exercises = new ArrayList<>();

    @Getter
    @Setter
    @NoArgsConstructor
    public static class RoutineExerciseItem {
        @NotNull(message = "Exercise ID is required")
        private Long exerciseId;

        @Min(value = 1, message = "Target sets must be >= 1")
        private Integer targetSets = 3;

        @Size(max = 30, message = "Target reps must be at most 30 characters")
        private String targetReps = "8-12";

        @Min(value = 0, message = "Target weight must be >= 0")
        private Double targetWeightKg = 0.0;
    }
}
