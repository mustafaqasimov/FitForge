package com.mustafaqasimov.fitforge.service;

import com.mustafaqasimov.fitforge.dto.request.UpdateUserProfileRequest;
import com.mustafaqasimov.fitforge.dto.response.UserDataExportResponse;
import com.mustafaqasimov.fitforge.dto.response.UserProfileResponse;
import com.mustafaqasimov.fitforge.entity.entities.User;
import com.mustafaqasimov.fitforge.enums.ActiveStatus;
import com.mustafaqasimov.fitforge.exception.error.ResourceNotFoundException;
import com.mustafaqasimov.fitforge.mapper.NutritionAndBodyMapper;
import com.mustafaqasimov.fitforge.mapper.RoutineMapper;
import com.mustafaqasimov.fitforge.mapper.UserMapper;
import com.mustafaqasimov.fitforge.mapper.WorkoutMapper;
import com.mustafaqasimov.fitforge.repository.*;
import com.mustafaqasimov.fitforge.service.interfaces.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final RoutineRepository routineRepository;
    private final WorkoutSessionRepository workoutSessionRepository;
    private final PersonalRecordRepository personalRecordRepository;
    private final DailyNutritionLogRepository dailyNutritionLogRepository;
    private final BodyWeightLogRepository bodyWeightLogRepository;
    private final UserMapper userMapper;
    private final RoutineMapper routineMapper;
    private final WorkoutMapper workoutMapper;
    private final NutritionAndBodyMapper nutritionAndBodyMapper;

    @Override
    @Transactional(readOnly = true)
    public UserProfileResponse getCurrentUser(Long userId) {
        User user = getActiveUser(userId);
        return userMapper.toProfileResponse(user);
    }

    @Override
    @Transactional
    public UserProfileResponse updateCurrentUser(Long userId, UpdateUserProfileRequest request) {
        User user = getActiveUser(userId);

        if (request.getName() != null) {
            user.setUserName(request.getName().trim());
        }
        if (request.getLevel() != null) {
            user.setLevel(request.getLevel().trim());
        }
        if (request.getActivePlan() != null) {
            user.setActivePlan(request.getActivePlan().trim());
        }
        if (request.getWorkoutsTarget() != null) {
            user.setWorkoutsTarget(request.getWorkoutsTarget());
        }
        if (request.getDailyTargets() != null) {
            var targets = request.getDailyTargets();
            if (targets.getCalories() != null) {
                user.setTargetCalories(targets.getCalories());
            }
            if (targets.getProteinG() != null) {
                user.setTargetProteinG(targets.getProteinG());
            }
            if (targets.getCarbsG() != null) {
                user.setTargetCarbsG(targets.getCarbsG());
            }
            if (targets.getFatsG() != null) {
                user.setTargetFatsG(targets.getFatsG());
            }
            if (targets.getWaterMl() != null) {
                user.setTargetWaterMl(targets.getWaterMl());
            }
        }

        return userMapper.toProfileResponse(userRepository.save(user));
    }

    @Override
    @Transactional(readOnly = true)
    public UserDataExportResponse exportUserData(Long userId) {
        User user = getActiveUser(userId);
        return UserDataExportResponse.builder()
                .exportedAt(Instant.now())
                .profile(userMapper.toProfileResponse(user))
                .routines(routineRepository
                        .findByUserIdAndActiveStatusOrderByCreatedAtDesc(userId, ActiveStatus.ACTIVE)
                        .stream()
                        .map(routineMapper::toRoutineResponse)
                        .toList())
                .workoutSessions(workoutSessionRepository
                        .findByUserIdAndActiveStatusOrderByStartedAtDesc(userId, ActiveStatus.ACTIVE)
                        .stream()
                        .map(workoutMapper::toSessionResponse)
                        .toList())
                .personalRecords(workoutMapper.toPersonalRecordResponses(
                        personalRecordRepository.findByUserIdOrderByAchievedAtDesc(userId)))
                .nutritionLogs(dailyNutritionLogRepository
                        .findByUserIdOrderByLogDateDesc(userId)
                        .stream()
                        .map(n -> UserDataExportResponse.NutritionEntry.builder()
                                .date(n.getLogDate())
                                .proteinG(n.getProteinG())
                                .carbsG(n.getCarbsG())
                                .fatsG(n.getFatsG())
                                .waterMl(n.getWaterMl())
                                .build())
                        .toList())
                .bodyWeightLogs(nutritionAndBodyMapper.toBodyWeightEntries(
                        bodyWeightLogRepository.findByUserIdOrderByRecordedAtDesc(userId)))
                .build();
    }

    @Override
    @Transactional
    public void deleteCurrentUser(Long userId) {
        User user = getActiveUser(userId);
        refreshTokenRepository.deleteByUserId(userId);
        personalRecordRepository.deleteAll(personalRecordRepository.findByUserIdOrderByAchievedAtDesc(userId));
        dailyNutritionLogRepository.deleteAll(dailyNutritionLogRepository.findByUserIdOrderByLogDateDesc(userId));
        bodyWeightLogRepository.deleteAll(bodyWeightLogRepository.findByUserIdOrderByRecordedAtDesc(userId));
        workoutSessionRepository.deleteAll(
                workoutSessionRepository.findByUserIdAndActiveStatusOrderByStartedAtDesc(userId, ActiveStatus.ACTIVE));
        routineRepository.deleteAll(
                routineRepository.findByUserIdAndActiveStatusOrderByCreatedAtDesc(userId, ActiveStatus.ACTIVE));
        userRepository.delete(user);
    }

    public User getActiveUser(Long userId) {
        return userRepository.findByIdAndActiveStatus(userId, ActiveStatus.ACTIVE)
                .orElseThrow(() -> new ResourceNotFoundException("User not found."));
    }
}
