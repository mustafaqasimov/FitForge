package com.mustafaqasimov.fitforge.dto.request;

import jakarta.validation.constraints.Min;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class AddSetRequest {

    @Min(value = 0, message = "weightKg must be >= 0")
    private Double weightKg = 0.0;

    @Min(value = 0, message = "reps must be >= 0")
    private Integer reps = 0;

    private Boolean completed = false;
}
