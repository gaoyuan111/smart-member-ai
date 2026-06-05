package com.smartmember.common.ai.core;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.smartmember.common.ai.model.ChatMessage;
import com.smartmember.common.ai.model.ChatRequest;
import com.smartmember.common.ai.model.ChatResponse;
import lombok.extern.slf4j.Slf4j;
import okhttp3.*;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * DeepSeek模型对接
 */
@Slf4j
public class DeepSeekProvider implements LlmProvider {

    private final String apiKey;
    private final String baseUrl;
    private final String model;
    private final OkHttpClient client;
    private final ObjectMapper mapper = new ObjectMapper();

    public DeepSeekProvider(String apiKey, String baseUrl, String model) {
        this.apiKey = apiKey;
        this.baseUrl = baseUrl != null ? baseUrl : "https://api.deepseek.com";
        this.model = model != null ? model : "deepseek-chat";
        this.client = new OkHttpClient.Builder()
                .connectTimeout(30, TimeUnit.SECONDS)
                .readTimeout(60, TimeUnit.SECONDS)
                .writeTimeout(30, TimeUnit.SECONDS)
                .build();
    }

    @Override
    public ChatResponse chat(ChatRequest request) {
        long start = System.currentTimeMillis();
        ChatResponse response = new ChatResponse();
        response.setModel(model);

        try {
            ObjectNode body = mapper.createObjectNode();
            body.put("model", model);
            body.put("temperature", request.getTemperature() != null ? request.getTemperature() : 0.7);
            body.put("max_tokens", request.getMaxTokens() != null ? request.getMaxTokens() : 2048);

            ArrayNode messages = body.putArray("messages");

            // System prompt
            if (request.getSystemPrompt() != null) {
                ObjectNode sysMsg = messages.addObject();
                sysMsg.put("role", "system");
                sysMsg.put("content", request.getSystemPrompt());
            }

            // 历史消息
            if (request.getMessages() != null) {
                for (ChatMessage msg : request.getMessages()) {
                    ObjectNode node = messages.addObject();
                    node.put("role", msg.getRole());
                    node.put("content", msg.getContent());
                }
            }

            // 当前问题
            ObjectNode userMsg = messages.addObject();
            userMsg.put("role", "user");
            userMsg.put("content", request.getQuestion());

            String json = mapper.writeValueAsString(body);
            log.debug("DeepSeek请求: {}", json);

            Request httpRequest = new Request.Builder()
                    .url(baseUrl + "/v1/chat/completions")
                    .addHeader("Authorization", "Bearer " + apiKey)
                    .addHeader("Content-Type", "application/json")
                    .post(RequestBody.create(json, MediaType.parse("application/json")))
                    .build();

            try (okhttp3.Response httpResponse = client.newCall(httpRequest).execute()) {
                String respBody = httpResponse.body() != null ? httpResponse.body().string() : "";
                log.debug("DeepSeek响应: {}", respBody);

                if (!httpResponse.isSuccessful()) {
                    log.error("DeepSeek调用失败: code={}, body={}", httpResponse.code(), respBody);
                    response.setAnswer("AI服务暂时不可用，请稍后重试");
                    return response;
                }

                JsonNode respJson = mapper.readTree(respBody);
                JsonNode choices = respJson.get("choices");
                if (choices != null && choices.size() > 0) {
                    JsonNode message = choices.get(0).get("message");
                    if (message != null) {
                        response.setAnswer(message.get("content").asText());
                    }
                }

                JsonNode usage = respJson.get("usage");
                if (usage != null) {
                    response.setPromptTokens(usage.has("prompt_tokens") ? usage.get("prompt_tokens").asInt() : 0);
                    response.setCompletionTokens(usage.has("completion_tokens") ? usage.get("completion_tokens").asInt() : 0);
                }
            }
        } catch (IOException e) {
            log.error("DeepSeek调用异常", e);
            response.setAnswer("AI服务异常，请稍后重试");
        }

        response.setDurationMs(System.currentTimeMillis() - start);
        return response;
    }

    @Override
    public float[] embedding(String text) {
        // DeepSeek暂不提供独立Embedding API，使用简化的文本向量化
        // 生产环境建议使用专门的Embedding模型（如text-embedding-ada-002）
        log.warn("DeepSeek Provider不支持独立Embedding，使用简化实现");
        return simpleHashEmbedding(text);
    }

    @Override
    public String getProviderName() {
        return "deepseek";
    }

    /**
     * 简化版文本向量化(基于字符哈希，用于演示)
     * 生产环境应替换为真正的Embedding模型
     */
    private float[] simpleHashEmbedding(String text) {
        int dim = 128;
        float[] vector = new float[dim];
        if (text == null || text.isEmpty()) return vector;

        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            vector[Math.abs(c % dim)] += 1.0f;
            vector[Math.abs((c * 31 + i) % dim)] += 0.5f;
        }

        // 归一化
        float norm = 0;
        for (float v : vector) norm += v * v;
        norm = (float) Math.sqrt(norm);
        if (norm > 0) {
            for (int i = 0; i < dim; i++) vector[i] /= norm;
        }
        return vector;
    }
}
