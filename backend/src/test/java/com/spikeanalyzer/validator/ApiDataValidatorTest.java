package com.spikeanalyzer.validator;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.spikeanalyzer.dto.ApiDataRequest;
import com.spikeanalyzer.exception.BadRequestException;
import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;

class ApiDataValidatorTest {

    private final ApiDataValidator validator = new ApiDataValidator();

    @Test
    void validateCreateRequest_Test() {
        ApiDataRequest valid = new ApiDataRequest(
                LocalDateTime.of(2026, 12, 1, 0, 0), "sdpca-boomerang-svc-v2", "BCC", 0.0, null, null, 115L);
        assertDoesNotThrow(() -> validator.validateCreateRequest(valid));

        assertThrows(BadRequestException.class, () -> validator.validateCreateRequest(null));

        ApiDataRequest missingDate = new ApiDataRequest(
                null, "svc", "API", 0.0, null, null, 10L);
        assertThrows(BadRequestException.class, () -> validator.validateCreateRequest(missingDate));

        ApiDataRequest blankService = new ApiDataRequest(
                LocalDateTime.of(2026, 12, 1, 0, 0), "  ", "API", 0.0, null, null, 10L);
        assertThrows(BadRequestException.class, () -> validator.validateCreateRequest(blankService));

        ApiDataRequest blankApi = new ApiDataRequest(
                LocalDateTime.of(2026, 12, 1, 0, 0), "svc", "", 0.0, null, null, 10L);
        assertThrows(BadRequestException.class, () -> validator.validateCreateRequest(blankApi));

        ApiDataRequest negativeCount = new ApiDataRequest(
                LocalDateTime.of(2026, 12, 1, 0, 0), "svc", "API", 0.0, null, null, -1L);
        assertThrows(BadRequestException.class, () -> validator.validateCreateRequest(negativeCount));
    }

    @Test
    void validateId_Test() {
        assertDoesNotThrow(() -> validator.validateId(1L));
        assertThrows(BadRequestException.class, () -> validator.validateId(null));
        assertThrows(BadRequestException.class, () -> validator.validateId(0L));
        assertThrows(BadRequestException.class, () -> validator.validateId(-5L));
    }
}
