package com.mobileshop.backend.Controller.GroqAI;

import com.mobileshop.backend.Repository.ai.ChatMessageRepository;
import com.mobileshop.backend.Repository.ai.ConversationRepository;
import com.mobileshop.backend.Service.ai.AIService;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.mobileshop.backend.DTO.ai.chat.ChatRequest;
import com.mobileshop.backend.DTO.ai.chat.ChatResponse;
import com.mobileshop.backend.Entity.User.User;
import com.mobileshop.backend.Entity.ai.ChatMessage;
import com.mobileshop.backend.Entity.ai.Conversation;
import com.mobileshop.backend.Repository.users.UserRepository;
import com.mobileshop.backend.Service.ai.GroqService;

import java.util.List;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.server.ResponseStatusException;

@RestController 
@RequestMapping ("/api/ai")
public class AiController {

    private final ChatMessageRepository chatMessageRepository;
    private final ConversationRepository conversationRepository;
    private final UserRepository userRepository;
    private final AIService AIService;
    private final GroqService groqService;

    public AiController(
            GroqService groqService,
            AIService AIService,
            ConversationRepository conversationRepository,
            ChatMessageRepository chatMessageRepository,
            UserRepository userRepository) {
        this.groqService = groqService;
        this.AIService = AIService;
        this.conversationRepository = conversationRepository;
        this.chatMessageRepository = chatMessageRepository;
        this.userRepository = userRepository;
    }

    private User getAuthenticatedUser(Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated()
                || authentication instanceof AnonymousAuthenticationToken) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "User is not authenticated");
        }
        return userRepository.findByEmail(authentication.getName())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Authenticated user not found"));
    }

    @PostMapping("/chat")
    public ResponseEntity<ChatResponse> chat(
            @RequestBody ChatRequest request,
            Authentication authentication) {

        User user = getAuthenticatedUser(authentication);

        return ResponseEntity.ok(AIService.chat(user, request));
    }

    @GetMapping("/conversations")
    public List<Conversation> getHistory(Authentication authentication) {
        User user = getAuthenticatedUser(authentication);
        return conversationRepository.findByUserIdOrderByUpdatedAtDesc(user.getId());
    }

    @GetMapping("/conversations/{id}/messages")
    public List<ChatMessage> getMessages(
            @PathVariable UUID id,
            Authentication authentication) {
        User user = getAuthenticatedUser(authentication);
        Conversation conversation = conversationRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Conversation not found"));

        if (!conversation.getUser().getId().equals(user.getId())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Unauthorized conversation");
        }

        return chatMessageRepository.findByConversationIdOrderByCreatedAtAsc(id);
    }
}
