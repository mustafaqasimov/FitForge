package com.mustafaqasimov.fitforge.entity.entities;

import com.mustafaqasimov.fitforge.entity.base.BaseEntity;
import com.mustafaqasimov.fitforge.enums.Role;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.FieldDefaults;
import lombok.experimental.SuperBuilder;

@Entity
@Table(name = "users")
@SuperBuilder
@Getter
@Setter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@FieldDefaults(level = AccessLevel.PRIVATE)
public class User extends BaseEntity {

    @Column(name = "user_name", nullable = false, length = 50)
    String userName;

    @Column(nullable = false)
    String email;

    @Column(name = "password", nullable = false, length = 100)
    String password;

    @Builder.Default
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    Role role = Role.USER;

    @Builder.Default
    @Column(name = "streak_days", nullable = false)
    Integer streakDays = 0;

    @Builder.Default
    @Column(name = "level", nullable = false, length = 50)
    String level = "Beginner";

    @Builder.Default
    @Column(name = "active_plan", nullable = false, length = 100)
    String activePlan = "Hypertrophy Block • Week 1";

    @Builder.Default
    @Column(name = "workouts_target", nullable = false)
    Integer workoutsTarget = 5;

    @Builder.Default
    @Column(name = "target_calories", nullable = false)
    Integer targetCalories = 2500;

    @Builder.Default
    @Column(name = "target_protein_g", nullable = false)
    Integer targetProteinG = 160;

    @Builder.Default
    @Column(name = "target_carbs_g", nullable = false)
    Integer targetCarbsG = 250;

    @Builder.Default
    @Column(name = "target_fats_g", nullable = false)
    Integer targetFatsG = 70;

    @Builder.Default
    @Column(name = "target_water_ml", nullable = false)
    Integer targetWaterMl = 3000;

    @Builder.Default
    @Column(name = "token_version", nullable = false)
    Integer tokenVersion = 0;
}
