package com.mustafaqasimov.fitforge.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDate;

@Getter
@Builder
@AllArgsConstructor
public class DailyNutritionResponse {

    private final LocalDate date;
    private final int proteinG;
    private final int carbsG;
    private final int fatsG;
    private final int calories;
    private final int waterMl;
    private final UserProfileResponse.DailyTargets targets;
}
