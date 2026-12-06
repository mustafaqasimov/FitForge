package com.mustafaqasimov.fitforge.entity.base;

import com.mustafaqasimov.fitforge.enums.ActiveStatus;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.FieldDefaults;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.Instant;

@SuperBuilder
@MappedSuperclass
@Getter
@NoArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    Long id;

    @Builder.Default
    @Enumerated(EnumType.STRING)
    @Column(name = "active", nullable = false, length = 10)
    ActiveStatus activeStatus = ActiveStatus.ACTIVE;

    @CreationTimestamp
    @Column(name = "created_at")
    Instant createdAt;;

    @UpdateTimestamp
    @Column(name = "updated_at")
    Instant updatedAt;


}
