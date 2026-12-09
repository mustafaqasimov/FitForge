package com.mustafaqasimov.fitforge.controller;

import com.mustafaqasimov.fitforge.dto.request.AddSetRequest;
import com.mustafaqasimov.fitforge.dto.request.StartWorkoutSessionRequest;
import com.mustafaqasimov.fitforge.dto.request.UpdateSetRequest;
import com.mustafaqasimov.fitforge.dto.response.WorkoutCompleteResponse;
import com.mustafaqasimov.fitforge.dto.response.WorkoutSessionResponse;
import com.mustafaqasimov.fitforge.service.interfaces.WorkoutSessionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/workouts/sessions")
@RequiredArgsConstructor
public class WorkoutSessionController {

    private final WorkoutSessionService workoutSessionService;

    @PostMapping
    public ResponseEntity<WorkoutSessionResponse> startSession(
            @AuthenticationPrincipal Long userId,
            @RequestBody(required = false) StartWorkoutSessionRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(workoutSessionService.startSession(userId, request));
    }

    @GetMapping("/active")
    public ResponseEntity<WorkoutSessionResponse> getActiveSession(@AuthenticationPrincipal Long userId) {
        return ResponseEntity.ok(workoutSessionService.getActiveSession(userId));
    }

    @PostMapping("/{sessionId}/exercises/{exerciseId}/sets")
    public ResponseEntity<WorkoutSessionResponse.WorkoutSetDto> addSet(
            @AuthenticationPrincipal Long userId,
            @PathVariable Long sessionId,
            @PathVariable Long exerciseId,
            @Valid @RequestBody(required = false) AddSetRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(workoutSessionService.addSet(userId, sessionId, exerciseId, request));
    }

    @PatchMapping("/{sessionId}/sets/{setId}")
    public ResponseEntity<WorkoutSessionResponse.WorkoutSetDto> updateSet(
            @AuthenticationPrincipal Long userId,
            @PathVariable Long sessionId,
            @PathVariable Long setId,
            @Valid @RequestBody UpdateSetRequest request) {
        return ResponseEntity.ok(workoutSessionService.updateSet(userId, sessionId, setId, request));
    }

    @DeleteMapping("/{sessionId}/sets/{setId}")
    public ResponseEntity<Void> deleteSet(
            @AuthenticationPrincipal Long userId,
            @PathVariable Long sessionId,
            @PathVariable Long setId) {
        workoutSessionService.deleteSet(userId, sessionId, setId);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{sessionId}/complete")
    public ResponseEntity<WorkoutCompleteResponse> completeSession(
            @AuthenticationPrincipal Long userId,
            @PathVariable Long sessionId) {
        return ResponseEntity.ok(workoutSessionService.completeSession(userId, sessionId));
    }
}
