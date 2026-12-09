package com.mustafaqasimov.fitforge.service;

import com.mustafaqasimov.fitforge.dto.request.BodyWeightRequest;
import com.mustafaqasimov.fitforge.dto.request.MacroLogRequest;
import com.mustafaqasimov.fitforge.dto.request.WaterLogRequest;
import com.mustafaqasimov.fitforge.dto.response.BodyWeightHistoryResponse;
import com.mustafaqasimov.fitforge.dto.response.DailyNutritionResponse;
import com.mustafaqasimov.fitforge.dto.response.UserProfileResponse;
import com.mustafaqasimov.fitforge.dto.response.WaterResponse;
import com.mustafaqasimov.fitforge.entity.entities.BodyWeightLog;
import com.mustafaqasimov.fitforge.entity.entities.DailyNutritionLog;
import com.mustafaqasimov.fitforge.entity.entities.User;
import com.mustafaqasimov.fitforge.enums.ActiveStatus;
import com.mustafaqasimov.fitforge.exception.error.ResourceNotFoundException;
import com.mustafaqasimov.fitforge.repository.BodyWeightLogRepository;
import com.mustafaqasimov.fitforge.repository.DailyNutritionLogRepository;
import com.mustafaqasimov.fitforge.repository.UserRepository;
import com.mustafaqasimov.fitforge.service.interfaces.NutritionAndBodyService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Service
@RequiredArgsConstructor
public class NutritionAndBodyServiceImpl implements NutritionAndBodyService {

    private final DailyNutritionLogRepository nutritionRepository;
    private final BodyWeightLogRepository bodyWeightRepository;
    private final UserRepository userRepository;

    @Override
    @Transactional(readOnly = true)
    public DailyNutritionResponse getDailyNutrition(Long userId, LocalDate date) {
        User user = getActiveUser(userId);
        LocalDate targetDate = date != null ? date : LocalDate.now(ZoneOffset.UTC);

        DailyNutritionLog log = nutritionRepository.findByUserIdAndLogDate(userId, targetDate)
                .orElse(DailyNutritionLog.builder()
                        .user(user)
                        .logDate(targetDate)
                        .proteinG(0)
                        .carbsG(0)
                        .fatsG(0)
                        .waterMl(0)
                        .activeStatus(ActiveStatus.ACTIVE)
                        .build());

        return toNutritionResponse(user, log);
    }

    @Override
    @Transactional
    public DailyNutritionResponse logMacros(Long userId, MacroLogRequest request) {
        User user = getActiveUser(userId);
        LocalDate targetDate = request.getDate() != null ? request.getDate() : LocalDate.now(ZoneOffset.UTC);

        DailyNutritionLog log = getOrCreateNutritionLog(user, targetDate);
        log.setProteinG(log.getProteinG() + (request.getProteinG() != null ? request.getProteinG() : 0));
        log.setCarbsG(log.getCarbsG() + (request.getCarbsG() != null ? request.getCarbsG() : 0));
        log.setFatsG(log.getFatsG() + (request.getFatsG() != null ? request.getFatsG() : 0));

        return toNutritionResponse(user, nutritionRepository.save(log));
    }

    @Override
    @Transactional
    public WaterResponse updateWater(Long userId, WaterLogRequest request) {
        User user = getActiveUser(userId);
        LocalDate targetDate = request.getDate() != null ? request.getDate() : LocalDate.now(ZoneOffset.UTC);

        DailyNutritionLog log = getOrCreateNutritionLog(user, targetDate);
        if (Boolean.TRUE.equals(request.getReset())) {
            log.setWaterMl(0);
        } else {
            int delta = request.getDeltaMl() != null ? request.getDeltaMl() : 0;
            log.setWaterMl(Math.max(0, log.getWaterMl() + delta));
        }

        DailyNutritionLog saved = nutritionRepository.save(log);
        return WaterResponse.builder()
                .date(saved.getLogDate())
                .waterMl(saved.getWaterMl())
                .waterTargetMl(user.getTargetWaterMl())
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public BodyWeightHistoryResponse getWeightHistory(Long userId, int weeks) {
        int clampedWeeks = Math.max(1, Math.min(weeks, 52));
        Instant after = Instant.now().minus(clampedWeeks * 7L, ChronoUnit.DAYS);

        List<BodyWeightHistoryResponse.BodyWeightEntry> entries = bodyWeightRepository
                .findByUserIdAndRecordedAtAfterOrderByRecordedAtAsc(userId, after)
                .stream()
                .map(w -> BodyWeightHistoryResponse.BodyWeightEntry.builder()
                        .id(w.getId())
                        .weightKg(w.getWeightKg())
                        .recordedAt(w.getRecordedAt())
                        .build())
                .toList();

        return BodyWeightHistoryResponse.builder()
                .weeks(clampedWeeks)
                .entries(entries)
                .build();
    }

    @Override
    @Transactional
    public BodyWeightHistoryResponse.BodyWeightEntry logWeight(Long userId, BodyWeightRequest request) {
        User user = getActiveUser(userId);
        BodyWeightLog saved = bodyWeightRepository.save(BodyWeightLog.builder()
                .user(user)
                .weightKg(request.getWeightKg())
                .recordedAt(request.getRecordedAt() != null ? request.getRecordedAt() : Instant.now())
                .activeStatus(ActiveStatus.ACTIVE)
                .build());

        return BodyWeightHistoryResponse.BodyWeightEntry.builder()
                .id(saved.getId())
                .weightKg(saved.getWeightKg())
                .recordedAt(saved.getRecordedAt())
                .build();
    }

    private User getActiveUser(Long userId) {
        return userRepository.findByIdAndActiveStatus(userId, ActiveStatus.ACTIVE)
                .orElseThrow(() -> new ResourceNotFoundException("User not found."));
    }

    private DailyNutritionLog getOrCreateNutritionLog(User user, LocalDate date) {
        return nutritionRepository.findByUserIdAndLogDate(user.getId(), date)
                .orElseGet(() -> DailyNutritionLog.builder()
                        .user(user)
                        .logDate(date)
                        .proteinG(0)
                        .carbsG(0)
                        .fatsG(0)
                        .waterMl(0)
                        .activeStatus(ActiveStatus.ACTIVE)
                        .build());
    }

    private DailyNutritionResponse toNutritionResponse(User user, DailyNutritionLog log) {
        int calories = (log.getProteinG() * 4) + (log.getCarbsG() * 4) + (log.getFatsG() * 9);
        return DailyNutritionResponse.builder()
                .date(log.getLogDate())
                .proteinG(log.getProteinG())
                .carbsG(log.getCarbsG())
                .fatsG(log.getFatsG())
                .calories(calories)
                .waterMl(log.getWaterMl())
                .targets(UserProfileResponse.DailyTargets.builder()
                        .calories(user.getTargetCalories())
                        .proteinG(user.getTargetProteinG())
                        .carbsG(user.getTargetCarbsG())
                        .fatsG(user.getTargetFatsG())
                        .waterMl(user.getTargetWaterMl())
                        .build())
                .build();
    }
}
