package com.example.ai.config;

import com.example.ai.advisors.TokenUsageAdvisor;
import com.example.ai.rag.PIIMaskingDocumentPostProcessor;
import com.example.ai.tools.calling.TimeTools;
import org.springframework.ai.chat.cache.semantic.SemanticCacheAdvisor;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.client.advisor.SimpleLoggerAdvisor;
import org.springframework.ai.chat.client.advisor.api.Advisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.openai.OpenAiChatModel;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;
@Configuration
public class TimeChatClientConfig {

        @Bean("timeChatClient")
        public ChatClient timeChatClient(OpenAiChatModel openAiChatModel, ChatMemory chatMemory,
                                         TimeTools timeTools){
        Advisor loggerAdvisor  = new SimpleLoggerAdvisor();
        TokenUsageAdvisor tokenUsageAdvisor = new TokenUsageAdvisor();
        //You add chatMemory below because MessageChatMemoryAdvisor has its instance.
        Advisor memoryAdvisor = MessageChatMemoryAdvisor
                .builder(chatMemory)
                .build();
        return ChatClient.builder(openAiChatModel)
                .defaultTools(timeTools)
                .defaultAdvisors(List.of(
                        loggerAdvisor, memoryAdvisor, tokenUsageAdvisor
                ))
                .build();
    }



}
