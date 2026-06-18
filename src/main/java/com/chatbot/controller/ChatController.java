package com.chatbot.controller;

import com.chatbot.model.ChatRequest;
import com.chatbot.model.ChatResponse;
import com.chatbot.model.HistoryResponse;
import com.chatbot.ratelimit.RateLimiterService;
import com.chatbot.service.ChatService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/chat")
@RequiredArgsConstructor
public class ChatController {

    private final ChatService chatService;
    private final RateLimiterService rateLimiter;


    @PostMapping
    public ResponseEntity<?> chat(@Valid @RequestBody ChatRequest request) {
        if (!rateLimiter.tryConsume(request.userId())) {
            log.warn("Rate limit hit for userId={}", request.userId());
            return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS)
                    .header("X-RateLimit-Remaining", "0")
                    .body(new ErrorResponse("Too many requests. You can send max 20 messages per minute."));
        }

        ChatResponse response = chatService.chat(request);

        HttpHeaders headers = new HttpHeaders();
        headers.add("X-RateLimit-Remaining",
                String.valueOf(rateLimiter.availableTokens(request.userId())));

        return ResponseEntity.ok().headers(headers).body(response);
    }


    @GetMapping("/history/{sessionId}")
    public ResponseEntity<HistoryResponse> history(@PathVariable String sessionId) {
        return ResponseEntity.ok(chatService.getHistory(sessionId));
    }

    public record ErrorResponse(String error) {}
}
