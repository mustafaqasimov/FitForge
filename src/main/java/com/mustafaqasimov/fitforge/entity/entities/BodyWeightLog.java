package com.mustafaqasimov.fitforge.entity.entities;

import com.mustafaqasimov.fitforge.entity.base.BaseEntity;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.FieldDefaults;
import lombok.experimental.SuperBuilder;

import java.time.Instant;

@Entity
@Table(name = "body_weight_logs")
@SuperBuilder
@Getter
@Setter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@FieldDefaults(level = AccessLevel.PRIVATE)
public class BodyWeightLog extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    User user;

    @Column(name = "weight_kg", nullable = false)
    Double weightKg;

    @Builder.Default
    @Column(name = "recorded_at", nullable = false)
    Instant recordedAt = Instant.now();
}
