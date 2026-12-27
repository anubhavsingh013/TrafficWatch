package com.spikeanalyzer.dto;

import java.time.LocalDateTime;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
public class ReportSummaryResponse {

    private final LocalDateTime reportTime;
    private final long apiCount;

    @Setter
    private List<String> fileNames = List.of();

    public ReportSummaryResponse(LocalDateTime reportTime, Long apiCount) {
        this.reportTime = reportTime;
        this.apiCount = apiCount;
    }
}
