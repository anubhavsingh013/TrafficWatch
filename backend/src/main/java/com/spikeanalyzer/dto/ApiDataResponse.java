package com.spikeanalyzer.dto;

import com.spikeanalyzer.entity.ApiData;
import java.time.LocalDateTime;
import lombok.Getter;

@Getter
public class ApiDataResponse {

    private final Long id;
    private final LocalDateTime reportTime;
    private final String serviceName;
    private final String apiName;
    private final Double failureRate;
    private final Double avgResponseTimeMs;
    private final Long failureCount;
    private final Long invocationCount;

    public ApiDataResponse(
            Long id,
            LocalDateTime reportTime,
            String serviceName,
            String apiName,
            Double failureRate,
            Double avgResponseTimeMs,
            Long failureCount,
            Long invocationCount) {
        this.id = id;
        this.reportTime = reportTime;
        this.serviceName = serviceName;
        this.apiName = apiName;
        this.failureRate = failureRate;
        this.avgResponseTimeMs = avgResponseTimeMs;
        this.failureCount = failureCount;
        this.invocationCount = invocationCount;
    }

    public static ApiDataResponse fromEntity(ApiData entity) {
        return new ApiDataResponse(
                entity.getId(),
                entity.getReportTime(),
                entity.getServiceName(),
                entity.getApiName(),
                entity.getFailureRate(),
                entity.getAvgResponseTimeMs(),
                entity.getFailureCount(),
                entity.getInvocationCount()
        );
    }
}
