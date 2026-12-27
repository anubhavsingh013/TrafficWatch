package com.spikeanalyzer.validator;

import com.spikeanalyzer.constants.AppConstants;
import com.spikeanalyzer.exception.BadRequestException;
import org.springframework.stereotype.Component;

@Component
public class ApiUserValidator {

    public void validateCreateRequest(String username, String password) {
        if (username == null || username.trim().isEmpty()) {
            throw new BadRequestException("Username is required.");
        }
        if (password == null || password.length() < AppConstants.MIN_PASSWORD_LENGTH) {
            throw new BadRequestException("Password must be at least " + AppConstants.MIN_PASSWORD_LENGTH + " characters.");
        }
    }
}
