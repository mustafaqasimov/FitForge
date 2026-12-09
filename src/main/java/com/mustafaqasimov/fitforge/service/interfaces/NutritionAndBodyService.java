package com.mustafaqasimov.fitforge.service.interfaces;

import com.mustafaqasimov.fitforge.dto.request.BodyWeightRequest;
import com.mustafaqasimov.fitforge.dto.request.MacroLogRequest;
import com.mustafaqasimov.fitforge.dto.request.WaterLogRequest;
import com.mustafaqasimov.fitforge.dto.response.BodyWeightHistoryResponse;
import com.mustafaqasimov.fitforge.dto.response.DailyNutritionResponse;
import com.mustafaqasimov.fitforge.dto.response.WaterResponse;

import java.time.LocalDate;

public interface NutritionAndBodyService {
    DailyNutritionResponse getDailyNutrition(Long userId, LocalDate date);

    DailyNutritionResponse logMacros(Long userId, MacroLogRequest request);

    WaterResponse updateWater(Long userId, WaterLogRequest request);

    BodyWeightHistoryResponse getWeightHistory(Long userId, int weeks);

    BodyWeightHistoryResponse.BodyWeightEntry logWeight(Long userId, BodyWeightRequest request);
}
