package com.spikeanalyzer.dto;

import java.time.LocalDateTime;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ApiDataRequest {

    private LocalDateTime reportTime;
    private String serviceName;
    private String apiName;
    private Double failureRate;
    private Double avgResponseTimeMs;
    private Long failureCount;
    private Long invocationCount;

    public ApiDataRequest() {
    }

    public ApiDataRequest(
            LocalDateTime reportTime,
            String serviceName,
            String apiName,
            Double failureRate,
            Double avgResponseTimeMs,
            Long failureCount,
            Long invocationCount) {
        this.reportTime = reportTime;
        this.serviceName = serviceName;
        this.apiName = apiName;
        this.failureRate = failureRate;
        this.avgResponseTimeMs = avgResponseTimeMs;
        this.failureCount = failureCount;
        this.invocationCount = invocationCount;
    }
}
