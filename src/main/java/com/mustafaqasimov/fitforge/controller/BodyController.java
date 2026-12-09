package com.mustafaqasimov.fitforge.controller;

import com.mustafaqasimov.fitforge.dto.request.BodyWeightRequest;
import com.mustafaqasimov.fitforge.dto.response.BodyWeightHistoryResponse;
import com.mustafaqasimov.fitforge.service.interfaces.NutritionAndBodyService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/body")
@RequiredArgsConstructor
public class BodyController {

    private final NutritionAndBodyService nutritionAndBodyService;

    @GetMapping("/weight-history")
    public ResponseEntity<BodyWeightHistoryResponse> getWeightHistory(
            @AuthenticationPrincipal Long userId,
            @RequestParam(defaultValue = "6") int weeks) {
        return ResponseEntity.ok(nutritionAndBodyService.getWeightHistory(userId, weeks));
    }

    @PostMapping("/weight")
    public ResponseEntity<BodyWeightHistoryResponse.BodyWeightEntry> logWeight(
            @AuthenticationPrincipal Long userId,
            @Valid @RequestBody BodyWeightRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(nutritionAndBodyService.logWeight(userId, request));
    }
}
