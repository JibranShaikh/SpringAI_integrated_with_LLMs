package com.example.ai.config;

import com.example.ai.advisors.TokenUsageAdvisor;
import com.example.ai.tools.calling.HelpDeskTools;
import com.example.ai.tools.calling.TimeTools;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.client.advisor.SimpleLoggerAdvisor;
import org.springframework.ai.chat.client.advisor.api.Advisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.openai.OpenAiChatModel;
import org.springframework.ai.tool.execution.DefaultToolExecutionExceptionProcessor;
import org.springframework.ai.tool.execution.ToolExecutionExceptionProcessor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.Resource;

import java.util.List;

@Configuration
public class HelpDeskChatClientConfig {

        @Value("classpath:/PromptTemplate/systemPromptHealthDeskTemplate.st")
        Resource systemPromptTemplate;

        @Bean("helpDeskChatClient")
        public ChatClient helpDeskChatClient(OpenAiChatModel openAiChatModel, ChatMemory chatMemory,
            TimeTools timeTools){
        Advisor loggerAdvisor  = new SimpleLoggerAdvisor();
        TokenUsageAdvisor tokenUsageAdvisor = new TokenUsageAdvisor();
        //You add chatMemory below because MessageChatMemoryAdvisor has its instance.
        Advisor memoryAdvisor = MessageChatMemoryAdvisor
                .builder(chatMemory)
                .build();
        return ChatClient.builder(openAiChatModel)
                .defaultSystem(systemPromptTemplate)
                .defaultTools(timeTools)
                .defaultAdvisors(List.of(
                        loggerAdvisor, memoryAdvisor, tokenUsageAdvisor
                ))
                .build();
    }


    /// this will enable custom exception handling by the tool and spring AI and will not
    /// ask LLM to handle it. Default value is false
    @Bean
    ToolExecutionExceptionProcessor toolExecutionExceptionProcessor(){
            return new DefaultToolExecutionExceptionProcessor(true);
    }

}
