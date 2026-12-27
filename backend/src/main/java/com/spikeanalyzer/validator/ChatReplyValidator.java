package com.spikeanalyzer.validator;

import com.spikeanalyzer.constants.AppConstants;
import org.springframework.stereotype.Component;

@Component
public class ChatReplyValidator {

    public boolean exposesInternalDetails(String reply) {
        for (String word : AppConstants.BLOCKED_REPLY_WORDS) {
            if (reply.contains(word)) {
                return true;
            }
        }
        return false;
    }
}
