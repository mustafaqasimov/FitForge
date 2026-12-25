package com.mustafaqasimov.fitforge.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FoodPhotoAnalysisResponse {

    private String mealName;
    private Integer estimatedWeightG;
    private Integer calories;
    private Integer proteinG;
    private Integer carbsG;
    private Integer fatsG;
    private String confidence;
    private String summary;
    private List<DetectedFoodItem> items;

    @Getter
    @Setter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class DetectedFoodItem {
        private String name;
        private Integer estimatedGrams;
        private Integer calories;
        private Integer proteinG;
        private Integer carbsG;
        private Integer fatsG;
    }
}
