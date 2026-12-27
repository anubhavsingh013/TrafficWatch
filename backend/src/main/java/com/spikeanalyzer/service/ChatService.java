package com.spikeanalyzer.service;

import com.spikeanalyzer.constants.AppConstants;
import com.spikeanalyzer.dto.ChatReplyResponse;
import com.spikeanalyzer.dto.ChatRequest;
import com.spikeanalyzer.exception.AiServiceException;
import com.spikeanalyzer.repository.ChatSessionRepository;
import com.spikeanalyzer.validator.ChatReplyValidator;
import com.spikeanalyzer.validator.ChatRequestValidator;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class ChatService {

    private static final Logger log = LoggerFactory.getLogger(ChatService.class);

    @Autowired
    private ChatClient chatClient;

    @Autowired
    private ChatSessionRepository sessionRepository;

    @Autowired
    private ChatRequestValidator validator;

    @Autowired
    private ChatReplyValidator replyValidator;

    public ChatReplyResponse chat(ChatRequest request) {
        validator.validateChatRequest(request);
        String sessionId = request.getSessionId().trim();
        String message = request.getMessage().trim();
        log.info("Processing chat request for sessionId='{}'", sessionId);

        List<Message> history = sessionRepository.findHistory(sessionId);
        log.debug("Loaded {} historical messages for sessionId='{}'", history.size(), sessionId);

        String answer = callAiModel(history, message);
        if (replyValidator.exposesInternalDetails(answer)) {
            log.warn("AI reply exposed internal details, asking again");
            answer = callAiModel(history, message + AppConstants.CHAT_RETRY_INSTRUCTION);
        }

        sessionRepository.saveExchange(sessionId, new UserMessage(message), new AssistantMessage(answer));
        log.info("Chat response generated and saved for sessionId='{}'", sessionId);
        return new ChatReplyResponse(sessionId, answer);
    }

    public String callAiModel(List<Message> history, String message) {
        try {
            log.debug("Calling AI model with {} history messages", history.size());
            String answer = chatClient.prompt()
                    .messages(history)
                    .user(message)
                    .call()
                    .content();
            if (answer == null || answer.isBlank()) {
                throw new AiServiceException(AppConstants.CHAT_UNAVAILABLE, null);
            }
            return answer;
        } catch (AiServiceException ex) {
            log.error("Received AiServiceException from AI model", ex);
            throw ex;
        } catch (Exception ex) {
            log.error("Failed to get response from AI model: {}", ex.getMessage(), ex);
            throw new AiServiceException(AppConstants.CHAT_UNAVAILABLE, ex);
        }
    }
}
