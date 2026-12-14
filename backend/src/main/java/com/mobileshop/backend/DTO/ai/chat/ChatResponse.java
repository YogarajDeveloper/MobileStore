package com.mobileshop.backend.DTO.ai.chat;

import java.util.List;
import java.util.UUID;

import com.mobileshop.backend.Entity.ai.ChatMessage;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class ChatResponse {

    private UUID conversationId;

    private String response;

    private List<ChatMessage> messages;
}
