package com.chatbot.model;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ChatRequest(

        @NotBlank(message = "userId must not be blank")
        @Size(max = 100, message = "userId too long")
        String userId,


        String sessionId,

        @NotBlank(message = "message must not be blank")
        @Size(max = 4000, message = "message too long (max 4000 chars)")
        String message
) {}
