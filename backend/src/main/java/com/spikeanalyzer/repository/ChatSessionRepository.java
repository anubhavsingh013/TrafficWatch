package com.spikeanalyzer.repository;

import com.spikeanalyzer.constants.AppConstants;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.springframework.ai.chat.messages.Message;
import org.springframework.stereotype.Repository;

@Repository
public class ChatSessionRepository {

    private final Map<String, List<Message>> sessions = new HashMap<>();

    public synchronized List<Message> findHistory(String sessionId) {
        return List.copyOf(sessions.getOrDefault(sessionId, List.of()));
    }

    public synchronized void saveExchange(String sessionId, Message userMessage, Message assistantMessage) {
        List<Message> history = new ArrayList<>(sessions.getOrDefault(sessionId, List.of()));
        history.add(userMessage);
        history.add(assistantMessage);
        int start = Math.max(0, history.size() - AppConstants.MAX_STORED_MESSAGES);
        sessions.put(sessionId, List.copyOf(history.subList(start, history.size())));
    }
}
