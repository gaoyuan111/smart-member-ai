package com.smartmember.common.ai.config;

import com.smartmember.common.ai.core.DeepSeekProvider;
import com.smartmember.common.ai.core.LlmProvider;
import com.smartmember.common.ai.core.QwenProvider;
import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * AI自动配置
 */
@Data
@Configuration
@ConfigurationProperties(prefix = "ai")
public class AiAutoConfiguration {

    private String provider = "deepseek";
    private DeepSeekConfig deepseek = new DeepSeekConfig();
    private QwenConfig qwen = new QwenConfig();

    @Data
    public static class DeepSeekConfig {
        private String apiKey = "";
        private String baseUrl = "https://api.deepseek.com";
        private String model = "deepseek-chat";
    }

    @Data
    public static class QwenConfig {
        private String apiKey = "";
        private String baseUrl = "https://dashscope.aliyuncs.com";
        private String model = "qwen-turbo";
    }

    @Bean
    public LlmProvider llmProvider() {
        switch (provider.toLowerCase()) {
            case "qwen":
                return new QwenProvider(qwen.getApiKey(), qwen.getBaseUrl(), qwen.getModel());
            case "deepseek":
            default:
                return new DeepSeekProvider(deepseek.getApiKey(), deepseek.getBaseUrl(), deepseek.getModel());
        }
    }
}
