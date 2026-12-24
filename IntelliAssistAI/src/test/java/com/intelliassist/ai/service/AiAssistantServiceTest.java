package com.intelliassist.ai.service;

import com.intelliassist.ai.dto.AiResponse;
import com.intelliassist.ai.dto.ChatRequest;
import com.intelliassist.ai.dto.CodeRequest;
import com.intelliassist.ai.dto.DebugRequest;
import com.intelliassist.ai.dto.GenerateRequest;
import com.intelliassist.ai.exception.AiServiceException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.web.client.ResourceAccessException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AiAssistantServiceTest {

    private static final String MODEL_NAME = "qwen2.5:3b";

    @Mock
    private ChatClient chatClient;

    @Mock
    private ChatClient.ChatClientRequestSpec requestSpec;

    @Mock
    private ChatClient.CallResponseSpec callResponseSpec;

    private AiAssistantService aiAssistantService;

    @BeforeEach
    void setUp() {
        aiAssistantService = new AiAssistantService(chatClient, MODEL_NAME);
        when(chatClient.prompt()).thenReturn(requestSpec);
        when(requestSpec.system(anyString())).thenReturn(requestSpec);
        when(requestSpec.user(anyString())).thenReturn(requestSpec);
        when(requestSpec.call()).thenReturn(callResponseSpec);
    }

    @Test
    void chatReturnsAiResponse() {
        when(callResponseSpec.content()).thenReturn("Dependency injection supplies objects from outside a class.");

        AiResponse response = aiAssistantService.chat(new ChatRequest("What is dependency injection?"));

        assertTrue(response.success());
        assertEquals("chat", response.task());
        assertEquals(MODEL_NAME, response.model());
        assertEquals("Dependency injection supplies objects from outside a class.", response.response());
        assertNotNull(response.timestamp());
        verify(requestSpec).user("What is dependency injection?");
    }

    @Test
    void explainCodeIncludesLanguageAndCode() {
        when(callResponseSpec.content()).thenReturn("This method adds two integers and returns their sum.");

        AiResponse response = aiAssistantService.explainCode(new CodeRequest("int add(int a, int b) { return a + b; }", "Java"));

        assertEquals("explain", response.task());
        assertEquals("This method adds two integers and returns their sum.", response.response());

        ArgumentCaptor<String> userPromptCaptor = ArgumentCaptor.forClass(String.class);
        verify(requestSpec).user(userPromptCaptor.capture());
        String sentPrompt = userPromptCaptor.getValue();
        assertTrue(sentPrompt.contains("Language: Java"));
        assertTrue(sentPrompt.contains("int add(int a, int b) { return a + b; }"));
    }

    @Test
    void debugCodeIncludesOptionalErrorMessageAndLanguage() {
        when(callResponseSpec.content()).thenReturn("Check for null before calling length().");

        DebugRequest request = new DebugRequest(
                "String s = null; System.out.println(s.length());",
                "NullPointerException",
                "Java"
        );
        AiResponse response = aiAssistantService.debugCode(request);

        assertEquals("debug", response.task());
        assertEquals("Check for null before calling length().", response.response());

        ArgumentCaptor<String> userPromptCaptor = ArgumentCaptor.forClass(String.class);
        verify(requestSpec).user(userPromptCaptor.capture());
        String sentPrompt = userPromptCaptor.getValue();
        assertTrue(sentPrompt.contains("Language: Java"));
        assertTrue(sentPrompt.contains("NullPointerException"));
        assertTrue(sentPrompt.contains("s.length()"));
    }

    @Test
    void debugCodeWorksWithoutOptionalFields() {
        when(callResponseSpec.content()).thenReturn("Possible off-by-one error in the loop condition.");

        DebugRequest request = new DebugRequest("for (int i = 0; i <= arr.length; i++) {}", null, " ");
        AiResponse response = aiAssistantService.debugCode(request);

        assertEquals("debug", response.task());
        ArgumentCaptor<String> userPromptCaptor = ArgumentCaptor.forClass(String.class);
        verify(requestSpec).user(userPromptCaptor.capture());
        String sentPrompt = userPromptCaptor.getValue();
        assertFalse(sentPrompt.contains("Error message:"));
        assertFalse(sentPrompt.contains("Language:"));
        assertTrue(sentPrompt.contains("i <= arr.length"));
    }

    @Test
    void generateCodeIncludesPromptAndLanguage() {
        when(callResponseSpec.content()).thenReturn("public boolean isEven(int n) { return n % 2 == 0; }");

        AiResponse response = aiAssistantService.generateCode(new GenerateRequest("Write a method to check if a number is even", "Java"));

        assertEquals("generate", response.task());
        assertEquals("public boolean isEven(int n) { return n % 2 == 0; }", response.response());

        ArgumentCaptor<String> userPromptCaptor = ArgumentCaptor.forClass(String.class);
        verify(requestSpec).user(userPromptCaptor.capture());
        String sentPrompt = userPromptCaptor.getValue();
        assertTrue(sentPrompt.contains("Write a method to check if a number is even"));
        assertTrue(sentPrompt.contains("Target language: Java"));
    }

    @Test
    void reviewCodeReturnsTrimmedReviewFeedback() {
        when(callResponseSpec.content()).thenReturn("  Use descriptive variable names and handle edge cases.  ");

        AiResponse response = aiAssistantService.reviewCode(new CodeRequest("int x(int a) { return a * 2; }", null));

        assertEquals("review", response.task());
        assertEquals("Use descriptive variable names and handle edge cases.", response.response());
    }

    @Test
    void emptyModelResponseThrowsAiServiceException() {
        when(callResponseSpec.content()).thenReturn("   ");

        AiServiceException exception = assertThrows(
                AiServiceException.class,
                () -> aiAssistantService.chat(new ChatRequest("Hello"))
        );

        assertTrue(exception.getMessage().contains("empty response"));
    }

    @Test
    void ollamaConnectionFailureThrowsAiServiceException() {
        when(callResponseSpec.content()).thenThrow(new ResourceAccessException("Connection refused"));

        AiServiceException exception = assertThrows(
                AiServiceException.class,
                () -> aiAssistantService.chat(new ChatRequest("Explain REST APIs"))
        );

        assertTrue(exception.getMessage().contains(MODEL_NAME));
    }
}
