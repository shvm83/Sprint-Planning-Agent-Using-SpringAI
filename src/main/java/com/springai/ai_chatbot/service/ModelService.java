package com.springai.ai_chatbot.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

@Service
public class ModelService {

    private static final Logger log = LoggerFactory.getLogger(ModelService.class);

    private final ChatClient geminiChatClient;

    public ModelService(
            @Qualifier("geminiChatClient") ChatClient geminiChatClient) {

        this.geminiChatClient = geminiChatClient;
    }

    /**
     * Returns the Gemini ChatClient.
     *
     * Currently Gemini is the only configured AI provider.
     *
     * @param provider provider name; currently "gemini"
     * @return Gemini ChatClient
     */
    public ChatClient getChatClient(String provider) {

        log.info("getChatClient called with provider: {}", provider);

        // Default to Gemini
        if (provider == null || provider.isBlank()) {
            log.info("No provider specified. Using Gemini.");
            return geminiChatClient;
        }

        if ("gemini".equalsIgnoreCase(provider)) {
            log.info("Returning geminiChatClient");
            return geminiChatClient;
        }

        throw new IllegalArgumentException(
                "Unknown provider: " + provider +
                        ". Supported provider: gemini");
    }

    /**
     * Convenience method when the application only needs
     * the default AI provider.
     */
    public ChatClient getChatClient() {
        return geminiChatClient;
    }
}
