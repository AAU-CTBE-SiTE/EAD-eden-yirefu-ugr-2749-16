package com.intelliassist.ai.dto;

import java.time.Instant;

public record AiResponse(
        boolean success,
        String task,
        String model,
        String response,
        Instant timestamp
) {
    public static AiResponse of(String task, String model, String response) {
        return new AiResponse(true, task, model, response, Instant.now());
    }
}
