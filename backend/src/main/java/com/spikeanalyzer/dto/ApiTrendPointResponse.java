package com.spikeanalyzer.dto;

import com.spikeanalyzer.entity.ApiData;
import java.time.LocalDateTime;
import lombok.Getter;

@Getter
public class ApiTrendPointResponse {

    private final LocalDateTime reportTime;
    private final Long invocationCount;
    private final Double failureRate;
    private final Double avgResponseTimeMs;

    public ApiTrendPointResponse(
            LocalDateTime reportTime,
            Long invocationCount,
            Double failureRate,
            Double avgResponseTimeMs) {
        this.reportTime = reportTime;
        this.invocationCount = invocationCount;
        this.failureRate = failureRate;
        this.avgResponseTimeMs = avgResponseTimeMs;
    }

    public static ApiTrendPointResponse fromEntity(ApiData entity) {
        return new ApiTrendPointResponse(
                entity.getReportTime(),
                entity.getInvocationCount(),
                entity.getFailureRate(),
                entity.getAvgResponseTimeMs()
        );
    }
}
