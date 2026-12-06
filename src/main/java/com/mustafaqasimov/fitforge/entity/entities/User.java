package com.mustafaqasimov.fitforge.entity.entities;

import com.mustafaqasimov.fitforge.entity.base.BaseEntity;
import com.mustafaqasimov.fitforge.enums.Role;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.FieldDefaults;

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

    @Setter
    @Column(name = "password", nullable = false, length = 100)
    String password;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    Role role = Role.USER;
}
