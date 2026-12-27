package com.spikeanalyzer.validator;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.spikeanalyzer.dto.ChatRequest;
import com.spikeanalyzer.exception.BadRequestException;
import org.junit.jupiter.api.Test;

class ChatRequestValidatorTest {

    private final ChatRequestValidator validator = new ChatRequestValidator();

    @Test
    void validateChatRequest_Test() {
        assertDoesNotThrow(() -> validator.validateChatRequest(new ChatRequest("s1", "Which APIs spiked?")));

        assertThrows(BadRequestException.class, () -> validator.validateChatRequest(null));
        assertThrows(BadRequestException.class, () -> validator.validateChatRequest(new ChatRequest("", "hi")));
        assertThrows(BadRequestException.class, () -> validator.validateChatRequest(new ChatRequest("s1", "  ")));
        assertThrows(BadRequestException.class,
                () -> validator.validateChatRequest(new ChatRequest("s1", "x".repeat(1001))));
    }
}
