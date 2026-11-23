package com.example.ai.semantic.config;


import com.example.ai.advisors.TokenUsageAdvisor;
import org.springframework.ai.chat.cache.semantic.SemanticCacheAdvisor;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.SimpleLoggerAdvisor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class SemanticCacheChatClientConfig {

    /// Wherever Im using this bean SemanticCacheChatClient, the semanticCacheAdvisor
    /// will start working. This semanticCacheAdvisor has the semanticCache which has the redis cache
    /// This cache will save the question and the answer for it. So the next time if a similar question
    /// is asked it will give the answer from cache and not hot the LLM.
    @Bean("SemanticCacheChatClient")
    public ChatClient chatClient(ChatClient.Builder chatClienttBuilder,
                                 SemanticCacheAdvisor semanticCacheAdvisor){
        return chatClienttBuilder
                .defaultAdvisors(List.of(new SimpleLoggerAdvisor(),
                        new TokenUsageAdvisor(),
                        semanticCacheAdvisor)
                )
                .build();

    }
}
