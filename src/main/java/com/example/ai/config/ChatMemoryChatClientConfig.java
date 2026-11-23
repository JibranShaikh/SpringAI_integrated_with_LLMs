package com.example.ai.config;


import com.example.ai.advisors.TokenUsageAdvisor;
import com.example.ai.rag.PIIMaskingDocumentPostProcessor;
import com.openai.models.ChatModel;
import org.springframework.ai.chat.cache.semantic.SemanticCacheAdvisor;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.client.advisor.SimpleLoggerAdvisor;
import org.springframework.ai.chat.client.advisor.api.Advisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.memory.MessageWindowChatMemory;
import org.springframework.ai.chat.memory.repository.jdbc.JdbcChatMemoryRepository;
//import org.springframework.ai.ollama.OllamaChatModel;
import org.springframework.ai.openai.OpenAiChatModel;
import org.springframework.ai.openai.OpenAiChatOptions;
import org.springframework.ai.rag.advisor.RetrievalAugmentationAdvisor;
import org.springframework.ai.rag.preretrieval.query.transformation.TranslationQueryTransformer;
import org.springframework.ai.rag.retrieval.search.VectorStoreDocumentRetriever;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;

import java.util.List;

@Configuration
public class ChatMemoryChatClientConfig {



    //MessageWindowChatMemory implements ChatMemory.
    //In MessageWindowChatMemory a bean of ChatMemoryRepository is created.So,By default if
    // JdbcChatMemoryRepository is present in the classpath, spring wont create bean of
    // InMemoryChatRepository.
    @Bean
    public ChatMemory chatMemory(JdbcChatMemoryRepository jdbcChatMemoryRepository){
        return MessageWindowChatMemory.builder().maxMessages(10)
                .chatMemoryRepository(jdbcChatMemoryRepository)
                .build();
    }

    @Bean("chatMemoryChatClient")
    public ChatClient originalChatClient(OpenAiChatModel openAiChatModel, ChatMemory chatMemory,
                                         RetrievalAugmentationAdvisor retrievalAugmentationAdvisor,
                                         SemanticCacheAdvisor semanticCacheAdvisor){
        Advisor loggerAdvisor  = new SimpleLoggerAdvisor();
        TokenUsageAdvisor tokenUsageAdvisor = new TokenUsageAdvisor();
        //You add chatMemory below because MessageChatMemoryAdvisor has its instance.
        Advisor memoryAdvisor = MessageChatMemoryAdvisor
                    .builder(chatMemory)
                .build();
        return ChatClient.builder(openAiChatModel)
                .defaultAdvisors(List.of(
                        loggerAdvisor, memoryAdvisor, tokenUsageAdvisor,
                        retrievalAugmentationAdvisor, semanticCacheAdvisor
                ))
                .build();
    }


    @Bean
    RetrievalAugmentationAdvisor retrievalAugmentationAdvisor(VectorStore vectorStore,
                                                              ChatClient.Builder chatCLlientBuilder){
        return RetrievalAugmentationAdvisor.builder()
                /// here using the pre-retrieval process we are translating the prompt message of the user
                /// into english language.
                .queryTransformers(TranslationQueryTransformer.builder()
                        .chatClientBuilder(chatCLlientBuilder.clone())
                        .targetLanguage("english").build())
                .documentRetriever(
                VectorStoreDocumentRetriever.builder().vectorStore(vectorStore)
                        .topK(3).similarityThreshold(0.5).build())
                .documentPostProcessors(PIIMaskingDocumentPostProcessor.builder())
                .build();
    }
}
