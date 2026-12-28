package com.example.springai.config;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.ollama.OllamaChatModel;
import org.springframework.ai.openai.OpenAiChatModel;
import org.springframework.ai.google.genai.GoogleGenAiChatModel;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class AIProviderConfig {

    @Bean("openAIChatClient")
    @ConditionalOnProperty(prefix = "app.ai", name = "provider", havingValue = "openai", matchIfMissing = true)
    ChatClient openAIChatClient(OpenAiChatModel openAiChatModel) {
        return ChatClient.builder(openAiChatModel)
                .build();
    }

    @Bean("openAIGeneralChatClient")
    @ConditionalOnProperty(prefix = "app.ai", name = "provider", havingValue = "general", matchIfMissing = true)
    ChatClient openAIGeneralChatClient(OpenAiChatModel generalChatModel) {
        return ChatClient.builder(generalChatModel).build();
    }

    @Bean("googleAIChatClient")
    @ConditionalOnProperty(prefix = "app.ai", name = "provider", havingValue = "google", matchIfMissing = false)
    ChatClient googleAIChatClient(GoogleGenAiChatModel googleGenAiChatModel) {
        return ChatClient.builder(googleGenAiChatModel).build();
    }

    @Bean("ollamaChatClient")
    @ConditionalOnProperty(prefix = "app.ai", name = "provider", havingValue = "ollama", matchIfMissing = false)
    ChatClient ollamaChatClient(OllamaChatModel ollamaChatModel) {
        return ChatClient.builder(ollamaChatModel).build();
    }
}
