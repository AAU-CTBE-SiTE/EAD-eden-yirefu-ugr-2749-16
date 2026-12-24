package com.intelliassist.ai.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CodeRequest(
        @NotBlank(message = "Code must not be blank")
        @Size(max = 20000, message = "Code must not exceed 20000 characters")
        String code,

        @Size(max = 50, message = "Language must not exceed 50 characters")
        String language
) {
}
