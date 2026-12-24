package com.intelliassist.ai.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record DebugRequest(
        @NotBlank(message = "Code must not be blank")
        @Size(max = 20000, message = "Code must not exceed 20000 characters")
        String code,

        @Size(max = 5000, message = "Error message must not exceed 5000 characters")
        String errorMessage,

        @Size(max = 50, message = "Language must not exceed 50 characters")
        String language
) {
}
