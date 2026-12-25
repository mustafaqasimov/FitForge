package com.mustafaqasimov.fitforge.dto.response;

import com.mustafaqasimov.fitforge.enums.Role;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.experimental.FieldDefaults;

import java.time.Instant;

@Getter
@Builder
@AllArgsConstructor
@FieldDefaults(level = lombok.AccessLevel.PRIVATE)
public class UserResponse {
    Long id;

    String userName;

    String email;

    Role role;

    Instant createdAt;
}
