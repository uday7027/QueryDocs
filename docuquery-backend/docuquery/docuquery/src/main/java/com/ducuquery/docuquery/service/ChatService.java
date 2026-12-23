package com.ducuquery.docuquery.service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.document.Document;
import org.springframework.ai.rag.advisor.RetrievalAugmentationAdvisor;
import org.springframework.ai.session.advisor.SessionAdvisors;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;

@Service
public class ChatService {

    private final ChatClient chatClient;

    public ChatService(ChatClient ragChatClient) {
        this.chatClient = ragChatClient;
    }

    public ChatResponse askQuestion(
            String question,
            String sessionId) {

        var response = chatClient.prompt()
                .user(question)
                .advisors(
                        SessionAdvisors.session(sessionId)
                )
                .call()
                .chatClientResponse();

        String answer = response.chatResponse()
                .getResult()
                .getOutput()
                .getText();

        Object retrieved = response.context().get(
                RetrievalAugmentationAdvisor.DOCUMENT_CONTEXT
        );

        List<SourceReference> sources = new ArrayList<>();

        if (retrieved instanceof List<?> documents) {

            for (Object item : documents) {

                if (item instanceof Document document) {

                    sources.add(new SourceReference(
                            document.getText(),
                            document.getMetadata()
                    ));
                }
            }
        }

        return new ChatResponse(answer, sources);
    }

    public Flux<String> streamAnswer(String question, String sessionId) {

        return chatClient.prompt()
                .user(question)
                .advisors(SessionAdvisors.session(sessionId))
                .stream()
                .content();
    }

    public record ChatResponse(
            String answer,
            List<SourceReference> sources
    ) {}

    public record SourceReference(
            String content,
            Map<String, Object> metadata
    ) {}
}