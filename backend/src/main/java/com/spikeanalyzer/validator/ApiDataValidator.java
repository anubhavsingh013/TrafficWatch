package com.spikeanalyzer.validator;

import com.spikeanalyzer.constants.AppConstants;
import com.spikeanalyzer.dto.ApiDataRequest;
import com.spikeanalyzer.exception.BadRequestException;
import org.springframework.stereotype.Component;

@Component
public class ApiDataValidator {

    public void validateCreateRequest(ApiDataRequest request) {
        if (request == null) {
            throw new BadRequestException("Request body must not be null.");
        }
        if (request.getReportTime() == null) {
            throw new BadRequestException(AppConstants.REPORT_TIME_REQUIRED);
        }
        if (isBlank(request.getServiceName())) {
            throw new BadRequestException(AppConstants.SERVICE_NAME_REQUIRED);
        }
        if (isBlank(request.getApiName())) {
            throw new BadRequestException(AppConstants.API_NAME_REQUIRED);
        }
        if (request.getInvocationCount() == null || request.getInvocationCount() < 0) {
            throw new BadRequestException("Invocation count must be zero or greater.");
        }
    }

    public void validateId(Long id) {
        if (id == null || id <= 0) {
            throw new BadRequestException("ID must be a positive number.");
        }
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }
}
