package com.intelliassist.ai.controller;

import com.intelliassist.ai.dto.AiResponse;
import com.intelliassist.ai.dto.ChatRequest;
import com.intelliassist.ai.dto.CodeRequest;
import com.intelliassist.ai.dto.DebugRequest;
import com.intelliassist.ai.dto.GenerateRequest;
import com.intelliassist.ai.service.AiAssistantService;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/ai")
public class AiAssistantController {

    private static final Logger log = LoggerFactory.getLogger(AiAssistantController.class);

    private final AiAssistantService aiAssistantService;

    public AiAssistantController(AiAssistantService aiAssistantService) {
        this.aiAssistantService = aiAssistantService;
    }

    @PostMapping("/chat")
    public ResponseEntity<AiResponse> chat(@Valid @RequestBody ChatRequest request) {
        log.info("Received POST /api/ai/chat");
        return ResponseEntity.ok(aiAssistantService.chat(request));
    }

    @PostMapping("/explain")
    public ResponseEntity<AiResponse> explain(@Valid @RequestBody CodeRequest request) {
        log.info("Received POST /api/ai/explain");
        return ResponseEntity.ok(aiAssistantService.explainCode(request));
    }

    @PostMapping("/debug")
    public ResponseEntity<AiResponse> debug(@Valid @RequestBody DebugRequest request) {
        log.info("Received POST /api/ai/debug");
        return ResponseEntity.ok(aiAssistantService.debugCode(request));
    }

    @PostMapping("/generate")
    public ResponseEntity<AiResponse> generate(@Valid @RequestBody GenerateRequest request) {
        log.info("Received POST /api/ai/generate");
        return ResponseEntity.ok(aiAssistantService.generateCode(request));
    }

    @PostMapping("/review")
    public ResponseEntity<AiResponse> review(@Valid @RequestBody CodeRequest request) {
        log.info("Received POST /api/ai/review");
        return ResponseEntity.ok(aiAssistantService.reviewCode(request));
    }
}
