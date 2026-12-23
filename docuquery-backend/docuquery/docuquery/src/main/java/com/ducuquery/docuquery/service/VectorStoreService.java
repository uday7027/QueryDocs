package com.ducuquery.docuquery.service;

import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
public class VectorStoreService {

    private final VectorStore vectorStore;

    public VectorStoreService(VectorStore vectorStore) {
        this.vectorStore = vectorStore;
    }

    public void addSampleDocuments() {

        List<Document> documents = List.of(

                new Document(
                        "Spring Boot is a Java framework used to build "
                                + "standalone and production-ready applications.",
                        Map.of("topic", "spring-boot")
                ),

                new Document(
                        "Spring AI helps Java developers integrate "
                                + "large language models into applications.",
                        Map.of("topic", "spring-ai")
                ),

                new Document(
                        "Qdrant is a vector database used for storing "
                                + "and searching vector embeddings.",
                        Map.of("topic", "qdrant")
                )

        );

        vectorStore.add(documents);
    }

    public List<Document> search(String query) {

        SearchRequest searchRequest =
                SearchRequest.builder()
                        .query(query)
                        .topK(3)
                        .build();

        return vectorStore.similaritySearch(searchRequest);
    }
}
