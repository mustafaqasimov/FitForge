package com.mustafaqasimov.fitforge.service.interfaces;

import com.mustafaqasimov.fitforge.dto.request.RoutineRequest;
import com.mustafaqasimov.fitforge.dto.response.ExerciseListResponse;
import com.mustafaqasimov.fitforge.dto.response.RoutineResponse;

import java.util.List;

public interface RoutineService {
    ExerciseListResponse searchExercises(String muscle, String equipment, String q);

    List<RoutineResponse> listUserRoutines(Long userId);

    RoutineResponse createRoutine(Long userId, RoutineRequest request);

    RoutineResponse updateRoutine(Long userId, Long routineId, RoutineRequest request);

    void deleteRoutine(Long userId, Long routineId);
}
