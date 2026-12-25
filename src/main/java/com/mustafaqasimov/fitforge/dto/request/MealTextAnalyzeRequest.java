package com.mustafaqasimov.fitforge.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class MealTextAnalyzeRequest {

    @NotBlank(message = "description is required")
    @Size(max = 400, message = "description must be at most 400 characters")
    private String description;

    @Size(max = 10, message = "language must be at most 10 characters")
    private String language = "az";
}
