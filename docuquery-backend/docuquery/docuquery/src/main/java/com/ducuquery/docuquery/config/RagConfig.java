package com.ducuquery.docuquery.config;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.api.Advisor;
import org.springframework.ai.rag.advisor.RetrievalAugmentationAdvisor;
import org.springframework.ai.rag.retrieval.search.VectorStoreDocumentRetriever;
import org.springframework.ai.session.SessionService;
import org.springframework.ai.session.advisor.SessionAdvisors;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.stream.Stream;

@Configuration
public class RagConfig {

    @Bean
    public ChatClient ragChatClient(
            ChatClient.Builder builder,
            VectorStore vectorStore,
            SessionService sessionService) {

        var ragAdvisor =
                RetrievalAugmentationAdvisor.builder()
                        .documentRetriever(
                                VectorStoreDocumentRetriever.builder()
                                        .vectorStore(vectorStore)
                                        .similarityThreshold(0.50)
                                        .topK(5)
                                        .build()
                        )
                        .build();

        var sessionAdvisors =
                SessionAdvisors.builder(sessionService)
                        .build();

        return builder
                .defaultAdvisors(
                        Stream.concat(
                                Stream.of(ragAdvisor),
                                sessionAdvisors.stream()
                        ).toArray(Advisor[]::new)
                )
                .build();
    }
}