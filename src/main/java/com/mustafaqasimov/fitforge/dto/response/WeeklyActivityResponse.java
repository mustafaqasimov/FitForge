package com.mustafaqasimov.fitforge.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDate;
import java.util.List;

@Getter
@Builder
@AllArgsConstructor
public class WeeklyActivityResponse {

    private final LocalDate weekStart;
    private final List<DayActivity> days;

    @Getter
    @Builder
    @AllArgsConstructor
    public static class DayActivity {
        private final String day;
        private final double volumeKg;
        private final long durationMinutes;
        private final String focus;
        private final boolean completed;
    }
}
