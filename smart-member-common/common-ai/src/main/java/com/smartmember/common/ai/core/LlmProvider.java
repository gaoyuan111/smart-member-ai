package com.smartmember.common.ai.core;

import com.smartmember.common.ai.model.ChatRequest;
import com.smartmember.common.ai.model.ChatResponse;

/**
 * 大模型Provider接口(策略模式，可切换不同模型)
 */
public interface LlmProvider {

    /**
     * 对话
     */
    ChatResponse chat(ChatRequest request);

    /**
     * 文本向量化
     */
    float[] embedding(String text);

    /**
     * Provider名称
     */
    String getProviderName();
}
