package com.mustafaqasimov.fitforge.controller;

import com.mustafaqasimov.fitforge.dto.request.FoodPhotoAnalyzeRequest;
import com.mustafaqasimov.fitforge.dto.request.MacroLogRequest;
import com.mustafaqasimov.fitforge.dto.request.MealTextAnalyzeRequest;
import com.mustafaqasimov.fitforge.dto.request.WaterLogRequest;
import com.mustafaqasimov.fitforge.dto.response.DailyNutritionResponse;
import com.mustafaqasimov.fitforge.dto.response.ErrorResponse;
import com.mustafaqasimov.fitforge.dto.response.FoodPhotoAnalysisResponse;
import com.mustafaqasimov.fitforge.dto.response.WaterResponse;
import com.mustafaqasimov.fitforge.service.interfaces.FoodVisionService;
import com.mustafaqasimov.fitforge.service.interfaces.NutritionAndBodyService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

@RestController
@RequestMapping("/api/v1/nutrition")
@RequiredArgsConstructor
@Tag(name = "Nutrition Tracker", description = "Daily macronutrient, calorie, and water intake tracking")
public class NutritionController {

    private final NutritionAndBodyService nutritionAndBodyService;
    private final FoodVisionService foodVisionService;

    @GetMapping("/daily")
    @Operation(summary = "Get daily nutrition stats", description = "Returns logged macros, calculated calories, water intake, and user targets for the given date (defaults to today UTC).")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Daily nutrition retrieved"),
            @ApiResponse(responseCode = "401", description = "Authentication required",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public ResponseEntity<DailyNutritionResponse> getDailyNutrition(
            @AuthenticationPrincipal Long userId,
            @Parameter(description = "Date in YYYY-MM-DD format (defaults to today UTC)", example = "2026-12-06")
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return ResponseEntity.ok(nutritionAndBodyService.getDailyNutrition(userId, date));
    }

    @PostMapping("/macros/log")
    @Operation(summary = "Log macronutrients", description = "Adds protein, carbs, and fats (in grams) to the specified date's log.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Macros logged"),
            @ApiResponse(responseCode = "400", description = "Validation error",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "401", description = "Authentication required",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public ResponseEntity<DailyNutritionResponse> logMacros(
            @AuthenticationPrincipal Long userId,
            @Valid @RequestBody MacroLogRequest request) {
        return ResponseEntity.ok(nutritionAndBodyService.logMacros(userId, request));
    }

    @PostMapping("/water")
    @Operation(summary = "Update water intake", description = "Increments, decrements, or resets daily water intake in milliliters.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Water intake updated"),
            @ApiResponse(responseCode = "401", description = "Authentication required",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public ResponseEntity<WaterResponse> updateWater(
            @AuthenticationPrincipal Long userId,
            @Valid @RequestBody WaterLogRequest request) {
        return ResponseEntity.ok(nutritionAndBodyService.updateWater(userId, request));
    }

    @PostMapping("/analyze-photo")
    @Operation(
            summary = "Analyze food photo with AI",
            description = "Uses Gemini Vision to identify food items in a meal photo and estimate portion grams, calories, and macronutrients."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Food photo analyzed successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid image payload or AI configuration error",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "401", description = "Authentication required",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public ResponseEntity<FoodPhotoAnalysisResponse> analyzeFoodPhoto(
            @Valid @RequestBody FoodPhotoAnalyzeRequest request) {
        return ResponseEntity.ok(foodVisionService.analyzeFoodPhoto(request));
    }

    @PostMapping("/analyze-text")
    @Operation(
            summary = "Analyze meal text with AI",
            description = "Uses Gemini to estimate portion grams, calories, and macronutrients from a typed meal description."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Meal text analyzed successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid description or AI configuration error",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "401", description = "Authentication required",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public ResponseEntity<FoodPhotoAnalysisResponse> analyzeMealText(
            @Valid @RequestBody MealTextAnalyzeRequest request) {
        return ResponseEntity.ok(foodVisionService.analyzeMealText(request));
    }
}
