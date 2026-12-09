package com.mustafaqasimov.fitforge.service;

import com.mustafaqasimov.fitforge.dto.request.UpdateUserProfileRequest;
import com.mustafaqasimov.fitforge.dto.response.UserProfileResponse;
import com.mustafaqasimov.fitforge.entity.entities.User;
import com.mustafaqasimov.fitforge.enums.ActiveStatus;
import com.mustafaqasimov.fitforge.exception.error.ResourceNotFoundException;
import com.mustafaqasimov.fitforge.repository.UserRepository;
import com.mustafaqasimov.fitforge.service.interfaces.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;

    @Override
    @Transactional(readOnly = true)
    public UserProfileResponse getCurrentUser(Long userId) {
        User user = getActiveUser(userId);
        return toProfileResponse(user);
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

        return toProfileResponse(userRepository.save(user));
    }

    public User getActiveUser(Long userId) {
        return userRepository.findByIdAndActiveStatus(userId, ActiveStatus.ACTIVE)
                .orElseThrow(() -> new ResourceNotFoundException("User not found."));
    }

    private UserProfileResponse toProfileResponse(User user) {
        return UserProfileResponse.builder()
                .id(user.getId())
                .name(user.getUserName())
                .email(user.getEmail())
                .streakDays(user.getStreakDays())
                .level(user.getLevel())
                .activePlan(user.getActivePlan())
                .workoutsTarget(user.getWorkoutsTarget())
                .dailyTargets(UserProfileResponse.DailyTargets.builder()
                        .calories(user.getTargetCalories())
                        .proteinG(user.getTargetProteinG())
                        .carbsG(user.getTargetCarbsG())
                        .fatsG(user.getTargetFatsG())
                        .waterMl(user.getTargetWaterMl())
                        .build())
                .build();
    }
}
