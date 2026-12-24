package com.intelliassist.ai.dto;

import java.time.Instant;
import java.util.Map;

public record ErrorResponse(
        boolean success,
        int status,
        String error,
        String message,
        Map<String, String> details,
        Instant timestamp
) {
    public static ErrorResponse of(int status, String error, String message, Map<String, String> details) {
        return new ErrorResponse(false, status, error, message, details, Instant.now());
    }
}
