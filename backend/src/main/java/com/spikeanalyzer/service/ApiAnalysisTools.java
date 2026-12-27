package com.spikeanalyzer.service;

import com.spikeanalyzer.dto.ApiAnalysisResponse;
import com.spikeanalyzer.dto.ApiDataResponse;
import com.spikeanalyzer.dto.ApiTrendPointResponse;
import com.spikeanalyzer.dto.DashboardSummaryResponse;
import java.time.LocalDate;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class ApiAnalysisTools {

    private static final Logger log = LoggerFactory.getLogger(ApiAnalysisTools.class);

    @Autowired
    private SpikeAnalysisService spikeAnalysisService;

    @Tool(description = "Get dashboard KPI totals: total APIs, counts of SPIKE, WARNING, NORMAL and DROP APIs, "
            + "high-failure APIs, and total invocations in the latest report.")
    public DashboardSummaryResponse getDashboardSummary() {
        log.debug("AI tool invoked: getDashboardSummary()");
        return spikeAnalysisService.getDashboardSummary(null);
    }

    @Tool(description = "Get the full traffic analysis for every API: latest invocations, historical average, "
            + "percentage change, status, and failure rate.")
    public List<ApiAnalysisResponse> getAllApiAnalysis() {
        log.debug("AI tool invoked: getAllApiAnalysis()");
        return spikeAnalysisService.analyzeAllApis();
    }

    @Tool(description = "Get APIs filtered by traffic status: SPIKE, WARNING, NORMAL, DROP, "
            + "NEW (first seen in the newest report), or REMOVED (missing from the newest report).")
    public List<ApiAnalysisResponse> getApisByStatus(
            @ToolParam(description = "Traffic status: SPIKE, WARNING, NORMAL, DROP, NEW, or REMOVED") String status) {
        log.debug("AI tool invoked: getApisByStatus(status='{}')", status);
        return spikeAnalysisService.getApisByStatus(status);
    }

    @Tool(description = "Get all APIs whose latest failure rate is greater than 50 percent.")
    public List<ApiAnalysisResponse> getHighFailureApis() {
        log.debug("AI tool invoked: getHighFailureApis()");
        return spikeAnalysisService.getHighFailureApis();
    }

    @Tool(description = "Get the top N busiest APIs sorted by highest latest invocation count.")
    public List<ApiAnalysisResponse> getTopInvokedApis(
            @ToolParam(description = "Number of top APIs to return, e.g. 5") int limit) {
        log.debug("AI tool invoked: getTopInvokedApis(limit={})", limit);
        return spikeAnalysisService.getTopInvokedApis(limit);
    }

    @Tool(description = "Get the slowest API records sorted by highest average response time in milliseconds.")
    public List<ApiDataResponse> getSlowestApis(
            @ToolParam(description = "Number of slowest records to return, e.g. 5") int limit) {
        log.debug("AI tool invoked: getSlowestApis(limit={})", limit);
        return spikeAnalysisService.getSlowestApis(limit);
    }

    @Tool(description = "Get all stored API metrics belonging to a specific microservice name.")
    public List<ApiDataResponse> getMetricsByService(
            @ToolParam(description = "Microservice name, e.g. sdpco-cust-profile-mgmt-svc-v2") String serviceName) {
        log.debug("AI tool invoked: getMetricsByService(serviceName='{}')", serviceName);
        return spikeAnalysisService.getMetricsByService(serviceName);
    }

    @Tool(description = "Get all API metrics recorded on a specific date in YYYY-MM-DD format.")
    public List<ApiDataResponse> getMetricsByDate(
            @ToolParam(description = "Date in YYYY-MM-DD format, e.g. 2026-12-01") String reportDate) {
        log.debug("AI tool invoked: getMetricsByDate(reportDate='{}')", reportDate);
        return spikeAnalysisService.getMetricsByDate(LocalDate.parse(reportDate.trim()));
    }

    @Tool(description = "List all distinct microservice names currently monitored in the database.")
    public List<String> getAllServiceNames() {
        log.debug("AI tool invoked: getAllServiceNames()");
        return spikeAnalysisService.getAllServiceNames();
    }

    @Tool(description = "Get the latest 30 reports, newest first (invocations, failure rate, response time) "
            + "for one specific service and API.")
    public List<ApiTrendPointResponse> getApiTrend(
            @ToolParam(description = "Service name, for example sdpco-cust-profile-mgmt-svc-v2") String serviceName,
            @ToolParam(description = "API name, for example retrieveCustomerProfile") String apiName) {
        log.debug("AI tool invoked: getApiTrend(serviceName='{}', apiName='{}')", serviceName, apiName);
        return spikeAnalysisService.getApiTrend(serviceName, apiName);
    }
}
