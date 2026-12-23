package com.ducuquery.docuquery.controller;

import com.ducuquery.docuquery.entity.Conversation;
import com.ducuquery.docuquery.service.ConversationService;

import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/sessions")
@CrossOrigin(origins = "http://localhost:5173")
public class SessionController {

    private final ConversationService service;

    public SessionController(ConversationService service) {
        this.service = service;
    }

    @PostMapping
    public Conversation createSession() {
        return service.createConversation();
    }

    @GetMapping
    public List<Conversation> getAllSessions() {
        return service.getAllConversations();
    }

    @GetMapping("/{sessionId}/messages")
    public List<ConversationService.MessageResponse> getMessages(
            @PathVariable String sessionId) {

        return service.getMessages(sessionId);
    }

    @PatchMapping("/{sessionId}/title")
    public Conversation renameSession(
            @PathVariable String sessionId,
            @RequestBody RenameRequest request) {

        return service.renameConversation(
                sessionId, request.title());
    }

    @DeleteMapping("/{sessionId}")
    public void deleteSession(
            @PathVariable String sessionId) {

        service.deleteConversation(sessionId);
    }

    public record RenameRequest(String title) {}
}