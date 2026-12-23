package com.ducuquery.docuquery.service;

import com.ducuquery.docuquery.entity.Conversation;
import com.ducuquery.docuquery.repository.ConversationRepository;

import org.springframework.ai.session.CreateSessionRequest;
import org.springframework.ai.session.EventFilter;
import org.springframework.ai.session.SessionService;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static org.springframework.http.HttpStatus.NOT_FOUND;

@Service
public class ConversationService {

    private final ConversationRepository repository;
    private final SessionService sessionService;

    public ConversationService(
            ConversationRepository repository,
            SessionService sessionService) {

        this.repository = repository;
        this.sessionService = sessionService;
    }

    // Create a new conversation
    public Conversation createConversation() {

        String sessionId = UUID.randomUUID().toString();

        sessionService.create(
                CreateSessionRequest.builder()
                        .id(sessionId)
                        .build()
        );

        Conversation conversation =
                new Conversation(sessionId, "New conversation");

        return repository.save(conversation);
    }

    // Get all conversations
    public List<Conversation> getAllConversations() {
        return repository.findAllByOrderByUpdatedAtDesc();
    }

    // Get messages of a conversation
    public List<MessageResponse> getMessages(String sessionId) {

        if (!repository.existsById(sessionId)) {
            throw new ResponseStatusException(NOT_FOUND,
                    "Conversation not found");
        }

        return sessionService.getEvents(
                        sessionId, EventFilter.all())
                .stream()
                .filter(event -> event.hasMessage())
                .map(event -> new MessageResponse(
                        event.getMessage()
                                .getMessageType()
                                .name()
                                .toLowerCase(),
                        event.getMessage().getText(),
                        event.getTimestamp()
                ))
                .toList();
    }

    // Rename a conversation
    public Conversation renameConversation(
            String sessionId, String title) {

        Conversation conversation = repository.findById(sessionId)
                .orElseThrow(() -> new ResponseStatusException(
                        NOT_FOUND, "Conversation not found"));

        conversation.setTitle(title);

        return repository.save(conversation);
    }

    // Delete a conversation and its message history
    public void deleteConversation(String sessionId) {

        if (!repository.existsById(sessionId)) {
            throw new ResponseStatusException(NOT_FOUND,
                    "Conversation not found");
        }

        sessionService.delete(sessionId);
        repository.deleteById(sessionId);
    }

    public void renameIfNew(String sessionId, String question) {

        repository.findById(sessionId).ifPresent(conversation -> {

            if (conversation.getTitle().equals("New conversation")) {

                String title = question.length() > 45
                        ? question.substring(0, 45) + "..."
                        : question;

                conversation.setTitle(title);
                repository.save(conversation);
            }
        });
    }

    public record MessageResponse(
            String role,
            String content,
            Instant timestamp
    ) {}
}