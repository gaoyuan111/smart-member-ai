package com.smartmember.common.ai.model;

import lombok.Data;

import java.util.List;

/**
 * AI对话响应
 */
@Data
public class ChatResponse {

    private String answer;
    private String model;
    private int promptTokens;
    private int completionTokens;
    private long durationMs;
    private List<Reference> references;

    @Data
    public static class Reference {
        private Long docId;
        private String docName;
        private int chunkIndex;
        private double relevance;
        private String content;
    }
}
