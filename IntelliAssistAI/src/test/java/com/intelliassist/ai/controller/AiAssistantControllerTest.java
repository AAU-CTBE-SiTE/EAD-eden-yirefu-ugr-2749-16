package com.intelliassist.ai.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.intelliassist.ai.dto.AiResponse;
import com.intelliassist.ai.dto.ChatRequest;
import com.intelliassist.ai.dto.CodeRequest;
import com.intelliassist.ai.dto.DebugRequest;
import com.intelliassist.ai.dto.GenerateRequest;
import com.intelliassist.ai.exception.AiServiceException;
import com.intelliassist.ai.service.AiAssistantService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.client.ResourceAccessException;

import java.time.Instant;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(AiAssistantController.class)
class AiAssistantControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private AiAssistantService aiAssistantService;

    @Test
    void chatEndpointReturnsOkResponse() throws Exception {
        AiResponse expected = new AiResponse(
                true,
                "chat",
                "qwen2.5:3b",
                "Use constructor injection.",
                Instant.now()
        );

        when(aiAssistantService.chat(any(ChatRequest.class))).thenReturn(expected);

        mockMvc.perform(post("/api/ai/chat")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                new ChatRequest("How should I inject beans in Spring?")
                        )))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.task").value("chat"))
                .andExpect(jsonPath("$.model").value("qwen2.5:3b"))
                .andExpect(jsonPath("$.response").value("Use constructor injection."));
    }

    @Test
    void explainEndpointReturnsOkResponse() throws Exception {
        AiResponse expected = new AiResponse(
                true,
                "explain",
                "qwen2.5:3b",
                "This prints Hello.",
                Instant.now()
        );

        when(aiAssistantService.explainCode(any(CodeRequest.class))).thenReturn(expected);

        mockMvc.perform(post("/api/ai/explain")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                new CodeRequest("System.out.println(\"Hello\");", "Java")
                        )))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.task").value("explain"))
                .andExpect(jsonPath("$.response").value("This prints Hello."));
    }

    @Test
    void debugEndpointReturnsOkResponse() throws Exception {
        AiResponse expected = new AiResponse(
                true,
                "debug",
                "qwen2.5:3b",
                "Add a null check.",
                Instant.now()
        );

        when(aiAssistantService.debugCode(any(DebugRequest.class))).thenReturn(expected);

        DebugRequest request = new DebugRequest(
                "s.trim()",
                "NullPointerException",
                "Java"
        );

        mockMvc.perform(post("/api/ai/debug")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.task").value("debug"))
                .andExpect(jsonPath("$.response").value("Add a null check."));
    }

    @Test
    void generateEndpointReturnsOkResponse() throws Exception {
        AiResponse expected = new AiResponse(
                true,
                "generate",
                "qwen2.5:3b",
                "int square(int n) { return n * n; }",
                Instant.now()
        );

        when(aiAssistantService.generateCode(any(GenerateRequest.class))).thenReturn(expected);

        GenerateRequest request = new GenerateRequest(
                "Create a function to square a number",
                "Java"
        );

        mockMvc.perform(post("/api/ai/generate")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.task").value("generate"))
                .andExpect(jsonPath("$.response").value("int square(int n) { return n * n; }"));
    }

    @Test
    void reviewEndpointReturnsOkResponse() throws Exception {
        AiResponse expected = new AiResponse(
                true,
                "review",
                "qwen2.5:3b",
                "Consider renaming x to count.",
                Instant.now()
        );

        when(aiAssistantService.reviewCode(any(CodeRequest.class))).thenReturn(expected);

        mockMvc.perform(post("/api/ai/review")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                new CodeRequest("int x = 10;", "Java")
                        )))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.task").value("review"))
                .andExpect(jsonPath("$.response").value("Consider renaming x to count."));
    }

    @Test
    void chatEndpointRejectsBlankQuestion() throws Exception {
        mockMvc.perform(post("/api/ai/chat")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new ChatRequest("   "))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").value("Validation Failed"))
                .andExpect(jsonPath("$.details.question").value("Question must not be blank"));
    }

    @Test
    void explainEndpointRejectsBlankCode() throws Exception {
        mockMvc.perform(post("/api/ai/explain")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new CodeRequest("", "Java"))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.details.code").value("Code must not be blank"));
    }

    @Test
    void debugEndpointRejectsMissingCode() throws Exception {
        mockMvc.perform(post("/api/ai/debug")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"errorMessage\":\"NullPointerException\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.details.code").value("Code must not be blank"));
    }

    @Test
    void generateEndpointRejectsBlankPrompt() throws Exception {
        mockMvc.perform(post("/api/ai/generate")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new GenerateRequest("", "Python"))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.details.prompt").value("Prompt must not be blank"));
    }

    @Test
    void reviewEndpointRejectsMalformedJson() throws Exception {
        String malformedJson = "{invalid-json";

        mockMvc.perform(post("/api/ai/review")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(malformedJson))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.error").value("Malformed Request Body"));
    }

    @Test
    void chatEndpointReturnsServiceUnavailableWhenAiServiceFails() throws Exception {
        when(aiAssistantService.chat(any(ChatRequest.class)))
                .thenThrow(new AiServiceException("Unable to generate a response from Ollama."));

        mockMvc.perform(post("/api/ai/chat")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new ChatRequest("What is Maven?"))))
                .andExpect(status().isServiceUnavailable())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.status").value(503))
                .andExpect(jsonPath("$.error").value("AI Service Unavailable"));
    }

    @Test
    void chatEndpointReturnsServiceUnavailableWhenOllamaIsUnreachable() throws Exception {
        when(aiAssistantService.chat(any(ChatRequest.class)))
                .thenThrow(new ResourceAccessException("Connection refused"));

        mockMvc.perform(post("/api/ai/chat")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                new ChatRequest("What is Spring Boot?")
                        )))
                .andExpect(status().isServiceUnavailable())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.status").value(503))
                .andExpect(jsonPath("$.error").value("Ollama Unavailable"));
    }
}