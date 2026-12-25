package com.mustafaqasimov.fitforge.controller;

import com.mustafaqasimov.fitforge.dto.request.AddSetRequest;
import com.mustafaqasimov.fitforge.dto.request.StartWorkoutSessionRequest;
import com.mustafaqasimov.fitforge.dto.request.UpdateSetRequest;
import com.mustafaqasimov.fitforge.dto.response.ErrorResponse;
import com.mustafaqasimov.fitforge.dto.response.WorkoutCompleteResponse;
import com.mustafaqasimov.fitforge.dto.response.WorkoutSessionResponse;
import com.mustafaqasimov.fitforge.service.interfaces.WorkoutSessionService;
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

import java.util.List;

@RestController
@RequestMapping("/api/v1/workouts/sessions")
@RequiredArgsConstructor
@Tag(name = "Active Workout Sessions", description = "Start, log sets, and complete live workout sessions with automatic PR & streak updates")
public class WorkoutSessionController {

    private final WorkoutSessionService workoutSessionService;

    @PostMapping
    @Operation(summary = "Start workout session", description = "Starts a new in-progress workout session (empty or pre-populated from a routineId).")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Workout session started"),
            @ApiResponse(responseCode = "400", description = "An active session is already in progress",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "403", description = "Routine belongs to another user",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Routine not found",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public ResponseEntity<WorkoutSessionResponse> startSession(
            @AuthenticationPrincipal Long userId,
            @RequestBody(required = false) StartWorkoutSessionRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(workoutSessionService.startSession(userId, request));
    }

    @GetMapping("/active")
    @Operation(summary = "Get active session", description = "Returns the user's currently in-progress workout session.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Active session retrieved"),
            @ApiResponse(responseCode = "404", description = "No active workout session found",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public ResponseEntity<WorkoutSessionResponse> getActiveSession(@AuthenticationPrincipal Long userId) {
        return ResponseEntity.ok(workoutSessionService.getActiveSession(userId));
    }

    @GetMapping("/history")
    @Operation(summary = "Get completed workout history", description = "Returns completed workout sessions with exercises and sets over the last N days.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Workout history retrieved"),
            @ApiResponse(responseCode = "401", description = "Authentication required",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public ResponseEntity<List<WorkoutSessionResponse>> getSessionHistory(
            @AuthenticationPrincipal Long userId,
            @Parameter(description = "Number of past days to include (1-365)", example = "90")
            @RequestParam(defaultValue = "90") int days) {
        return ResponseEntity.ok(workoutSessionService.getSessionHistory(userId, days));
    }

    @PostMapping("/{sessionId}/exercises/{exerciseId}/sets")
    @Operation(summary = "Add set to exercise", description = "Adds a new set to an exercise within an active workout session.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Set added"),
            @ApiResponse(responseCode = "400", description = "Validation error or session already completed",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "403", description = "Session belongs to another user",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Session or exercise not found",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public ResponseEntity<WorkoutSessionResponse.WorkoutSetDto> addSet(
            @AuthenticationPrincipal Long userId,
            @Parameter(description = "Workout session ID", example = "1") @PathVariable Long sessionId,
            @Parameter(description = "Exercise ID", example = "1") @PathVariable Long exerciseId,
            @Valid @RequestBody(required = false) AddSetRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(workoutSessionService.addSet(userId, sessionId, exerciseId, request));
    }

    @PatchMapping("/{sessionId}/sets/{setId}")
    @Operation(summary = "Update a set", description = "Updates weightKg, reps, or completion status of a set in an active workout session.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Set updated"),
            @ApiResponse(responseCode = "400", description = "Validation error or session already completed",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "403", description = "Session belongs to another user",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Session or set not found",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public ResponseEntity<WorkoutSessionResponse.WorkoutSetDto> updateSet(
            @AuthenticationPrincipal Long userId,
            @Parameter(description = "Workout session ID", example = "1") @PathVariable Long sessionId,
            @Parameter(description = "Workout set ID", example = "1") @PathVariable Long setId,
            @Valid @RequestBody UpdateSetRequest request) {
        return ResponseEntity.ok(workoutSessionService.updateSet(userId, sessionId, setId, request));
    }

    @DeleteMapping("/{sessionId}/sets/{setId}")
    @Operation(summary = "Delete a set", description = "Removes a set from an active workout session.")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Set deleted"),
            @ApiResponse(responseCode = "403", description = "Session belongs to another user",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Session or set not found",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public ResponseEntity<Void> deleteSet(
            @AuthenticationPrincipal Long userId,
            @Parameter(description = "Workout session ID", example = "1") @PathVariable Long sessionId,
            @Parameter(description = "Workout set ID", example = "1") @PathVariable Long setId) {
        workoutSessionService.deleteSet(userId, sessionId, setId);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{sessionId}/complete")
    @Operation(
            summary = "Complete workout session",
            description = "Atomically marks the session as completed, calculates total volume from completed sets, updates Personal Records (PRs), and increments the user's streak."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Workout completed"),
            @ApiResponse(responseCode = "400", description = "Session already completed",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "403", description = "Session belongs to another user",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Session not found",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public ResponseEntity<WorkoutCompleteResponse> completeSession(
            @AuthenticationPrincipal Long userId,
            @Parameter(description = "Workout session ID", example = "1") @PathVariable Long sessionId) {
        return ResponseEntity.ok(workoutSessionService.completeSession(userId, sessionId));
    }
}
