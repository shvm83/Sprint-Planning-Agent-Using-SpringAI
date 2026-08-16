package com.springai.ai_chatbot.config;

import com.springai.ai_chatbot.advisor.PiiRedactionAdvisor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.client.advisor.SimpleLoggerAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.memory.MessageWindowChatMemory;
import org.springframework.ai.google.genai.GoogleGenAiChatModel;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;

/**
 * Configuration class for setting up multiple AI model clients in Spring AI.
 *
 * This class demonstrates a powerful pattern: using Spring AI's OpenAI integration
 * to connect to MULTIPLE AI providers (OpenAI and Google Gemini) within the same application.
 *
 * KEY CONCEPT: Many AI providers (including Google Gemini) offer OpenAI-compatible APIs.
 * This means we can use Spring AI's OpenAI classes to connect to them by simply
 * changing the base URL and API key.
 *
 * @author SpringAI
 */
@Configuration
public class MultiModelConfig {

    // Logger for debugging and monitoring bean creation
    private static final Logger log = LoggerFactory.getLogger(MultiModelConfig.class);

    // ==================== GEMINI CONFIGURATION PROPERTIES ====================
    // These values are injected from application.properties/application.yml
    // Using @Value allows externalized configuration - no hardcoded secrets!

    /**
     * API key for authenticating with Google Gemini.
     * Should be stored securely (environment variables or secrets manager in production).
     */
    @Bean
    public ChatMemory chatMemory() {
        return MessageWindowChatMemory.builder()
                .maxMessages(10)  // Keep last 10 messages
                .build();
    }

    // ==================== OPENAI CHAT CLIENT BEAN ====================

    /**
     * Creates the primary ChatClient bean for OpenAI.
     *
     * KEY CONCEPTS:
     * 1. @Bean("openaiChatClient") - Creates a named bean, allowing us to have multiple
     *    ChatClient beans with different names (qualifier-based injection).
     *
     * 2. @Primary - Marks this as the DEFAULT ChatClient. When you inject ChatClient
     *    without specifying a qualifier, Spring will use this one.
     *
     * 3. OpenAiChatModel is AUTO-CONFIGURED by Spring Boot when you include
     *    spring-ai-openai-spring-boot-starter and provide spring.ai.openai.api-key
     *    in your properties. We just inject it here!
     *
     * 4. ChatClient is the high-level abstraction in Spring AI for interacting with
     *    any chat model. It provides a fluent API for sending prompts and receiving responses.
     *

    // ==================== GEMINI CHAT CLIENT BEAN ====================

    /**
     * Creates a ChatClient bean for Google Gemini using OpenAI-compatible API.
     *
     * KEY CONCEPTS:
     * 1. OPENAI COMPATIBILITY: Google Gemini provides an OpenAI-compatible endpoint,
     *    allowing us to reuse Spring AI's OpenAI classes instead of waiting for
     *    a dedicated Gemini integration.
     *
     * 2. MANUAL CONFIGURATION: Unlike OpenAI (which is auto-configured), we manually
     *    build the API client, model, and ChatClient for Gemini.
     *
     * 3. BUILDER PATTERN: Spring AI uses builders extensively for configuration,
     *    making it easy to customize API endpoints, model options, etc.
     *
     * HOW IT WORKS:
     * - OpenAiApi: Low-level HTTP client that talks to the API endpoint
     * - OpenAiChatModel: Wraps the API and adds model-specific logic
     * - ChatClient: High-level abstraction for chat interactions
     *
     * @return ChatClient configured for Google Gemini
     */
    @Bean("geminiChatClient")
    @Primary
    public ChatClient geminiChatClient(
                    GoogleGenAiChatModel geminiChatModel,
                    ChatMemory chatMemory) {

            log.info("=== Creating geminiChatClient bean ===");
            log.info("Using Gemini Chat Model: {}", geminiChatModel);

            ChatClient.Builder builder = ChatClient.builder(geminiChatModel);

            builder.defaultAdvisors(
                            new PiiRedactionAdvisor(),
                            new SimpleLoggerAdvisor(),
                            MessageChatMemoryAdvisor.builder(chatMemory).build());

            ChatClient client = builder.build();

            log.info("Created geminiChatClient: {}", client);

            return client;
    }
}
