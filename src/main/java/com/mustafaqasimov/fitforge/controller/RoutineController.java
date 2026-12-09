package com.mustafaqasimov.fitforge.controller;

import com.mustafaqasimov.fitforge.dto.request.RoutineRequest;
import com.mustafaqasimov.fitforge.dto.response.RoutineResponse;
import com.mustafaqasimov.fitforge.service.interfaces.RoutineService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/routines")
@RequiredArgsConstructor
public class RoutineController {

    private final RoutineService routineService;

    @GetMapping
    public ResponseEntity<List<RoutineResponse>> listRoutines(@AuthenticationPrincipal Long userId) {
        return ResponseEntity.ok(routineService.listUserRoutines(userId));
    }

    @PostMapping
    public ResponseEntity<RoutineResponse> createRoutine(
            @AuthenticationPrincipal Long userId,
            @Valid @RequestBody RoutineRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(routineService.createRoutine(userId, request));
    }

    @PutMapping("/{id}")
    public ResponseEntity<RoutineResponse> updateRoutine(
            @AuthenticationPrincipal Long userId,
            @PathVariable Long id,
            @Valid @RequestBody RoutineRequest request) {
        return ResponseEntity.ok(routineService.updateRoutine(userId, id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteRoutine(
            @AuthenticationPrincipal Long userId,
            @PathVariable Long id) {
        routineService.deleteRoutine(userId, id);
        return ResponseEntity.noContent().build();
    }
}
