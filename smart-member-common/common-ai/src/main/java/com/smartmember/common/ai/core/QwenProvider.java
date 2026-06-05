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
import java.util.concurrent.TimeUnit;

/**
 * 通义千问模型对接
 */
@Slf4j
public class QwenProvider implements LlmProvider {

    private final String apiKey;
    private final String baseUrl;
    private final String model;
    private final OkHttpClient client;
    private final ObjectMapper mapper = new ObjectMapper();

    public QwenProvider(String apiKey, String baseUrl, String model) {
        this.apiKey = apiKey;
        this.baseUrl = baseUrl != null ? baseUrl : "https://dashscope.aliyuncs.com";
        this.model = model != null ? model : "qwen-turbo";
        this.client = new OkHttpClient.Builder()
                .connectTimeout(30, TimeUnit.SECONDS)
                .readTimeout(60, TimeUnit.SECONDS)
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

            ObjectNode input = body.putObject("input");
            ArrayNode messages = input.putArray("messages");

            if (request.getSystemPrompt() != null) {
                ObjectNode sysMsg = messages.addObject();
                sysMsg.put("role", "system");
                sysMsg.put("content", request.getSystemPrompt());
            }
            if (request.getMessages() != null) {
                for (ChatMessage msg : request.getMessages()) {
                    ObjectNode node = messages.addObject();
                    node.put("role", msg.getRole());
                    node.put("content", msg.getContent());
                }
            }
            ObjectNode userMsg = messages.addObject();
            userMsg.put("role", "user");
            userMsg.put("content", request.getQuestion());

            ObjectNode params = body.putObject("parameters");
            params.put("temperature", request.getTemperature() != null ? request.getTemperature() : 0.7);
            params.put("max_tokens", request.getMaxTokens() != null ? request.getMaxTokens() : 2048);

            String json = mapper.writeValueAsString(body);

            Request httpRequest = new Request.Builder()
                    .url(baseUrl + "/api/v1/services/aigc/text-generation/generation")
                    .addHeader("Authorization", "Bearer " + apiKey)
                    .addHeader("Content-Type", "application/json")
                    .post(RequestBody.create(json, MediaType.parse("application/json")))
                    .build();

            try (okhttp3.Response httpResponse = client.newCall(httpRequest).execute()) {
                String respBody = httpResponse.body() != null ? httpResponse.body().string() : "";
                if (!httpResponse.isSuccessful()) {
                    log.error("通义千问调用失败: code={}, body={}", httpResponse.code(), respBody);
                    response.setAnswer("AI服务暂时不可用");
                    return response;
                }

                JsonNode respJson = mapper.readTree(respBody);
                JsonNode output = respJson.get("output");
                if (output != null && output.has("text")) {
                    response.setAnswer(output.get("text").asText());
                }
                JsonNode usage = respJson.get("usage");
                if (usage != null) {
                    response.setPromptTokens(usage.has("input_tokens") ? usage.get("input_tokens").asInt() : 0);
                    response.setCompletionTokens(usage.has("output_tokens") ? usage.get("output_tokens").asInt() : 0);
                }
            }
        } catch (IOException e) {
            log.error("通义千问调用异常", e);
            response.setAnswer("AI服务异常，请稍后重试");
        }

        response.setDurationMs(System.currentTimeMillis() - start);
        return response;
    }

    @Override
    public float[] embedding(String text) {
        // 通义千问有独立的Embedding API，这里简化处理
        log.warn("Qwen Provider Embedding使用简化实现");
        return new float[128];
    }

    @Override
    public String getProviderName() {
        return "qwen";
    }
}
