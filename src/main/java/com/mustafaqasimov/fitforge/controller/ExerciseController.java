package com.mustafaqasimov.fitforge.controller;

import com.mustafaqasimov.fitforge.dto.response.ExerciseListResponse;
import com.mustafaqasimov.fitforge.service.interfaces.RoutineService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/exercises")
@RequiredArgsConstructor
public class ExerciseController {

    private final RoutineService routineService;

    @GetMapping
    public ResponseEntity<ExerciseListResponse> getExercises(
            @RequestParam(required = false) String muscle,
            @RequestParam(required = false) String equipment,
            @RequestParam(required = false) String q) {
        return ResponseEntity.ok(routineService.searchExercises(muscle, equipment, q));
    }
}
