package com.mustafaqasimov.fitforge.dto.request;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
public class WaterLogRequest {
    private LocalDate date;
    private Integer deltaMl = 0;
    private Boolean reset = false;
}
