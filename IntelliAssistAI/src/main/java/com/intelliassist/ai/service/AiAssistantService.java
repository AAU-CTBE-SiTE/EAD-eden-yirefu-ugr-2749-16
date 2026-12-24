package com.intelliassist.ai.service;

import com.intelliassist.ai.dto.AiResponse;
import com.intelliassist.ai.dto.ChatRequest;
import com.intelliassist.ai.dto.CodeRequest;
import com.intelliassist.ai.dto.DebugRequest;
import com.intelliassist.ai.dto.GenerateRequest;
import com.intelliassist.ai.exception.AiServiceException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
public class AiAssistantService {

    private static final Logger log = LoggerFactory.getLogger(AiAssistantService.class);

    private static final String CHAT_SYSTEM_PROMPT =
            "You are IntelliAssist AI, a helpful software development assistant. " +
            "Answer programming and software engineering questions clearly, accurately, and concisely. " +
            "Do not claim to execute code.";

    private static final String EXPLAIN_SYSTEM_PROMPT =
            "You are IntelliAssist AI, a patient programming tutor. " +
            "Explain the provided source code in simple, beginner-friendly language. " +
            "Break down the main purpose, key steps, inputs, and outputs without executing the code.";

    private static final String DEBUG_SYSTEM_PROMPT =
            "You are IntelliAssist AI, a software debugging assistant. " +
            "Analyze the provided source code and optional error message by inspection only. " +
            "Identify likely bugs, explain why they happen, and provide clear corrected code suggestions. " +
            "Do not execute the code.";

    private static final String GENERATE_SYSTEM_PROMPT =
            "You are IntelliAssist AI, a senior software engineer. " +
            "Generate clean, readable, and idiomatic source code that satisfies the user's description. " +
            "Briefly explain how the generated code works without claiming to have executed it.";

    private static final String REVIEW_SYSTEM_PROMPT =
            "You are IntelliAssist AI, an experienced code reviewer. " +
            "Review the provided source code for readability, structure, possible errors, and practical improvements. " +
            "Organize your feedback clearly and suggest concrete revisions without executing the code.";

    private final ChatClient chatClient;
    private final String modelName;

    public AiAssistantService(
            ChatClient chatClient,
            @Value("${spring.ai.ollama.chat.options.model:qwen2.5:3b}") String modelName
    ) {
        this.chatClient = chatClient;
        this.modelName = modelName;
    }

    public AiResponse chat(ChatRequest request) {
        log.info("Processing chat request using model {}", modelName);
        return executePrompt("chat", CHAT_SYSTEM_PROMPT, request.question());
    }

    public AiResponse explainCode(CodeRequest request) {
        log.info("Processing code explanation request using model {}", modelName);
        String userPrompt = buildCodePrompt("Explain the following source code:", request.language(), request.code());
        return executePrompt("explain", EXPLAIN_SYSTEM_PROMPT, userPrompt);
    }

    public AiResponse debugCode(DebugRequest request) {
        log.info("Processing bug analysis request using model {}", modelName);
        StringBuilder userPrompt = new StringBuilder();
        userPrompt.append("Analyze the following source code for bugs and suggest fixes.");
        if (StringUtils.hasText(request.language())) {
            userPrompt.append("\nLanguage: ").append(request.language().trim());
        }
        if (StringUtils.hasText(request.errorMessage())) {
            userPrompt.append("\nError message:\n").append(request.errorMessage().trim());
        }
        userPrompt.append("\nSource code:\n```\n").append(request.code()).append("\n```");
        return executePrompt("debug", DEBUG_SYSTEM_PROMPT, userPrompt.toString());
    }

    public AiResponse generateCode(GenerateRequest request) {
        log.info("Processing code generation request using model {}", modelName);
        StringBuilder userPrompt = new StringBuilder();
        userPrompt.append("Generate source code for the following requirement:\n").append(request.prompt());
        if (StringUtils.hasText(request.language())) {
            userPrompt.append("\nTarget language: ").append(request.language().trim());
        }
        return executePrompt("generate", GENERATE_SYSTEM_PROMPT, userPrompt.toString());
    }

    public AiResponse reviewCode(CodeRequest request) {
        log.info("Processing code review request using model {}", modelName);
        String userPrompt = buildCodePrompt(
                "Review the following source code for readability, structure, possible errors, and improvements:",
                request.language(),
                request.code()
        );
        return executePrompt("review", REVIEW_SYSTEM_PROMPT, userPrompt);
    }

    private String buildCodePrompt(String instruction, String language, String code) {
        StringBuilder prompt = new StringBuilder(instruction);
        if (StringUtils.hasText(language)) {
            prompt.append("\nLanguage: ").append(language.trim());
        }
        prompt.append("\nSource code:\n```\n").append(code).append("\n```");
        return prompt.toString();
    }

    private AiResponse executePrompt(String task, String systemPrompt, String userPrompt) {
        try {
            String content = chatClient.prompt()
                    .system(systemPrompt)
                    .user(userPrompt)
                    .call()
                    .content();

            if (!StringUtils.hasText(content)) {
                log.warn("Received empty AI response for task {}", task);
                throw new AiServiceException("The AI model returned an empty response. Please try again.");
            }

            log.info("Completed {} task successfully", task);
            return AiResponse.of(task, modelName, content.trim());
        } catch (AiServiceException exception) {
            throw exception;
        } catch (RuntimeException exception) {
            log.error("Failed to call Ollama for task {}: {}", task, exception.getMessage());
            throw new AiServiceException(
                    "Unable to generate a response from Ollama. Ensure Ollama is running and model '"
                            + modelName + "' is available.",
                    exception
            );
        }
    }
}
