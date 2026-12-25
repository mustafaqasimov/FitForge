package com.mustafaqasimov.fitforge.dto.request;

import jakarta.validation.constraints.Min;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class UpdateSetRequest {

    @Min(value = 0, message = "weightKg must be >= 0")
    private Double weightKg;

    @Min(value = 0, message = "reps must be >= 0")
    private Integer reps;

    private Boolean completed;
}
