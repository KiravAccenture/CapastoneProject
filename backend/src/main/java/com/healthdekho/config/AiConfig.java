package com.healthdekho.config;

import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.openai.OpenAiChatModel;
import org.springframework.ai.openai.api.OpenAiApi;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import lombok.extern.slf4j.Slf4j;

/**
 * Configuration for Spring AI and OpenAI integration.
 * Creates ChatModel bean when it's not auto-configured.
 */
@Configuration
@Slf4j
public class AiConfig {

    @Value("${spring.ai.openai.api-key:}")
    private String apiKey;

    @Value("${spring.ai.openai.model:gpt-4-turbo-preview}")
    private String modelName;

    /**
     * Create ChatModel bean from OpenAI API
     * Only creates if ChatModel bean is not already defined
     */
    @Bean
    @ConditionalOnMissingBean(ChatModel.class)
    public ChatModel chatModel() {
        log.info("Creating OpenAI ChatModel with model: {}", modelName);

        if (apiKey == null || apiKey.isBlank()) {
            log.warn("OPENAI_API_KEY is not configured. Set the environment variable or spring.ai.openai.api-key property.");
            throw new IllegalStateException(
                "OpenAI API key is not configured. Please set OPENAI_API_KEY environment variable or spring.ai.openai.api-key property."
            );
        }

        try {
            OpenAiApi openAiApi = new OpenAiApi(apiKey);
            return new OpenAiChatModel(openAiApi);
        } catch (Exception e) {
            log.error("Failed to create OpenAiChatModel", e);
            throw new IllegalStateException("Failed to initialize OpenAI ChatModel: " + e.getMessage(), e);
        }
    }
}
