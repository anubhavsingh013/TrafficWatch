package com.spikeanalyzer.validator;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.spikeanalyzer.exception.BadRequestException;
import org.junit.jupiter.api.Test;

class ApiUserValidatorTest {

    private final ApiUserValidator validator = new ApiUserValidator();

    @Test
    void validateCreateRequest_Test() {
        assertDoesNotThrow(() -> validator.validateCreateRequest("admin", "admin123"));

        assertThrows(BadRequestException.class, () -> validator.validateCreateRequest(null, "admin123"));
        assertThrows(BadRequestException.class, () -> validator.validateCreateRequest("  ", "admin123"));
        assertThrows(BadRequestException.class, () -> validator.validateCreateRequest("admin", null));
        assertThrows(BadRequestException.class, () -> validator.validateCreateRequest("admin", "123"));
    }
}
