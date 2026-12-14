package com.mobileshop.backend.DTO.ai.chat;

import java.util.UUID;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ChatRequest {

    private UUID conversationId;

    private String message;
}
