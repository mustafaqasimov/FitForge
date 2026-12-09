package com.mustafaqasimov.fitforge.entity.entities;

import com.mustafaqasimov.fitforge.entity.base.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.*;
import lombok.experimental.FieldDefaults;
import lombok.experimental.SuperBuilder;

@Entity
@Table(name = "exercises")
@SuperBuilder
@Getter
@Setter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@FieldDefaults(level = AccessLevel.PRIVATE)
public class Exercise extends BaseEntity {

    @Column(nullable = false, unique = true, length = 64)
    String slug;

    @Column(nullable = false, length = 100)
    String name;

    @Column(name = "muscle_group", nullable = false, length = 50)
    String muscleGroup;

    @Column(nullable = false, length = 50)
    String equipment;

    @Column(nullable = false, length = 30)
    String difficulty;

    @Column(name = "primary_cue", nullable = false, length = 500)
    String primaryCue;
}
