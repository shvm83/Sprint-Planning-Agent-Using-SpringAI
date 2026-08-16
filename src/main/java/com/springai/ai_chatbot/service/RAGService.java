package com.springai.ai_chatbot.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class RAGService {

    private static final Logger log = LoggerFactory.getLogger(RAGService.class);

    private final ChatClient chatClient;
    private final VectorStore vectorStore;

    public RAGService(
            @Qualifier("geminiChatClient") ChatClient chatClient,
            VectorStore vectorStore) {

        log.info("=== Initializing RAG Service ===");

        this.chatClient = chatClient;
        this.vectorStore = vectorStore;

        log.info("RAG Service initialized successfully");
    }

    public String askQuestion(String question) {

        log.info("RAG Question: {}", question);

        if (question == null || question.trim().isEmpty()) {
            return "Please provide a question.";
        }

        try {

            List<Document> relevantDocs = vectorStore.similaritySearch(
                    SearchRequest.builder()
                            .query(question)
                            .topK(4)
                            .similarityThreshold(0.7)
                            .build());

            if (relevantDocs.isEmpty()) {
                log.warn("No relevant documents found");
                return "I don't have information about that in my knowledge base.";
            }

            String context = relevantDocs.stream()
                    .map(Document::getFormattedContent)
                    .collect(Collectors.joining("\n\n"));

            String systemPrompt = """
                    You are a helpful assistant.

                    Answer the user's question based ONLY on the
                    context provided below.

                    If the answer is not in the context, say:
                    "I don't have information about that."

                    Context:
                    %s
                    """.formatted(context);

            return chatClient
                    .prompt()
                    .system(systemPrompt)
                    .user(question)
                    .call()
                    .content();

        } catch (Exception e) {

            log.error("Error during RAG query", e);

            return "I'm unable to answer that question right now.";
        }
    }
}
