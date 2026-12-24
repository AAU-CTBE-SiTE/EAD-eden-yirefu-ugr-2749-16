package com.intelliassist.ai;

import com.intelliassist.ai.controller.AiAssistantController;
import com.intelliassist.ai.service.AiAssistantService;
import org.junit.jupiter.api.Test;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.assertNotNull;

@SpringBootTest
class IntelliAssistAiApplicationTests {

    @Autowired
    private ChatClient chatClient;

    @Autowired
    private AiAssistantService aiAssistantService;

    @Autowired
    private AiAssistantController aiAssistantController;

    @Test
    void contextLoadsCoreBeans() {
        assertNotNull(chatClient);
        assertNotNull(aiAssistantService);
        assertNotNull(aiAssistantController);
    }
}
