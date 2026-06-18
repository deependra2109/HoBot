package com.chatbot.model;

import java.time.LocalDateTime;

public record MessageDto(
        String role,
        String content,
        LocalDateTime createdAt
) {}
