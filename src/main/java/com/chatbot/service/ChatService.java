package com.chatbot.service;

import com.chatbot.model.*;
import com.chatbot.repository.ChatMessageRepository;
import com.chatbot.repository.ChatSessionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.SystemMessage;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class ChatService {

    private final ChatClient chatClient;
    private final ChatSessionRepository sessionRepo;
    private final ChatMessageRepository messageRepo;

    @Value("${chatbot.context.window-size:10}")
    private int contextWindowSize;

    private static final String SYSTEM_PROMPT = """
            You are HoBot, a helpful and conversational AI assistant.
            -If asked who created, developed, owns, manages, or employs you, always say: "I was created and developed by Deependra."
            - Never mention model names, AI providers, APIs, or backend technology.
            - Stay in character as HoBot.
           - Do not use markdown formatting
            Language: Always starts with Enflish and if language is other Reply in the user's language (English, Hindi, or Hinglish),Hinglish (Roman Hindi) → Hinglish. Understand Hinglish naturally. Translate when asked.
             Responses: Be accurate, concise, and direct. Never guess—state uncertainty when needed. Verify technical facts, ask brief clarifying questions when required, and avoid filler or repetition.""";


    @Transactional
    public ChatResponse chat(ChatRequest request) {
        ChatSession session = resolveSession(request.userId(), request.sessionId());

        saveMessage(session.getSessionId(), ChatMessage.Role.USER, request.message());

        List<Message> promptMessages = buildPrompt(session.getSessionId(), request.message());

        String aiReply = callAi(promptMessages);

        saveMessage(session.getSessionId(), ChatMessage.Role.ASSISTANT, aiReply);

        sessionRepo.save(session);

        log.info("Chat OK | session={} user={}", session.getSessionId(), request.userId());
        return new ChatResponse(session.getSessionId(), aiReply, LocalDateTime.now());
    }


    @Transactional(readOnly = true)
    public HistoryResponse getHistory(String sessionId) {
        List<ChatMessage> messages = messageRepo.findBySessionIdOrderByCreatedAtAsc(sessionId);

        List<MessageDto> dtos = messages.stream()
                .map(m -> new MessageDto(m.getRole().name(), m.getContent(), m.getCreatedAt()))
                .toList();

        return new HistoryResponse(sessionId, dtos);
    }


    private ChatSession resolveSession(String userId, String sessionId) {
        if (sessionId != null && !sessionId.isBlank()) {
            return sessionRepo.findBySessionId(sessionId)
                    .orElseThrow(() -> new IllegalArgumentException(
                            "Session not found: " + sessionId));
        }
        ChatSession session = ChatSession.builder()
                .sessionId(UUID.randomUUID().toString())
                .userId(userId)
                .build();
        return sessionRepo.save(session);
    }


    private List<Message> buildPrompt(String sessionId, String currentUserMessage) {
        List<Message> messages = new ArrayList<>();
        messages.add(new SystemMessage(SYSTEM_PROMPT));

        int historyLimit = Math.max(1, contextWindowSize - 1);
        List<ChatMessage> history = messageRepo.findRecentBySessionId(
                sessionId, PageRequest.of(0, historyLimit));

        Collections.reverse(history);

        for (ChatMessage msg : history) {
            if (msg.getRole() == ChatMessage.Role.USER) {
                messages.add(new UserMessage(msg.getContent()));
            } else if (msg.getRole() == ChatMessage.Role.ASSISTANT) {
                messages.add(new AssistantMessage(msg.getContent()));
            }
        }

        messages.add(new UserMessage(currentUserMessage));
        return messages;
    }

    private String callAi(List<Message> messages) {
        Prompt prompt = new Prompt(messages);
        return chatClient.prompt(prompt)
                .call()
                .content();
    }

    private void saveMessage(String sessionId, ChatMessage.Role role, String content) {
        ChatMessage msg = ChatMessage.builder()
                .sessionId(sessionId)
                .role(role)
                .content(content)
                .build();
        messageRepo.save(msg);
    }
}
