package com.chatbot.model;

import java.util.List;

public record HistoryResponse(
        String sessionId,
        List<MessageDto> messages
) {}
