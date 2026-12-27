package com.spikeanalyzer.dto;

import java.time.LocalDateTime;
import lombok.Getter;

@Getter
public class ApiBaseline {

    private final String serviceName;
    private final String apiName;
    private final double averageInvocations;
    private final long reportCount;
    private final LocalDateTime lastSeen;
    private final Double averageFailureRate;
    private final Double averageResponseTimeMs;

    public ApiBaseline(
            String serviceName,
            String apiName,
            Double averageInvocations,
            Long reportCount,
            LocalDateTime lastSeen,
            Double averageFailureRate,
            Double averageResponseTimeMs) {
        this.serviceName = serviceName;
        this.apiName = apiName;
        this.averageInvocations = averageInvocations;
        this.reportCount = reportCount;
        this.lastSeen = lastSeen;
        this.averageFailureRate = averageFailureRate;
        this.averageResponseTimeMs = averageResponseTimeMs;
    }
}
