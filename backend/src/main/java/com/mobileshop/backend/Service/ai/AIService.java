package com.mobileshop.backend.Service.ai;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.mobileshop.backend.DTO.ai.chat.ChatRequest;
import com.mobileshop.backend.DTO.ai.chat.ChatResponse;
import com.mobileshop.backend.Entity.User.User;
import com.mobileshop.backend.Entity.ai.ChatMessage;
import com.mobileshop.backend.Entity.ai.Conversation;
import com.mobileshop.backend.Repository.ai.ChatMessageRepository;
import com.mobileshop.backend.Repository.ai.ConversationRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AIService {

    private final ConversationRepository conversationRepository;
    private final ChatMessageRepository messageRepository;
    private final GroqService groqService;

    public ChatResponse chat(User user, ChatRequest request) {

        Conversation conversation;

        // 1. Get existing conversation or create new one
        if (request.getConversationId() == null) {

            conversation = new Conversation();
            conversation.setUser(user);
            conversation.setTitle("New Chat");

            conversation = conversationRepository.save(conversation);

        } else {

            conversation = conversationRepository
                    .findById(request.getConversationId())
                    .orElseThrow(() ->
                            new ResponseStatusException(HttpStatus.NOT_FOUND, "Conversation not found"));

            if (!conversation.getUser().getId().equals(user.getId())) {
                throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Unauthorized conversation");
            }
        }

        // 2. Save user message
        ChatMessage userMessage = new ChatMessage();
        userMessage.setConversation(conversation);
        userMessage.setRole("user");
        userMessage.setContent(request.getMessage());

        messageRepository.save(userMessage);

        // 3. Get conversation history
        List<ChatMessage> history =
                messageRepository.findByConversationIdOrderByCreatedAtAsc(
                        conversation.getId()
                );

        // 4. Send history to Groq
        List<Map<String, String>> groqMessages = history.stream()
                .map(msg -> Map.of(
                        "role", msg.getRole(),
                        "content", msg.getContent()
                ))
                .toList();

        String aiResponse = groqService.chat(groqMessages);

        // 5. Save AI response
        ChatMessage assistantMessage = new ChatMessage();
        assistantMessage.setConversation(conversation);
        assistantMessage.setRole("assistant");
        assistantMessage.setContent(aiResponse);

        ChatMessage savedAssistant = messageRepository.save(assistantMessage);
        List<ChatMessage> updatedMessages = new ArrayList<>(history);
        updatedMessages.add(savedAssistant);

        // 6. Update conversation
        if ("New Chat".equals(conversation.getTitle())) {
            conversation.setTitle(request.getMessage());
        }

        conversation.setUpdatedAt(LocalDateTime.now());
        conversationRepository.save(conversation);

        return new ChatResponse(
                conversation.getId(),
                aiResponse,
                updatedMessages
        );
    }
}