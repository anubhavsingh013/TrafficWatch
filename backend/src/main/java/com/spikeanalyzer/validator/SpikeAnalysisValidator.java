package com.spikeanalyzer.validator;

import com.spikeanalyzer.constants.AppConstants;
import com.spikeanalyzer.exception.BadRequestException;
import org.springframework.stereotype.Component;

@Component
public class SpikeAnalysisValidator {

    public void validateServiceAndApi(String serviceName, String apiName) {
        if (isBlank(serviceName)) {
            throw new BadRequestException(AppConstants.SERVICE_NAME_REQUIRED);
        }
        if (isBlank(apiName)) {
            throw new BadRequestException(AppConstants.API_NAME_REQUIRED);
        }
    }

    public void validateStatus(String status) {
        if (isBlank(status) || !AppConstants.TRAFFIC_STATUSES.contains(status.trim().toUpperCase())) {
            throw new BadRequestException("Unknown traffic status: " + status);
        }
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }
}
