package com.intelliassist.ai.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record GenerateRequest(
        @NotBlank(message = "Prompt must not be blank")
        @Size(max = 10000, message = "Prompt must not exceed 10000 characters")
        String prompt,

        @Size(max = 50, message = "Language must not exceed 50 characters")
        String language
) {
}
