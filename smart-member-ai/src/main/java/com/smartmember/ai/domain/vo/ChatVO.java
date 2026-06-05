package com.smartmember.ai.domain.vo;

import com.smartmember.common.ai.model.ChatResponse;
import lombok.Data;

import java.util.List;

/**
 * AI对话响应
 */
@Data
public class ChatVO {

    private String sessionId;
    private String answer;
    private List<ChatResponse.Reference> references;
    private String model;
    private long durationMs;
    private List<String> suggestions;
}
