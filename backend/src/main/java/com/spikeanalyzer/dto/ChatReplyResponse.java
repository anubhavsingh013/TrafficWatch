package com.spikeanalyzer.dto;

import lombok.Getter;

@Getter
public class ChatReplyResponse {

    private final String sessionId;
    private final String answer;

    public ChatReplyResponse(String sessionId, String answer) {
        this.sessionId = sessionId;
        this.answer = answer;
    }
}
