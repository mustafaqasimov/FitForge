package com.mustafaqasimov.fitforge.controller;

import com.mustafaqasimov.fitforge.dto.response.ErrorResponse;
import com.mustafaqasimov.fitforge.dto.response.ExerciseListResponse;
import com.mustafaqasimov.fitforge.service.interfaces.RoutineService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/exercises")
@RequiredArgsConstructor
@Tag(name = "Exercise Library", description = "Browse and filter exercises by muscle group, equipment, and search query")
public class ExerciseController {

    private final RoutineService routineService;

    @GetMapping
    @Operation(summary = "Search exercise library", description = "Returns exercises matching optional muscle group, equipment, and name search filters.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Exercises retrieved"),
            @ApiResponse(responseCode = "401", description = "Authentication required",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public ResponseEntity<ExerciseListResponse> getExercises(
            @Parameter(description = "Filter by muscle group (e.g. Chest, Back, Legs, Shoulders, Arms)", example = "Chest")
            @RequestParam(required = false) String muscle,
            @Parameter(description = "Filter by equipment (e.g. Barbell, Dumbbell, Cable, Machine)", example = "Barbell")
            @RequestParam(required = false) String equipment,
            @Parameter(description = "Case-insensitive search by exercise name", example = "bench")
            @RequestParam(required = false) String q) {
        return ResponseEntity.ok(routineService.searchExercises(muscle, equipment, q));
    }
}
