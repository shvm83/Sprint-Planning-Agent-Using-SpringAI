package com.springai.ai_chatbot.model;

public record ComplexityAnalysis (
    int complexityScore,
    int estimatedPoints,
    String reasoning
){}
