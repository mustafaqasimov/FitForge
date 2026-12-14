package com.mustafaqasimov.fitforge.dto.response;

import java.time.Duration;

public record AuthResult(AuthResponse response, String refreshToken, Duration refreshTokenTtl) {
}
