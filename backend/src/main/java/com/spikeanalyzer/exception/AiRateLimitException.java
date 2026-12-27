package com.spikeanalyzer.exception;

public class AiRateLimitException extends RuntimeException {

    public AiRateLimitException(String message, Throwable cause) {
        super(message, cause);
    }
}
