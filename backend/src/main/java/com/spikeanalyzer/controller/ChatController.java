package com.spikeanalyzer.controller;

import com.spikeanalyzer.dto.ChatReplyResponse;
import com.spikeanalyzer.dto.ChatRequest;
import com.spikeanalyzer.service.ChatService;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/chat")
public class ChatController {

    @Autowired
    private ChatService chatService;

    @Operation(
            summary = "Ask the API analyzer chatbot",
            description = "Sends a question about API traffic to the AI assistant. The assistant reads real data from the database to answer. Reuse the same sessionId to keep the conversation context (last 10 messages)."
    )
    @PostMapping
    public ResponseEntity<ChatReplyResponse> chat(@RequestBody ChatRequest request) {
        return ResponseEntity.ok(chatService.chat(request));
    }
}
