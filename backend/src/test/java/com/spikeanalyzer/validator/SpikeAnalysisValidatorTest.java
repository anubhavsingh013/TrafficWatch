package com.spikeanalyzer.validator;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.spikeanalyzer.exception.BadRequestException;
import org.junit.jupiter.api.Test;

class SpikeAnalysisValidatorTest {

    private final SpikeAnalysisValidator validator = new SpikeAnalysisValidator();

    @Test
    void validateServiceAndApi_Test() {
        assertDoesNotThrow(() -> validator.validateServiceAndApi("sdpca-boomerang-svc-v2", "BCC"));
        assertThrows(BadRequestException.class, () -> validator.validateServiceAndApi(null, "BCC"));
        assertThrows(BadRequestException.class, () -> validator.validateServiceAndApi("  ", "BCC"));
        assertThrows(BadRequestException.class, () -> validator.validateServiceAndApi("svc", null));
        assertThrows(BadRequestException.class, () -> validator.validateServiceAndApi("svc", ""));
    }

    @Test
    void validateStatus_Test() {
        assertDoesNotThrow(() -> validator.validateStatus(" spike "));
        assertThrows(BadRequestException.class, () -> validator.validateStatus(null));
        assertThrows(BadRequestException.class, () -> validator.validateStatus("UNKNOWN"));
    }
}
