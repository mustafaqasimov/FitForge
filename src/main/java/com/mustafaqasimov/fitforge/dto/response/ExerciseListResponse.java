package com.mustafaqasimov.fitforge.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

import java.util.List;

@Getter
@Builder
@AllArgsConstructor
public class ExerciseListResponse {

    private final List<ExerciseItem> items;
    private final int total;

    @Getter
    @Builder
    @AllArgsConstructor
    public static class ExerciseItem {
        private final Long id;
        private final String slug;
        private final String name;
        private final String muscleGroup;
        private final String equipment;
        private final String difficulty;
        private final String primaryCue;
    }
}
