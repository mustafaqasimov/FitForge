package com.mustafaqasimov.fitforge.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDate;

@Getter
@Builder
@AllArgsConstructor
public class WaterResponse {
    private final LocalDate date;
    private final int waterMl;
    private final int waterTargetMl;
}
