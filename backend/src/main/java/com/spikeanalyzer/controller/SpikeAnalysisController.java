package com.spikeanalyzer.controller;

import com.spikeanalyzer.dto.ApiAnalysisResponse;
import com.spikeanalyzer.dto.ApiTrendPointResponse;
import com.spikeanalyzer.dto.DashboardSummaryResponse;
import com.spikeanalyzer.service.SpikeAnalysisService;
import io.swagger.v3.oas.annotations.Operation;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/analysis")
public class SpikeAnalysisController {

    @Autowired
    private SpikeAnalysisService service;

    @Operation(
            summary = "Analyze all APIs for traffic spikes and drops",
            description = "Compares each API's invocation count in the selected report (or the latest one if omitted) with the average of all earlier reports and classifies it as SPIKE, WARNING, NORMAL, DROP, NEW, or REMOVED."
    )
    @GetMapping
    public ResponseEntity<List<ApiAnalysisResponse>> analyzeAllApis(
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime reportTime) {
        return ResponseEntity.ok(service.analyzeAllApis(reportTime));
    }

    @Operation(
            summary = "Get dashboard summary counts",
            description = "Aggregates the traffic analysis for the selected report (or the latest one if omitted) into high-level KPI totals."
    )
    @GetMapping("/dashboard")
    public ResponseEntity<DashboardSummaryResponse> getDashboardSummary(
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime reportTime) {
        return ResponseEntity.ok(service.getDashboardSummary(reportTime));
    }

    @Operation(
            summary = "List available report times",
            description = "Returns the date and time of every uploaded report, sorted newest first."
    )
    @GetMapping("/report-times")
    public ResponseEntity<List<LocalDateTime>> getAvailableReportTimes() {
        return ResponseEntity.ok(service.getAvailableReportTimes());
    }

    @Operation(
            summary = "Get historical trend for a specific API",
            description = "Retrieves invocation counts, failure rates, and average response times from the latest 30 reports for one service and API, newest first. Returns 404 if no data exists."
    )
    @GetMapping("/trend")
    public ResponseEntity<List<ApiTrendPointResponse>> getApiTrend(
            @RequestParam String serviceName,
            @RequestParam String apiName) {
        return ResponseEntity.ok(service.getApiTrend(serviceName, apiName));
    }
}
