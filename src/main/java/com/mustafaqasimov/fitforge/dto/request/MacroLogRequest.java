package com.mustafaqasimov.fitforge.dto.request;

import jakarta.validation.constraints.Min;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
public class MacroLogRequest {

    private LocalDate date;

    @Min(value = 0, message = "proteinG must be >= 0")
    private Integer proteinG = 0;

    @Min(value = 0, message = "carbsG must be >= 0")
    private Integer carbsG = 0;

    @Min(value = 0, message = "fatsG must be >= 0")
    private Integer fatsG = 0;
}
