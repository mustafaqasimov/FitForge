package com.mustafaqasimov.fitforge.dto.request;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;

@Getter
@Setter
@NoArgsConstructor
public class BodyWeightRequest {

    @NotNull(message = "weightKg is required")
    @DecimalMin(value = "0.1", message = "weightKg must be > 0")
    private Double weightKg;

    private Instant recordedAt;
}
