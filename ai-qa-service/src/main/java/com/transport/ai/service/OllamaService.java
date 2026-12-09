package com.transport.ai.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.util.List;
import java.util.Map;

@Service
public class OllamaService {

    @Value("${ollama.api.url:http://localhost:11434}")
    private String ollamaUrl;

    @Value("${ollama.model:qwen2.5:3b}")
    private String model;

    private final RestClient restClient;

    public OllamaService() {
        this.restClient = RestClient.builder().build();
    }

    public String generateAnswer(String question, String databaseContext) {

        String systemPrompt = """
                You are an AI assistant for a Transport Management System.

                Answer questions using ONLY the database information provided below.

                Never invent vehicle, driver, route, trip, or booking records.
                If the information is unavailable, clearly say that the database
                does not contain enough information to answer.

                Give clear, simple, professional answers.

                DATABASE INFORMATION:
                """ + databaseContext;

        Map<String, Object> request = Map.of(
                "model", model,
                "stream", false,
                "messages", List.of(
                        Map.of("role", "system", "content", systemPrompt),
                        Map.of("role", "user", "content", question)
                )
        );

        Map<?, ?> response = restClient.post()
                .uri(ollamaUrl + "/api/chat")
                .contentType(MediaType.APPLICATION_JSON)
                .body(request)
                .retrieve()
                .body(Map.class);

        if (response == null || !(response.get("message") instanceof Map<?, ?> message)) {
            throw new IllegalStateException("Ollama returned an empty response.");
        }

        Object content = message.get("content");

        return content == null
                ? "Ollama did not return an answer."
                : content.toString();
    }
}

