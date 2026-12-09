package com.mustafaqasimov.fitforge.service;

import com.mustafaqasimov.fitforge.dto.response.DashboardSummaryResponse;
import com.mustafaqasimov.fitforge.dto.response.PersonalRecordResponse;
import com.mustafaqasimov.fitforge.dto.response.WeeklyActivityResponse;
import com.mustafaqasimov.fitforge.entity.entities.BodyWeightLog;
import com.mustafaqasimov.fitforge.entity.entities.Routine;
import com.mustafaqasimov.fitforge.entity.entities.User;
import com.mustafaqasimov.fitforge.entity.entities.WorkoutSession;
import com.mustafaqasimov.fitforge.enums.ActiveStatus;
import com.mustafaqasimov.fitforge.enums.SessionStatus;
import com.mustafaqasimov.fitforge.exception.error.ResourceNotFoundException;
import com.mustafaqasimov.fitforge.repository.BodyWeightLogRepository;
import com.mustafaqasimov.fitforge.repository.PersonalRecordRepository;
import com.mustafaqasimov.fitforge.repository.RoutineRepository;
import com.mustafaqasimov.fitforge.repository.UserRepository;
import com.mustafaqasimov.fitforge.repository.WorkoutSessionRepository;
import com.mustafaqasimov.fitforge.service.interfaces.DashboardService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.*;
import java.time.format.TextStyle;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class DashboardServiceImpl implements DashboardService {

    private final UserRepository userRepository;
    private final WorkoutSessionRepository sessionRepository;
    private final RoutineRepository routineRepository;
    private final BodyWeightLogRepository bodyWeightLogRepository;
    private final PersonalRecordRepository personalRecordRepository;

    @Override
    @Transactional(readOnly = true)
    public DashboardSummaryResponse getSummary(Long userId) {
        User user = userRepository.findByIdAndActiveStatus(userId, ActiveStatus.ACTIVE)
                .orElseThrow(() -> new ResourceNotFoundException("User not found."));

        LocalDate today = LocalDate.now(ZoneOffset.UTC);
        LocalDate weekStart = today.with(DayOfWeek.MONDAY);
        Instant currentWeekStart = weekStart.atStartOfDay(ZoneOffset.UTC).toInstant();
        Instant currentWeekEnd = weekStart.plusDays(7).atStartOfDay(ZoneOffset.UTC).toInstant();

        Instant prevWeekStart = weekStart.minusWeeks(1).atStartOfDay(ZoneOffset.UTC).toInstant();

        List<WorkoutSession> currentSessions = sessionRepository
                .findByUserIdAndStatusAndActiveStatusAndStartedAtBetweenOrderByStartedAtAsc(
                        userId, SessionStatus.COMPLETED, ActiveStatus.ACTIVE, currentWeekStart, currentWeekEnd);

        List<WorkoutSession> prevSessions = sessionRepository
                .findByUserIdAndStatusAndActiveStatusAndStartedAtBetweenOrderByStartedAtAsc(
                        userId, SessionStatus.COMPLETED, ActiveStatus.ACTIVE, prevWeekStart, currentWeekStart);

        double weeklyVolume = currentSessions.stream()
                .mapToDouble(s -> s.getTotalVolumeKg() != null ? s.getTotalVolumeKg() : 0.0)
                .sum();
        double prevVolume = prevSessions.stream()
                .mapToDouble(s -> s.getTotalVolumeKg() != null ? s.getTotalVolumeKg() : 0.0)
                .sum();

        double deltaPct = prevVolume > 0.0
                ? Math.round(((weeklyVolume - prevVolume) / prevVolume) * 1000.0) / 10.0
                : 0.0;

        long totalDurationMinutes = currentSessions.stream()
                .mapToLong(this::sessionDurationMinutes)
                .sum();
        int activeCalories = (int) Math.round(totalDurationMinutes * 7.5);

        List<BodyWeightLog> weightLogs6w = bodyWeightLogRepository
                .findByUserIdAndRecordedAtAfterOrderByRecordedAtAsc(
                        userId, Instant.now().minus(42, ChronoUnit.DAYS));

        double currentWeight = 0.0;
        double weightDelta6w = 0.0;
        if (!weightLogs6w.isEmpty()) {
            currentWeight = weightLogs6w.get(weightLogs6w.size() - 1).getWeightKg();
            if (weightLogs6w.size() >= 2) {
                double firstWeight = weightLogs6w.get(0).getWeightKg();
                weightDelta6w = Math.round((currentWeight - firstWeight) * 10.0) / 10.0;
            }
        } else {
            List<BodyWeightLog> allLogs = bodyWeightLogRepository.findByUserIdOrderByRecordedAtDesc(userId);
            if (!allLogs.isEmpty()) {
                currentWeight = allLogs.get(0).getWeightKg();
            }
        }

        DashboardSummaryResponse.Kpis kpis = DashboardSummaryResponse.Kpis.builder()
                .weeklyVolumeKg(weeklyVolume)
                .weeklyVolumeDeltaPct(deltaPct)
                .workoutsCompleted(currentSessions.size())
                .workoutsTarget(user.getWorkoutsTarget() != null ? user.getWorkoutsTarget() : 5)
                .activeCaloriesKcal(activeCalories)
                .currentBodyWeightKg(currentWeight)
                .weightDelta6wKg(weightDelta6w)
                .build();

        DashboardSummaryResponse.TodayRoutine todayRoutine = routineRepository
                .findByUserIdAndActiveStatusOrderByCreatedAtDesc(userId, ActiveStatus.ACTIVE)
                .stream()
                .findFirst()
                .map(this::toTodayRoutine)
                .orElse(null);

        return DashboardSummaryResponse.builder()
                .kpis(kpis)
                .todayRoutine(todayRoutine)
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public WeeklyActivityResponse getWeeklyActivity(Long userId, int weekOffset) {
        LocalDate weekStart = LocalDate.now(ZoneOffset.UTC)
                .with(DayOfWeek.MONDAY)
                .plusWeeks(weekOffset);
        Instant start = weekStart.atStartOfDay(ZoneOffset.UTC).toInstant();
        Instant end = weekStart.plusDays(7).atStartOfDay(ZoneOffset.UTC).toInstant();

        List<WorkoutSession> sessions = sessionRepository
                .findByUserIdAndStatusAndActiveStatusAndStartedAtBetweenOrderByStartedAtAsc(
                        userId, SessionStatus.COMPLETED, ActiveStatus.ACTIVE, start, end);

        Map<LocalDate, List<WorkoutSession>> byDate = sessions.stream()
                .collect(Collectors.groupingBy(s -> s.getStartedAt().atZone(ZoneOffset.UTC).toLocalDate()));

        List<WeeklyActivityResponse.DayActivity> days = new ArrayList<>(7);
        for (int i = 0; i < 7; i++) {
            LocalDate date = weekStart.plusDays(i);
            String dayLabel = date.getDayOfWeek().getDisplayName(TextStyle.SHORT, Locale.ENGLISH);
            List<WorkoutSession> daySessions = byDate.getOrDefault(date, List.of());

            if (daySessions.isEmpty()) {
                days.add(WeeklyActivityResponse.DayActivity.builder()
                        .day(dayLabel)
                        .volumeKg(0.0)
                        .durationMinutes(0L)
                        .focus("Rest / Active Recovery")
                        .completed(false)
                        .build());
            } else {
                double volume = daySessions.stream()
                        .mapToDouble(s -> s.getTotalVolumeKg() != null ? s.getTotalVolumeKg() : 0.0)
                        .sum();
                long duration = daySessions.stream()
                        .mapToLong(this::sessionDurationMinutes)
                        .sum();
                String focus = daySessions.get(0).getRoutineName();
                days.add(WeeklyActivityResponse.DayActivity.builder()
                        .day(dayLabel)
                        .volumeKg(volume)
                        .durationMinutes(duration)
                        .focus(focus)
                        .completed(true)
                        .build());
            }
        }

        return WeeklyActivityResponse.builder()
                .weekStart(weekStart)
                .days(days)
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public List<PersonalRecordResponse> getPersonalRecords(Long userId) {
        return personalRecordRepository.findByUserIdOrderByAchievedAtDesc(userId).stream()
                .map(pr -> PersonalRecordResponse.builder()
                        .id(pr.getId())
                        .exerciseId(pr.getExercise().getId())
                        .exerciseName(pr.getExercise().getName())
                        .muscleGroup(pr.getExercise().getMuscleGroup())
                        .weightKg(pr.getWeightKg())
                        .reps(pr.getReps())
                        .achievedAt(pr.getAchievedAt())
                        .build())
                .toList();
    }

    private long sessionDurationMinutes(WorkoutSession session) {
        if (session.getStartedAt() == null || session.getEndedAt() == null) {
            return 0L;
        }
        return Math.max(0L, Duration.between(session.getStartedAt(), session.getEndedAt()).toMinutes());
    }

    private DashboardSummaryResponse.TodayRoutine toTodayRoutine(Routine routine) {
        List<DashboardSummaryResponse.RoutineExerciseSummary> exercises = routine.getExercises().stream()
                .map(re -> DashboardSummaryResponse.RoutineExerciseSummary.builder()
                        .exerciseId(re.getExercise().getId())
                        .name(re.getExercise().getName())
                        .sets(re.getTargetSets() + " × " + re.getTargetReps())
                        .target(re.getTargetWeightKg() + " kg")
                        .build())
                .toList();

        String subtitle = routine.getSubtitle() != null && !routine.getSubtitle().isBlank()
                ? routine.getSubtitle()
                : routine.getDifficulty() + " • " + exercises.size() + " Exercises • ~" + routine.getEstimatedDurationMin() + " min";

        return DashboardSummaryResponse.TodayRoutine.builder()
                .id(routine.getId())
                .title(routine.getName())
                .subtitle(subtitle)
                .exercises(exercises)
                .build();
    }
}
