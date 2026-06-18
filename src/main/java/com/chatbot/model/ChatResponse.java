package com.chatbot.model;

import java.time.LocalDateTime;

public record ChatResponse(
        String sessionId,
        String reply,
        LocalDateTime timestamp
) {}
