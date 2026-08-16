package com.springai.ai_chatbot.model;

public record ReturnResponse(
        boolean success,
        String message,
        String returnId,
        String returnLabel
) {}

