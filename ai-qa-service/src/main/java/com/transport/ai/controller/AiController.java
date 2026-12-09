package com.transport.ai.controller;

import com.transport.ai.service.OllamaService;
import com.transport.ai.service.TransportDataService;

import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/ai")
public class AiController {

    private final OllamaService ollamaService;
    private final TransportDataService transportDataService;

    public AiController(
            OllamaService ollamaService,
            TransportDataService transportDataService) {

        this.ollamaService = ollamaService;
        this.transportDataService = transportDataService;
    }

    @PostMapping("/ask")
    public Map<String, String> askQuestion(
            @RequestBody Map<String, String> request) {

        String question = request.get("question");

        if (question == null || question.isBlank()) {
            throw new IllegalArgumentException(
                    "Please provide a question."
            );
        }

        String databaseContext =
                transportDataService.getDatabaseContext();

        String answer =
                ollamaService.generateAnswer(
                        question,
                        databaseContext
                );

        return Map.of(
                "question", question,
                "answer", answer
        );
    }
}
