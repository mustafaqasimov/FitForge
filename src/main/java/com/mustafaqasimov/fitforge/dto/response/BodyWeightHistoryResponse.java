package com.mustafaqasimov.fitforge.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

import java.time.Instant;
import java.util.List;

@Getter
@Builder
@AllArgsConstructor
public class BodyWeightHistoryResponse {

    private final int weeks;
    private final List<BodyWeightEntry> entries;

    @Getter
    @Builder
    @AllArgsConstructor
    public static class BodyWeightEntry {
        private final Long id;
        private final Double weightKg;
        private final Instant recordedAt;
    }
}
