package com.spikeanalyzer.dto;

import java.time.LocalDateTime;
import lombok.Getter;

@Getter
public class ApiAnalysisResponse {

    private final String serviceName;
    private final String apiName;
    private final LocalDateTime latestReportTime;
    private final Long latestInvocations;
    private final double historicalAvgInvocations;
    private final double deltaPercent;
    private final String status;
    private final Double latestFailureRate;
    private final boolean highFailure;
    private final int dataPoints;
    private final Double latestResponseTimeMs;
    private final Double baselineFailureRate;
    private final Double baselineResponseTimeMs;

    public ApiAnalysisResponse(
            String serviceName,
            String apiName,
            LocalDateTime latestReportTime,
            Long latestInvocations,
            double historicalAvgInvocations,
            double deltaPercent,
            String status,
            Double latestFailureRate,
            boolean highFailure,
            int dataPoints,
            Double latestResponseTimeMs,
            Double baselineFailureRate,
            Double baselineResponseTimeMs) {
        this.serviceName = serviceName;
        this.apiName = apiName;
        this.latestReportTime = latestReportTime;
        this.latestInvocations = latestInvocations;
        this.historicalAvgInvocations = historicalAvgInvocations;
        this.deltaPercent = deltaPercent;
        this.status = status;
        this.latestFailureRate = latestFailureRate;
        this.highFailure = highFailure;
        this.dataPoints = dataPoints;
        this.latestResponseTimeMs = latestResponseTimeMs;
        this.baselineFailureRate = baselineFailureRate;
        this.baselineResponseTimeMs = baselineResponseTimeMs;
    }
}
