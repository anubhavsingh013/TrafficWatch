package com.spikeanalyzer.dto;

import lombok.Getter;

@Getter
public class DashboardSummaryResponse {

    private final int totalApis;
    private final long spikeCount;
    private final long warningCount;
    private final long normalCount;
    private final long dropCount;
    private final long highFailureCount;
    private final long totalLatestInvocations;

    public DashboardSummaryResponse(
            int totalApis,
            long spikeCount,
            long warningCount,
            long normalCount,
            long dropCount,
            long highFailureCount,
            long totalLatestInvocations) {
        this.totalApis = totalApis;
        this.spikeCount = spikeCount;
        this.warningCount = warningCount;
        this.normalCount = normalCount;
        this.dropCount = dropCount;
        this.highFailureCount = highFailureCount;
        this.totalLatestInvocations = totalLatestInvocations;
    }
}
