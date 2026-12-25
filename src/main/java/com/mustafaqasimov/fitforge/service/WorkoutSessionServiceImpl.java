package com.mustafaqasimov.fitforge.service;

import com.mustafaqasimov.fitforge.dto.request.AddSetRequest;
import com.mustafaqasimov.fitforge.dto.request.StartWorkoutSessionRequest;
import com.mustafaqasimov.fitforge.dto.request.UpdateSetRequest;
import com.mustafaqasimov.fitforge.dto.response.WorkoutCompleteResponse;
import com.mustafaqasimov.fitforge.dto.response.WorkoutSessionResponse;
import com.mustafaqasimov.fitforge.entity.entities.*;
import com.mustafaqasimov.fitforge.enums.ActiveStatus;
import com.mustafaqasimov.fitforge.enums.SessionStatus;
import com.mustafaqasimov.fitforge.exception.error.InvalidOperationException;
import com.mustafaqasimov.fitforge.exception.error.ResourceNotFoundException;
import com.mustafaqasimov.fitforge.exception.error.UnauthorizedException;
import com.mustafaqasimov.fitforge.mapper.WorkoutMapper;
import com.mustafaqasimov.fitforge.repository.*;
import com.mustafaqasimov.fitforge.service.interfaces.WorkoutSessionService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.time.temporal.ChronoUnit;
import java.util.Comparator;
import java.util.List;

@Service
@RequiredArgsConstructor
public class WorkoutSessionServiceImpl implements WorkoutSessionService {

    private final WorkoutSessionRepository sessionRepository;
    private final SessionExerciseRepository sessionExerciseRepository;
    private final WorkoutSetRepository workoutSetRepository;
    private final RoutineRepository routineRepository;
    private final ExerciseRepository exerciseRepository;
    private final PersonalRecordRepository personalRecordRepository;
    private final UserRepository userRepository;
    private final WorkoutMapper workoutMapper;

    @Override
    @Transactional
    public WorkoutSessionResponse startSession(Long userId, StartWorkoutSessionRequest request) {
        User user = userRepository.findByIdAndActiveStatus(userId, ActiveStatus.ACTIVE)
                .orElseThrow(() -> new ResourceNotFoundException("User not found."));

        sessionRepository.findFirstByUserIdAndStatusAndActiveStatusOrderByStartedAtDesc(
                        userId, SessionStatus.IN_PROGRESS, ActiveStatus.ACTIVE)
                .ifPresent(existing -> {
                    throw new InvalidOperationException("An active workout session is already in progress.");
                });

        Routine routine = null;
        String routineName = (request != null && request.getRoutineName() != null && !request.getRoutineName().isBlank())
                ? request.getRoutineName().trim()
                : "Freestyle Workout";

        if (request != null && request.getRoutineId() != null) {
            routine = routineRepository.findByIdAndActiveStatus(request.getRoutineId(), ActiveStatus.ACTIVE)
                    .orElseThrow(() -> new ResourceNotFoundException("Routine not found."));
            if (!routine.getUser().getId().equals(userId)) {
                throw new UnauthorizedException("You do not have permission to start this routine.");
            }
            routineName = routine.getName();
        }

        WorkoutSession session = WorkoutSession.builder()
                .user(user)
                .routine(routine)
                .routineName(routineName)
                .status(SessionStatus.IN_PROGRESS)
                .startedAt(Instant.now())
                .totalVolumeKg(0.0)
                .activeStatus(ActiveStatus.ACTIVE)
                .build();

        if (routine != null) {
            for (RoutineExercise re : routine.getExercises()) {
                SessionExercise se = SessionExercise.builder()
                        .session(session)
                        .exercise(re.getExercise())
                        .orderIndex(re.getOrderIndex())
                        .activeStatus(ActiveStatus.ACTIVE)
                        .build();

                int targetSets = re.getTargetSets() != null ? re.getTargetSets() : 3;
                double targetWeight = re.getTargetWeightKg() != null ? re.getTargetWeightKg() : 0.0;
                for (int s = 1; s <= targetSets; s++) {
                    WorkoutSet set = WorkoutSet.builder()
                            .sessionExercise(se)
                            .setOrder(s)
                            .weightKg(targetWeight)
                            .reps(0)
                            .completed(false)
                            .activeStatus(ActiveStatus.ACTIVE)
                            .build();
                    se.getSets().add(set);
                }
                session.getExercises().add(se);
            }
        }

        return workoutMapper.toSessionResponse(sessionRepository.save(session));
    }

    @Override
    @Transactional(readOnly = true)
    public WorkoutSessionResponse getActiveSession(Long userId) {
        WorkoutSession session = sessionRepository
                .findFirstByUserIdAndStatusAndActiveStatusOrderByStartedAtDesc(
                        userId, SessionStatus.IN_PROGRESS, ActiveStatus.ACTIVE)
                .orElseThrow(() -> new ResourceNotFoundException("No active workout session found."));
        return workoutMapper.toSessionResponse(session);
    }

    @Override
    @Transactional(readOnly = true)
    public List<WorkoutSessionResponse> getSessionHistory(Long userId, int days) {
        int clampedDays = Math.max(1, Math.min(days, 365));
        Instant end = Instant.now().plus(1, ChronoUnit.DAYS);
        Instant start = Instant.now().minus(clampedDays, ChronoUnit.DAYS);
        return sessionRepository
                .findByUserIdAndStatusAndActiveStatusAndStartedAtBetweenOrderByStartedAtAsc(
                        userId, SessionStatus.COMPLETED, ActiveStatus.ACTIVE, start, end)
                .stream()
                .sorted(Comparator.comparing(WorkoutSession::getStartedAt).reversed())
                .map(workoutMapper::toSessionResponse)
                .toList();
    }

    @Override
    @Transactional
    public WorkoutSessionResponse.WorkoutSetDto addSet(Long userId, Long sessionId, Long exerciseId, AddSetRequest request) {
        WorkoutSession session = getOwnedInProgressSession(userId, sessionId);

        SessionExercise sessionExercise = sessionExerciseRepository
                .findBySessionIdAndExerciseId(sessionId, exerciseId)
                .orElseGet(() -> {
                    Exercise exercise = exerciseRepository.findByIdAndActiveStatus(exerciseId, ActiveStatus.ACTIVE)
                            .orElseThrow(() -> new ResourceNotFoundException("Exercise not found."));
                    int nextOrder = session.getExercises().size() + 1;
                    SessionExercise created = SessionExercise.builder()
                            .session(session)
                            .exercise(exercise)
                            .orderIndex(nextOrder)
                            .activeStatus(ActiveStatus.ACTIVE)
                            .build();
                    session.getExercises().add(created);
                    return sessionExerciseRepository.save(created);
                });

        int nextSetOrder = sessionExercise.getSets().stream()
                .mapToInt(WorkoutSet::getSetOrder)
                .max()
                .orElse(0) + 1;

        WorkoutSet newSet = WorkoutSet.builder()
                .sessionExercise(sessionExercise)
                .setOrder(nextSetOrder)
                .weightKg(request != null && request.getWeightKg() != null ? request.getWeightKg() : 0.0)
                .reps(request != null && request.getReps() != null ? request.getReps() : 0)
                .completed(request != null && request.getCompleted() != null ? request.getCompleted() : false)
                .activeStatus(ActiveStatus.ACTIVE)
                .build();

        WorkoutSet saved = workoutSetRepository.save(newSet);
        return workoutMapper.toSetDto(saved);
    }

    @Override
    @Transactional
    public WorkoutSessionResponse.WorkoutSetDto updateSet(Long userId, Long sessionId, Long setId, UpdateSetRequest request) {
        getOwnedInProgressSession(userId, sessionId);

        WorkoutSet set = workoutSetRepository.findByIdAndSessionExerciseSessionId(setId, sessionId)
                .orElseThrow(() -> new ResourceNotFoundException("Workout set not found."));

        if (request.getWeightKg() != null) {
            set.setWeightKg(request.getWeightKg());
        }
        if (request.getReps() != null) {
            set.setReps(request.getReps());
        }
        if (request.getCompleted() != null) {
            set.setCompleted(request.getCompleted());
        }

        return workoutMapper.toSetDto(workoutSetRepository.save(set));
    }

    @Override
    @Transactional
    public void deleteSet(Long userId, Long sessionId, Long setId) {
        getOwnedInProgressSession(userId, sessionId);

        WorkoutSet set = workoutSetRepository.findByIdAndSessionExerciseSessionId(setId, sessionId)
                .orElseThrow(() -> new ResourceNotFoundException("Workout set not found."));

        set.getSessionExercise().getSets().remove(set);
        workoutSetRepository.delete(set);
    }

    @Override
    @Transactional
    public WorkoutCompleteResponse completeSession(Long userId, Long sessionId) {
        WorkoutSession session = getOwnedInProgressSession(userId, sessionId);

        Instant now = Instant.now();
        session.setStatus(SessionStatus.COMPLETED);
        session.setEndedAt(now);

        double totalVolume = 0.0;
        int completedSets = 0;
        int totalSets = 0;
        List<WorkoutCompleteResponse.NewPersonalRecord> newPrs = new ArrayList<>();

        for (SessionExercise se : session.getExercises()) {
            WorkoutSet bestSetForExercise = null;
            for (WorkoutSet set : se.getSets()) {
                totalSets++;
                if (Boolean.TRUE.equals(set.getCompleted())) {
                    completedSets++;
                    double weight = set.getWeightKg() != null ? set.getWeightKg() : 0.0;
                    int reps = set.getReps() != null ? set.getReps() : 0;
                    totalVolume += weight * reps;

                    if (weight > 0 && reps > 0) {
                        if (bestSetForExercise == null || isBetterSet(set, bestSetForExercise)) {
                            bestSetForExercise = set;
                        }
                    }
                }
            }

            if (bestSetForExercise != null) {
                Exercise exercise = se.getExercise();
                PersonalRecord existingPr = personalRecordRepository
                        .findByUserIdAndExerciseId(userId, exercise.getId())
                        .orElse(null);

                boolean isNewPr = existingPr == null
                        || bestSetForExercise.getWeightKg() > existingPr.getWeightKg()
                        || (bestSetForExercise.getWeightKg().equals(existingPr.getWeightKg())
                        && bestSetForExercise.getReps() > existingPr.getReps());

                if (isNewPr) {
                    if (existingPr == null) {
                        existingPr = PersonalRecord.builder()
                                .user(session.getUser())
                                .exercise(exercise)
                                .weightKg(bestSetForExercise.getWeightKg())
                                .reps(bestSetForExercise.getReps())
                                .achievedAt(now)
                                .activeStatus(ActiveStatus.ACTIVE)
                                .build();
                    } else {
                        existingPr.setWeightKg(bestSetForExercise.getWeightKg());
                        existingPr.setReps(bestSetForExercise.getReps());
                        existingPr.setAchievedAt(now);
                    }
                    personalRecordRepository.save(existingPr);
                    newPrs.add(WorkoutCompleteResponse.NewPersonalRecord.builder()
                            .exercise(exercise.getName())
                            .weightKg(bestSetForExercise.getWeightKg())
                            .reps(bestSetForExercise.getReps())
                            .build());
                }
            }
        }

        session.setTotalVolumeKg(totalVolume);
        sessionRepository.save(session);

        User user = session.getUser();
        int updatedStreak = computeUpdatedStreak(user, session.getId(), now);
        user.setStreakDays(updatedStreak);
        userRepository.save(user);

        long durationSeconds = Math.max(0L, Duration.between(session.getStartedAt(), now).getSeconds());

        return WorkoutCompleteResponse.builder()
                .sessionId(session.getId())
                .status("completed")
                .durationSeconds(durationSeconds)
                .totalVolumeKg(totalVolume)
                .completedSets(completedSets)
                .totalSets(totalSets)
                .newPersonalRecords(newPrs)
                .updatedStreakDays(user.getStreakDays())
                .build();
    }

    private int computeUpdatedStreak(User user, Long currentSessionId, Instant now) {
        LocalDate today = now.atZone(ZoneOffset.UTC).toLocalDate();
        int currentStreak = user.getStreakDays() != null ? user.getStreakDays() : 0;

        var previousCompleted = sessionRepository
                .findFirstByUserIdAndStatusAndActiveStatusAndIdNotOrderByEndedAtDesc(
                        user.getId(), SessionStatus.COMPLETED, ActiveStatus.ACTIVE, currentSessionId);

        if (previousCompleted.isEmpty()) {
            return 1;
        }

        Instant prevInstant = previousCompleted.get().getEndedAt() != null
                ? previousCompleted.get().getEndedAt()
                : previousCompleted.get().getStartedAt();
        LocalDate lastWorkoutDate = prevInstant.atZone(ZoneOffset.UTC).toLocalDate();

        if (lastWorkoutDate.equals(today)) {
            return Math.max(1, currentStreak);
        }
        if (lastWorkoutDate.equals(today.minusDays(1))) {
            return currentStreak + 1;
        }
        return 1;
    }

    private boolean isBetterSet(WorkoutSet candidate, WorkoutSet currentBest) {
        if (candidate.getWeightKg() > currentBest.getWeightKg()) {
            return true;
        }
        return candidate.getWeightKg().equals(currentBest.getWeightKg())
                && candidate.getReps() > currentBest.getReps();
    }

    private WorkoutSession getOwnedInProgressSession(Long userId, Long sessionId) {
        WorkoutSession session = sessionRepository.findByIdAndActiveStatus(sessionId, ActiveStatus.ACTIVE)
                .orElseThrow(() -> new ResourceNotFoundException("Workout session not found."));
        if (!session.getUser().getId().equals(userId)) {
            throw new UnauthorizedException("You do not have permission to access this workout session.");
        }
        if (session.getStatus() != SessionStatus.IN_PROGRESS) {
            throw new InvalidOperationException("Workout session is already completed.");
        }
        return session;
    }
}
