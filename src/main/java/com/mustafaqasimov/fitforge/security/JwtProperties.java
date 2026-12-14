package com.mustafaqasimov.fitforge.security;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

import java.time.Duration;

@Getter
@Setter
@Validated
@ConfigurationProperties(prefix = "app.security.jwt")
@FieldDefaults(level = lombok.AccessLevel.PRIVATE)
public class JwtProperties {

    @NotBlank(message = "Secret cannot be blank")
    @Size(min = 32, message = "Secret must be at least 32 characters long")
    String secret;

    String keyId = "v1";

    String previousSecret;

    String previousKeyId;

    @NotNull(message = "Access token TTL cannot be null")
    Duration accessTokenTtl;

    @NotNull(message = "Refresh token TTL cannot be null")
    Duration refreshTokenTtl;
}
