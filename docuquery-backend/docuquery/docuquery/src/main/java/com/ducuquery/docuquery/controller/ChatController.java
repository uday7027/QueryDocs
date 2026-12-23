package com.ducuquery.docuquery.controller;

import com.ducuquery.docuquery.service.ChatService;
import com.ducuquery.docuquery.service.ConversationService;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;

@RestController
@RequestMapping("/api/chat")
public class ChatController {

    private final ChatClient chatClient;
    private final ChatService chatService;
    private final ConversationService conversationService;

    public ChatController(ChatClient.Builder builder, ChatService chatService, ConversationService conversationService){

        this.chatClient = builder.build();
        this.chatService = chatService;
        this.conversationService = conversationService;
    }


    @GetMapping
    public Flux<String> chat(@RequestParam String request){
        return chatClient.prompt()
                .user(request)
                .stream()
                .content();
    }

    @PostMapping("/ask")
    public ChatService.ChatResponse askQuestion(
            @RequestBody ChatRequest request) {

        var response = chatService.askQuestion(
                request.question(),
                request.sessionId()
        );

        conversationService.renameIfNew(
                request.sessionId(),
                request.question()
        );

        return response;
    }

    @PostMapping(
            value = "/stream",
            produces = MediaType.TEXT_EVENT_STREAM_VALUE
    )
    public Flux<String> streamAnswer(
            @RequestBody ChatRequest request) {

        return chatService.streamAnswer(
                request.question(),
                request.sessionId()
        );
    }


    public record ChatRequest(
            String sessionId,
            String question
    ) {}

}
