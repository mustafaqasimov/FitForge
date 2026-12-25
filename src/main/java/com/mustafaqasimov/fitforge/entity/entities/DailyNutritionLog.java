package com.mustafaqasimov.fitforge.entity.entities;

import com.mustafaqasimov.fitforge.entity.base.BaseEntity;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.FieldDefaults;
import lombok.experimental.SuperBuilder;

import java.time.LocalDate;

@Entity
@Table(name = "daily_nutrition_logs")
@SuperBuilder
@Getter
@Setter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@FieldDefaults(level = AccessLevel.PRIVATE)
public class DailyNutritionLog extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    User user;

    @Column(name = "log_date", nullable = false)
    LocalDate logDate;

    @Builder.Default
    @Column(name = "protein_g", nullable = false)
    Integer proteinG = 0;

    @Builder.Default
    @Column(name = "carbs_g", nullable = false)
    Integer carbsG = 0;

    @Builder.Default
    @Column(name = "fats_g", nullable = false)
    Integer fatsG = 0;

    @Builder.Default
    @Column(name = "water_ml", nullable = false)
    Integer waterMl = 0;
}
