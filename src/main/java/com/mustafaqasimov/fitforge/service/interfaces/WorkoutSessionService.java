package com.mustafaqasimov.fitforge.service.interfaces;

import com.mustafaqasimov.fitforge.dto.request.AddSetRequest;
import com.mustafaqasimov.fitforge.dto.request.StartWorkoutSessionRequest;
import com.mustafaqasimov.fitforge.dto.request.UpdateSetRequest;
import com.mustafaqasimov.fitforge.dto.response.WorkoutCompleteResponse;
import com.mustafaqasimov.fitforge.dto.response.WorkoutSessionResponse;

public interface WorkoutSessionService {
    WorkoutSessionResponse startSession(Long userId, StartWorkoutSessionRequest request);

    WorkoutSessionResponse getActiveSession(Long userId);

    WorkoutSessionResponse.WorkoutSetDto addSet(Long userId, Long sessionId, Long exerciseId, AddSetRequest request);

    WorkoutSessionResponse.WorkoutSetDto updateSet(Long userId, Long sessionId, Long setId, UpdateSetRequest request);

    void deleteSet(Long userId, Long sessionId, Long setId);

    WorkoutCompleteResponse completeSession(Long userId, Long sessionId);
}
