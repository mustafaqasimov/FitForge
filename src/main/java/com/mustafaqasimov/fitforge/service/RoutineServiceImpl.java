package com.mustafaqasimov.fitforge.service;

import com.mustafaqasimov.fitforge.dto.request.RoutineRequest;
import com.mustafaqasimov.fitforge.dto.response.ExerciseListResponse;
import com.mustafaqasimov.fitforge.dto.response.RoutineResponse;
import com.mustafaqasimov.fitforge.entity.entities.Exercise;
import com.mustafaqasimov.fitforge.entity.entities.Routine;
import com.mustafaqasimov.fitforge.entity.entities.RoutineExercise;
import com.mustafaqasimov.fitforge.entity.entities.User;
import com.mustafaqasimov.fitforge.enums.ActiveStatus;
import com.mustafaqasimov.fitforge.exception.error.ResourceNotFoundException;
import com.mustafaqasimov.fitforge.exception.error.UnauthorizedException;
import com.mustafaqasimov.fitforge.repository.ExerciseRepository;
import com.mustafaqasimov.fitforge.repository.RoutineRepository;
import com.mustafaqasimov.fitforge.repository.UserRepository;
import com.mustafaqasimov.fitforge.service.interfaces.RoutineService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class RoutineServiceImpl implements RoutineService {

    private final ExerciseRepository exerciseRepository;
    private final RoutineRepository routineRepository;
    private final UserRepository userRepository;

    @Override
    @Transactional(readOnly = true)
    public ExerciseListResponse searchExercises(String muscle, String equipment, String q) {
        String normMuscle = normalizeFilter(muscle);
        String normEquipment = normalizeFilter(equipment);
        String normQuery = normalizeFilter(q);

        List<ExerciseListResponse.ExerciseItem> items = exerciseRepository
                .search(ActiveStatus.ACTIVE, normMuscle, normEquipment, normQuery)
                .stream()
                .map(ex -> ExerciseListResponse.ExerciseItem.builder()
                        .id(ex.getId())
                        .slug(ex.getSlug())
                        .name(ex.getName())
                        .muscleGroup(ex.getMuscleGroup())
                        .equipment(ex.getEquipment())
                        .difficulty(ex.getDifficulty())
                        .primaryCue(ex.getPrimaryCue())
                        .build())
                .toList();

        return ExerciseListResponse.builder()
                .items(items)
                .total(items.size())
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public List<RoutineResponse> listUserRoutines(Long userId) {
        return routineRepository.findByUserIdAndActiveStatusOrderByCreatedAtDesc(userId, ActiveStatus.ACTIVE)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Override
    @Transactional
    public RoutineResponse createRoutine(Long userId, RoutineRequest request) {
        User user = userRepository.findByIdAndActiveStatus(userId, ActiveStatus.ACTIVE)
                .orElseThrow(() -> new ResourceNotFoundException("User not found."));

        Routine routine = Routine.builder()
                .user(user)
                .name(request.getName().trim())
                .subtitle(request.getSubtitle())
                .difficulty(request.getDifficulty() != null ? request.getDifficulty().trim() : "Intermediate")
                .estimatedDurationMin(request.getEstimatedDurationMin() != null ? request.getEstimatedDurationMin() : 45)
                .focusTags(request.getFocusTags())
                .activeStatus(ActiveStatus.ACTIVE)
                .build();

        populateExercises(routine, request.getExercises());
        return toResponse(routineRepository.save(routine));
    }

    @Override
    @Transactional
    public RoutineResponse updateRoutine(Long userId, Long routineId, RoutineRequest request) {
        Routine routine = getOwnedRoutine(userId, routineId);

        routine.setName(request.getName().trim());
        routine.setSubtitle(request.getSubtitle());
        if (request.getDifficulty() != null) {
            routine.setDifficulty(request.getDifficulty().trim());
        }
        if (request.getEstimatedDurationMin() != null) {
            routine.setEstimatedDurationMin(request.getEstimatedDurationMin());
        }
        routine.setFocusTags(request.getFocusTags());

        routine.getExercises().clear();
        populateExercises(routine, request.getExercises());

        return toResponse(routineRepository.save(routine));
    }

    @Override
    @Transactional
    public void deleteRoutine(Long userId, Long routineId) {
        Routine routine = getOwnedRoutine(userId, routineId);
        routineRepository.delete(routine);
    }

    private Routine getOwnedRoutine(Long userId, Long routineId) {
        Routine routine = routineRepository.findByIdAndActiveStatus(routineId, ActiveStatus.ACTIVE)
                .orElseThrow(() -> new ResourceNotFoundException("Routine not found."));
        if (!routine.getUser().getId().equals(userId)) {
            throw new UnauthorizedException("You do not have permission to access this routine.");
        }
        return routine;
    }

    private void populateExercises(Routine routine, List<RoutineRequest.RoutineExerciseItem> items) {
        if (items == null) {
            return;
        }
        for (int i = 0; i < items.size(); i++) {
            RoutineRequest.RoutineExerciseItem item = items.get(i);
            Exercise exercise = exerciseRepository.findByIdAndActiveStatus(item.getExerciseId(), ActiveStatus.ACTIVE)
                    .orElseThrow(() -> new ResourceNotFoundException("Exercise not found: " + item.getExerciseId()));

            RoutineExercise re = RoutineExercise.builder()
                    .routine(routine)
                    .exercise(exercise)
                    .orderIndex(i + 1)
                    .targetSets(item.getTargetSets() != null ? item.getTargetSets() : 3)
                    .targetReps(item.getTargetReps() != null ? item.getTargetReps() : "8-12")
                    .targetWeightKg(item.getTargetWeightKg() != null ? item.getTargetWeightKg() : 0.0)
                    .activeStatus(ActiveStatus.ACTIVE)
                    .build();
            routine.getExercises().add(re);
        }
    }

    private String normalizeFilter(String value) {
        return (value == null || value.isBlank()) ? null : value.trim();
    }

    private RoutineResponse toResponse(Routine routine) {
        List<RoutineResponse.RoutineExerciseDetail> exerciseDetails = routine.getExercises().stream()
                .map(re -> RoutineResponse.RoutineExerciseDetail.builder()
                        .id(re.getId())
                        .exerciseId(re.getExercise().getId())
                        .exerciseSlug(re.getExercise().getSlug())
                        .exerciseName(re.getExercise().getName())
                        .muscleGroup(re.getExercise().getMuscleGroup())
                        .equipment(re.getExercise().getEquipment())
                        .orderIndex(re.getOrderIndex())
                        .targetSets(re.getTargetSets())
                        .targetReps(re.getTargetReps())
                        .targetWeightKg(re.getTargetWeightKg())
                        .build())
                .toList();

        return RoutineResponse.builder()
                .id(routine.getId())
                .name(routine.getName())
                .subtitle(routine.getSubtitle())
                .difficulty(routine.getDifficulty())
                .estimatedDurationMin(routine.getEstimatedDurationMin())
                .focusTags(routine.getFocusTags())
                .createdAt(routine.getCreatedAt())
                .exercises(exerciseDetails)
                .build();
    }
}
