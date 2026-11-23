package com.example.ai.semantic.config;

import io.qdrant.client.QdrantClient;
import org.springframework.ai.chat.cache.semantic.SemanticCache;
import org.springframework.ai.chat.cache.semantic.SemanticCacheAdvisor;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.ai.vectorstore.qdrant.QdrantVectorStore;
import org.springframework.ai.vectorstore.redis.cache.semantic.DefaultSemanticCache;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import redis.clients.jedis.RedisClient;

@Configuration
public class SemanticCacheConfig {

    ///This bean is basically a redisClient which interacts with the Redis container.
    /// Commenting for now since we are using vector qdrant db for caching
//    @Bean
//    public RedisClient redisClient(
//            @Value("${spring.data.redis.host:localhost}")String host,
//            @Value("${spring.data.redis.port:6379}") int port
//    ) {
//        return RedisClient.builder().hostAndPort(host, port).build();
//    }



    /// we basically already have a vectorStore bean used in the project for RAG related work.
    /// Hence we are creating a new vectorStore bean for caching related work.
    @Bean("vectorStoreClient")
    public VectorStore cacheVectorStore(
        QdrantClient qdrantClient,EmbeddingModel embeddingModel) {
        return QdrantVectorStore.builder(qdrantClient,embeddingModel)
                .collectionName("semantic_cache_jibran")
                .initializeSchema(true)
                .build();
    }

    /// Since we are using OpenAI starter dependencies inside our project behind the scenes, the
    /// framework it is also going to create the required bean of EmbeddingModel.
    ///
    /// Giving prefix will append the prefix name to all cache records.
    ///
    /// This SemacticCache basically takes the redisClient as input to use redis as a caching tool
    ///
//    @Bean
//    public SemanticCache semanticCache(RedisClient redisClient, EmbeddingModel embeddingModel){
//        return DefaultSemanticCache.builder()
//                .jedisClient(redisClient)
//                .embeddingModel(embeddingModel)
//                .similarityThreshold(0.9)
//                .indexName("semantic_cache_jibran")
//                .prefix("cache:")
//                .build();
//    }

    /// This SemacticCache basically takes the vectorStore as input to use vector DB as a caching tool
    @Bean
    SemanticCache semanticCache(@Qualifier("vectorStoreClient")VectorStore vectorStore,
                                EmbeddingModel embeddingModel) {
        return DefaultSemanticCache.builder()
                .vectorStore(vectorStore)
                .embeddingModel(embeddingModel)
                .similarityThreshold(0.8)
                .build();
    }

    /// We are injecting the SemanticCache bean(which will take care of caching) inside the SemanticCacheAdvisor
    @Bean
    public SemanticCacheAdvisor semanticCacheAdvisor(SemanticCache semanticCache){
        return SemanticCacheAdvisor.builder()
                .cache(semanticCache)
                .build();

    }







}
