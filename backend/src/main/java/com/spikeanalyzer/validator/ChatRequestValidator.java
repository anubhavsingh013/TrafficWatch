package com.spikeanalyzer.validator;

import com.spikeanalyzer.constants.AppConstants;
import com.spikeanalyzer.dto.ChatRequest;
import com.spikeanalyzer.exception.BadRequestException;
import org.springframework.stereotype.Component;

@Component
public class ChatRequestValidator {

    public void validateChatRequest(ChatRequest request) {
        if (request == null) {
            throw new BadRequestException("Chat request body must not be null.");
        }
        if (isBlank(request.getSessionId())) {
            throw new BadRequestException("Session ID is required.");
        }
        if (isBlank(request.getMessage())) {
            throw new BadRequestException("Message is required.");
        }
        if (request.getMessage().length() > AppConstants.MAX_MESSAGE_LENGTH) {
            throw new BadRequestException("Message must be " + AppConstants.MAX_MESSAGE_LENGTH + " characters or fewer.");
        }
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }
}
