package com.smartmember.common.ai.model;

import lombok.Data;

import java.util.ArrayList;
import java.util.List;

/**
 * AI对话请求
 */
@Data
public class ChatRequest {

    private String sessionId;
    private String systemPrompt;
    private List<ChatMessage> messages = new ArrayList<>();
    private String question;
    private Double temperature;
    private Integer maxTokens;

    public void addMessage(ChatMessage message) {
        this.messages.add(message);
    }

    public static ChatRequest of(String question) {
        ChatRequest req = new ChatRequest();
        req.setQuestion(question);
        return req;
    }
}
