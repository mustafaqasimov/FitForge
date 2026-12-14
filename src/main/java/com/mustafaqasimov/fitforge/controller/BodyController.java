package com.mustafaqasimov.fitforge.controller;

import com.mustafaqasimov.fitforge.dto.request.BodyWeightRequest;
import com.mustafaqasimov.fitforge.dto.response.BodyWeightHistoryResponse;
import com.mustafaqasimov.fitforge.dto.response.ErrorResponse;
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
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/body")
@RequiredArgsConstructor
@Tag(name = "Body Metrics", description = "Body weight logging and historical trend tracking")
public class BodyController {

    private final NutritionAndBodyService nutritionAndBodyService;

    @GetMapping("/weight-history")
    @Operation(summary = "Get body weight history", description = "Returns body weight measurements over the last N weeks.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Weight history retrieved"),
            @ApiResponse(responseCode = "401", description = "Authentication required",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public ResponseEntity<BodyWeightHistoryResponse> getWeightHistory(
            @AuthenticationPrincipal Long userId,
            @Parameter(description = "Number of weeks to include (1-52)", example = "6")
            @RequestParam(defaultValue = "6") int weeks) {
        return ResponseEntity.ok(nutritionAndBodyService.getWeightHistory(userId, weeks));
    }

    @PostMapping("/weight")
    @Operation(summary = "Log body weight", description = "Records a new body weight measurement in kilograms.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Body weight logged"),
            @ApiResponse(responseCode = "400", description = "Validation error",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "401", description = "Authentication required",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public ResponseEntity<BodyWeightHistoryResponse.BodyWeightEntry> logWeight(
            @AuthenticationPrincipal Long userId,
            @Valid @RequestBody BodyWeightRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(nutritionAndBodyService.logWeight(userId, request));
    }
}
