package com.mustafaqasimov.fitforge.dto.request;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class StartWorkoutSessionRequest {
    private Long routineId;
    private String routineName;
}
