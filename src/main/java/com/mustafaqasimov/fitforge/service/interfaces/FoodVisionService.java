package com.mustafaqasimov.fitforge.service.interfaces;

import com.mustafaqasimov.fitforge.dto.request.FoodPhotoAnalyzeRequest;
import com.mustafaqasimov.fitforge.dto.response.FoodPhotoAnalysisResponse;

public interface FoodVisionService {

    FoodPhotoAnalysisResponse analyzeFoodPhoto(FoodPhotoAnalyzeRequest request);
}
