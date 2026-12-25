package com.mustafaqasimov.fitforge.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class FoodPhotoAnalyzeRequest {

    @NotBlank(message = "imageBase64 is required")
    private String imageBase64;

    @NotBlank(message = "mimeType is required")
    private String mimeType;

    @Size(max = 10, message = "language must be at most 10 characters")
    private String language = "az";

    @Size(max = 250, message = "notes must be at most 250 characters")
    private String notes;
}
