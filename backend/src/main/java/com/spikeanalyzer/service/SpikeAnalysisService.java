package com.spikeanalyzer.service;

import static com.spikeanalyzer.constants.AppConstants.*;

import com.spikeanalyzer.dto.ApiAnalysisResponse;
import com.spikeanalyzer.dto.ApiBaseline;
import com.spikeanalyzer.dto.ApiDataResponse;
import com.spikeanalyzer.dto.ApiTrendPointResponse;
import com.spikeanalyzer.dto.DashboardSummaryResponse;
import com.spikeanalyzer.entity.ApiData;
import com.spikeanalyzer.exception.ResourceNotFoundException;
import com.spikeanalyzer.repository.ApiDataRepository;
import com.spikeanalyzer.validator.SpikeAnalysisValidator;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Limit;
import org.springframework.stereotype.Service;

@Service
public class SpikeAnalysisService {

    private static final Logger log = LoggerFactory.getLogger(SpikeAnalysisService.class);

    @Autowired
    private ApiDataRepository repository;

    @Autowired
    private SpikeAnalysisValidator validator;

    public List<ApiAnalysisResponse> analyzeAllApis() {
        Optional<LocalDateTime> latestReportTime = repository.findLatestReportTime();
        if (latestReportTime.isEmpty()) {
            return new ArrayList<>();
        }
        return analyzeAllApis(latestReportTime.get());
    }

    public List<ApiAnalysisResponse> analyzeAllApis(LocalDateTime reportTime) {
        if (reportTime == null) {
            return analyzeAllApis();
        }
        List<ApiData> rows = repository.findByReportTime(reportTime);
        Map<String, ApiBaseline> baselines = new HashMap<>();
        for (ApiBaseline baseline : repository.findBaselinesBefore(reportTime)) {
            baselines.put(buildKey(baseline.getServiceName(), baseline.getApiName()), baseline);
        }
        log.debug("Analyzing {} APIs against {} baselines (reportTime={})", rows.size(), baselines.size(), reportTime);

        List<ApiAnalysisResponse> results = new ArrayList<>();
        String statusWithoutBaseline = baselines.isEmpty() ? STATUS_NORMAL : STATUS_NEW;
        for (ApiData row : rows) {
            long invocations = row.getInvocationCount();
            double average = invocations;
            double deltaPercent = 0.0;
            String status = statusWithoutBaseline;
            int dataPoints = 1;
            Double baselineFailureRate = null;
            Double baselineResponseTime = null;

            ApiBaseline baseline = baselines.remove(buildKey(row.getServiceName(), row.getApiName()));
            if (baseline != null) {
                average = baseline.getAverageInvocations();
                deltaPercent = (invocations - average) / Math.max(average, MIN_BASELINE) * PERCENT;
                status = classifyStatus(deltaPercent, invocations, average);
                dataPoints = (int) baseline.getReportCount() + 1;
                baselineFailureRate = baseline.getAverageFailureRate();
                baselineResponseTime = baseline.getAverageResponseTimeMs();
            }
            boolean highFailure = row.getFailureRate() != null && row.getFailureRate() > HIGH_FAILURE_THRESHOLD;
            results.add(new ApiAnalysisResponse(
                    row.getServiceName(), row.getApiName(), reportTime, invocations,
                    roundTwoDecimals(average), roundTwoDecimals(deltaPercent), status,
                    row.getFailureRate(), highFailure, dataPoints,
                    row.getAvgResponseTimeMs(), baselineFailureRate, baselineResponseTime));
        }

        for (ApiBaseline removedApi : baselines.values()) {
            double average = removedApi.getAverageInvocations();
            double deltaPercent = average > 0 ? -PERCENT : 0.0;
            results.add(new ApiAnalysisResponse(
                    removedApi.getServiceName(), removedApi.getApiName(), removedApi.getLastSeen(), 0L,
                    roundTwoDecimals(average), deltaPercent, STATUS_REMOVED,
                    null, false, (int) removedApi.getReportCount(),
                    null, removedApi.getAverageFailureRate(), removedApi.getAverageResponseTimeMs()));
        }
        results.sort((first, second) -> Double.compare(second.getDeltaPercent(), first.getDeltaPercent()));
        return results;
    }

    public DashboardSummaryResponse getDashboardSummary(LocalDateTime reportTime) {
        List<ApiAnalysisResponse> apis = analyzeAllApis(reportTime);
        long spikes = 0;
        long warnings = 0;
        long normals = 0;
        long drops = 0;
        long highFailures = 0;
        long totalInvocations = 0;

        for (ApiAnalysisResponse api : apis) {
            totalInvocations += api.getLatestInvocations();
            if (api.isHighFailure()) {
                highFailures++;
            }
            switch (api.getStatus()) {
                case STATUS_SPIKE -> spikes++;
                case STATUS_WARNING -> warnings++;
                case STATUS_NORMAL -> normals++;
                case STATUS_DROP -> drops++;
            }
        }
        return new DashboardSummaryResponse(
                apis.size(), spikes, warnings, normals, drops, highFailures, totalInvocations);
    }

    public List<LocalDateTime> getAvailableReportTimes() {
        return repository.findReportTimes();
    }

    public List<ApiTrendPointResponse> getApiTrend(String serviceName, String apiName) {
        validator.validateServiceAndApi(serviceName, apiName);
        List<ApiData> history = repository.findByServiceNameAndApiNameOrderByReportTimeDesc(
                serviceName.trim(), apiName.trim(), Limit.of(HISTORY_LIMIT));
        if (history.isEmpty()) {
            throw new ResourceNotFoundException(
                    "No metrics found for service '" + serviceName + "' and API '" + apiName + "'.");
        }
        List<ApiTrendPointResponse> trend = new ArrayList<>();
        for (ApiData row : history) {
            trend.add(ApiTrendPointResponse.fromEntity(row));
        }
        return trend;
    }

    public List<ApiAnalysisResponse> getApisByStatus(String status) {
        validator.validateStatus(status);
        String requestedStatus = status.trim().toUpperCase();
        List<ApiAnalysisResponse> matchingApis = new ArrayList<>();
        for (ApiAnalysisResponse api : analyzeAllApis()) {
            if (api.getStatus().equals(requestedStatus)) {
                matchingApis.add(api);
            }
        }
        return matchingApis;
    }

    public List<ApiAnalysisResponse> getHighFailureApis() {
        List<ApiAnalysisResponse> failingApis = new ArrayList<>();
        for (ApiAnalysisResponse api : analyzeAllApis()) {
            if (api.isHighFailure()) {
                failingApis.add(api);
            }
        }
        failingApis.sort((first, second) ->
                Double.compare(second.getLatestFailureRate(), first.getLatestFailureRate()));
        return failingApis;
    }

    public List<ApiAnalysisResponse> getTopInvokedApis(int limit) {
        List<ApiAnalysisResponse> apis = analyzeAllApis();
        apis.sort((first, second) ->
                Long.compare(second.getLatestInvocations(), first.getLatestInvocations()));
        return apis.subList(0, Math.min(toSafeLimit(limit), apis.size()));
    }

    public List<ApiDataResponse> getSlowestApis(int limit) {
        return toResponses(repository.findByAvgResponseTimeMsIsNotNullOrderByAvgResponseTimeMsDesc(
                Limit.of(toSafeLimit(limit))));
    }

    public List<ApiDataResponse> getMetricsByService(String serviceName) {
        return toResponses(repository.findByServiceName(serviceName.trim()));
    }

    public List<ApiDataResponse> getMetricsByDate(LocalDate date) {
        return toResponses(repository.findByReportTimeGreaterThanEqualAndReportTimeLessThan(
                date.atStartOfDay(), date.plusDays(1).atStartOfDay()));
    }

    public List<String> getAllServiceNames() {
        return repository.findServiceNames();
    }

    public String classifyStatus(double deltaPercent, long invocations, double averageInvocations) {
        if (deltaPercent >= SPIKE_THRESHOLD && invocations >= SPIKE_MIN_INVOKATION) {
            return STATUS_SPIKE;
        }
        if (deltaPercent >= WARN_THRESHOLD && invocations >= WARN_MIN_INVOKATION) {
            return STATUS_WARNING;
        }
        if (deltaPercent <= -DROP_THRESHOLD && averageInvocations >= DROP_MIN_INVOKATION) {
            return STATUS_DROP;
        }
        return STATUS_NORMAL;
    }

    private List<ApiDataResponse> toResponses(List<ApiData> rows) {
        List<ApiDataResponse> responses = new ArrayList<>();
        for (ApiData row : rows) {
            responses.add(ApiDataResponse.fromEntity(row));
        }
        return responses;
    }

    private String buildKey(String serviceName, String apiName) {
        return serviceName + KEY_SEPARATOR + apiName;
    }

    private int toSafeLimit(int limit) {
        return limit > 0 ? limit : DEFAULT_RESULT_LIMIT;
    }

    private double roundTwoDecimals(double value) {
        return Math.round(value * ROUNDING_FACTOR) / ROUNDING_FACTOR;
    }
}
