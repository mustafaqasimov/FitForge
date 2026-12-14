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
import com.mustafaqasimov.fitforge.mapper.RoutineMapper;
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
    private final RoutineMapper routineMapper;

    @Override
    @Transactional(readOnly = true)
    public ExerciseListResponse searchExercises(String muscle, String equipment, String q) {
        String normMuscle = normalizeFilter(muscle);
        String normEquipment = normalizeFilter(equipment);
        String normQuery = normalizeFilter(q);

        List<ExerciseListResponse.ExerciseItem> items = exerciseRepository
                .findByActiveStatusOrderByNameAsc(ActiveStatus.ACTIVE)
                .stream()
                .filter(ex -> normMuscle == null || ex.getMuscleGroup().equalsIgnoreCase(normMuscle))
                .filter(ex -> normEquipment == null || ex.getEquipment().equalsIgnoreCase(normEquipment))
                .filter(ex -> normQuery == null || ex.getName().toLowerCase().contains(normQuery.toLowerCase()))
                .map(routineMapper::toExerciseItem)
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
                .map(routineMapper::toRoutineResponse)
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
        return routineMapper.toRoutineResponse(routineRepository.save(routine));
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

        return routineMapper.toRoutineResponse(routineRepository.save(routine));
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
}
