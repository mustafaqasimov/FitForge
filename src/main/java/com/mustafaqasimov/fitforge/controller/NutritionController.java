package com.mustafaqasimov.fitforge.controller;

import com.mustafaqasimov.fitforge.dto.request.MacroLogRequest;
import com.mustafaqasimov.fitforge.dto.request.WaterLogRequest;
import com.mustafaqasimov.fitforge.dto.response.DailyNutritionResponse;
import com.mustafaqasimov.fitforge.dto.response.WaterResponse;
import com.mustafaqasimov.fitforge.service.interfaces.NutritionAndBodyService;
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
public class NutritionController {

    private final NutritionAndBodyService nutritionAndBodyService;

    @GetMapping("/daily")
    public ResponseEntity<DailyNutritionResponse> getDailyNutrition(
            @AuthenticationPrincipal Long userId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return ResponseEntity.ok(nutritionAndBodyService.getDailyNutrition(userId, date));
    }

    @PostMapping("/macros/log")
    public ResponseEntity<DailyNutritionResponse> logMacros(
            @AuthenticationPrincipal Long userId,
            @Valid @RequestBody MacroLogRequest request) {
        return ResponseEntity.ok(nutritionAndBodyService.logMacros(userId, request));
    }

    @PostMapping("/water")
    public ResponseEntity<WaterResponse> updateWater(
            @AuthenticationPrincipal Long userId,
            @Valid @RequestBody WaterLogRequest request) {
        return ResponseEntity.ok(nutritionAndBodyService.updateWater(userId, request));
    }
}
