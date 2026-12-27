package com.spikeanalyzer.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;

import com.spikeanalyzer.constants.AppConstants;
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
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Limit;

@ExtendWith(MockitoExtension.class)
class SpikeAnalysisServiceTest {

    private static final LocalDateTime EARLIER = LocalDateTime.of(2026, 12, 18, 15, 30);
    private static final LocalDateTime LATEST = LocalDateTime.of(2026, 12, 18, 16, 0);

    @Mock
    private ApiDataRepository repository;

    @Spy
    private SpikeAnalysisValidator validator = new SpikeAnalysisValidator();

    @InjectMocks
    private SpikeAnalysisService service;

    private ApiData row(String serviceName, String apiName, Double failureRate, Long invocations) {
        return new ApiData(LATEST, serviceName, apiName, failureRate, null, null, invocations);
    }

    private ApiBaseline baseline(String serviceName, String apiName, double average) {
        return new ApiBaseline(serviceName, apiName, average, 1L, EARLIER, 2.0, 120.0);
    }

    private void mockLatestReport(List<ApiData> rows, List<ApiBaseline> baselines) {
        when(repository.findLatestReportTime()).thenReturn(Optional.of(LATEST));
        when(repository.findByReportTime(LATEST)).thenReturn(rows);
        when(repository.findBaselinesBefore(LATEST)).thenReturn(baselines);
    }

    @Test
    void analyzeAllApis_Test() {
        mockLatestReport(
                List.of(row("svc-a", "BCC", 60.0, 60000L), row("svc-b", "CNUM", 1.0, 60000L)),
                List.of(baseline("svc-a", "BCC", 20000.0), baseline("svc-c", "DYD", 100.0)));

        List<ApiAnalysisResponse> results = service.analyzeAllApis();
        assertEquals(3, results.size());

        ApiAnalysisResponse spikeApi = results.get(0);
        assertEquals("BCC", spikeApi.getApiName());
        assertEquals(20000.0, spikeApi.getHistoricalAvgInvocations());
        assertEquals(200.0, spikeApi.getDeltaPercent());
        assertEquals(AppConstants.STATUS_SPIKE, spikeApi.getStatus());
        assertEquals(2, spikeApi.getDataPoints());
        assertEquals(2.0, spikeApi.getBaselineFailureRate());
        assertEquals(120.0, spikeApi.getBaselineResponseTimeMs());
        assertTrue(spikeApi.isHighFailure());

        ApiAnalysisResponse newApi = results.get(1);
        assertEquals("CNUM", newApi.getApiName());
        assertEquals(AppConstants.STATUS_NEW, newApi.getStatus());
        assertFalse(newApi.isHighFailure());

        ApiAnalysisResponse removedApi = results.get(2);
        assertEquals("DYD", removedApi.getApiName());
        assertEquals(AppConstants.STATUS_REMOVED, removedApi.getStatus());
        assertEquals(EARLIER, removedApi.getLatestReportTime());
        assertEquals(0L, removedApi.getLatestInvocations());
        assertEquals(-100.0, removedApi.getDeltaPercent());
    }

    @Test
    void analyzeAllApis_FirstReport_Test() {
        mockLatestReport(List.of(row("svc-a", "BCC", 0.0, 60000L)), List.of());
        ApiAnalysisResponse result = service.analyzeAllApis(LATEST).get(0);
        assertEquals(AppConstants.STATUS_NORMAL, result.getStatus());
        assertEquals(60000.0, result.getHistoricalAvgInvocations());
        assertEquals(1, service.analyzeAllApis(null).size());

        when(repository.findLatestReportTime()).thenReturn(Optional.empty());
        assertTrue(service.analyzeAllApis().isEmpty());
    }

    @Test
    void analyzeAllApis_ZeroBaseline_Test() {
        mockLatestReport(
                List.of(row("svc-a", "FLOODED", 0.0, 60000L), row("svc-a", "SILENT", 0.0, 0L)),
                List.of(baseline("svc-a", "FLOODED", 0.0), baseline("svc-a", "SILENT", 0.0)));

        List<ApiAnalysisResponse> results = service.analyzeAllApis();
        assertEquals(AppConstants.STATUS_SPIKE, results.get(0).getStatus());
        assertEquals(AppConstants.STATUS_NORMAL, results.get(1).getStatus());
    }

    @Test
    void getDashboardSummary_Test() {
        mockLatestReport(
                List.of(row("svc-a", "A1", 55.0, 70000L), row("svc-b", "A2", 0.0, 20L)),
                List.of(baseline("svc-a", "A1", 20000.0), baseline("svc-b", "A2", 1000.0)));

        DashboardSummaryResponse summary = service.getDashboardSummary(null);
        assertEquals(2, summary.getTotalApis());
        assertEquals(1, summary.getSpikeCount());
        assertEquals(1, summary.getDropCount());
        assertEquals(1, summary.getHighFailureCount());
        assertEquals(70020L, summary.getTotalLatestInvocations());
    }

    @Test
    void getApiTrend_Test() {
        Limit limit = Limit.of(AppConstants.HISTORY_LIMIT);
        when(repository.findByServiceNameAndApiNameOrderByReportTimeDesc("svc-a", "BCC", limit))
                .thenReturn(List.of(row("svc-a", "BCC", 2.0, 150L), row("svc-a", "BCC", 0.0, 100L)));

        List<ApiTrendPointResponse> trend = service.getApiTrend("svc-a", "BCC");
        assertEquals(2, trend.size());
        assertEquals(150L, trend.get(0).getInvocationCount());

        when(repository.findByServiceNameAndApiNameOrderByReportTimeDesc("svc-x", "NONE", limit))
                .thenReturn(List.of());
        assertThrows(ResourceNotFoundException.class, () -> service.getApiTrend("svc-x", "NONE"));
    }

    @Test
    void getApisByStatus_Test() {
        mockLatestReport(
                List.of(row("svc-a", "A1", 0.0, 80000L)), List.of(baseline("svc-a", "A1", 20000.0)));

        assertEquals(1, service.getApisByStatus("spike").size());
        assertEquals(0, service.getApisByStatus(AppConstants.STATUS_DROP).size());
    }

    @Test
    void getHighFailureApis_Test() {
        mockLatestReport(
                List.of(row("svc-a", "A1", 75.0, 100L), row("svc-b", "A2", 5.0, 100L)), List.of());

        List<ApiAnalysisResponse> result = service.getHighFailureApis();
        assertEquals(1, result.size());
        assertEquals("A1", result.get(0).getApiName());
    }

    @Test
    void getTopInvokedApis_Test() {
        mockLatestReport(
                List.of(row("svc-a", "A1", 0.0, 100L), row("svc-b", "A2", 0.0, 9000L)), List.of());

        List<ApiAnalysisResponse> top = service.getTopInvokedApis(1);
        assertEquals(1, top.size());
        assertEquals("A2", top.get(0).getApiName());
    }

    @Test
    void getSlowestApis_Test() {
        ApiData slow = new ApiData(LATEST, "svc-a", "A1", 0.0, 450.5, null, 100L);
        when(repository.findByAvgResponseTimeMsIsNotNullOrderByAvgResponseTimeMsDesc(
                Limit.of(AppConstants.DEFAULT_RESULT_LIMIT))).thenReturn(List.of(slow));

        List<ApiDataResponse> slowest = service.getSlowestApis(0);
        assertEquals(1, slowest.size());
        assertEquals("A1", slowest.get(0).getApiName());
    }

    @Test
    void getMetricsByService_Test() {
        when(repository.findByServiceName("svc-a")).thenReturn(List.of(row("svc-a", "BCC", 0.0, 115L)));

        List<ApiDataResponse> result = service.getMetricsByService("svc-a");
        assertEquals(1, result.size());
        assertEquals("BCC", result.get(0).getApiName());
    }

    @Test
    void getMetricsByDate_Test() {
        LocalDate date = LATEST.toLocalDate();
        when(repository.findByReportTimeGreaterThanEqualAndReportTimeLessThan(
                date.atStartOfDay(), date.plusDays(1).atStartOfDay()))
                .thenReturn(List.of(row("svc-a", "BCC", 0.0, 115L)));

        List<ApiDataResponse> result = service.getMetricsByDate(date);
        assertEquals(1, result.size());
        assertEquals(LATEST, result.get(0).getReportTime());
    }

    @Test
    void getAllServiceNames_Test() {
        when(repository.findServiceNames()).thenReturn(List.of("svc-a", "svc-b"));
        assertEquals(List.of("svc-a", "svc-b"), service.getAllServiceNames());
    }

    @Test
    void classifyStatus_Test() {
        assertEquals(AppConstants.STATUS_SPIKE, service.classifyStatus(200.0, 60000L, 20000.0));
        assertEquals(AppConstants.STATUS_WARNING, service.classifyStatus(300.0, 40000L, 10000.0));
        assertEquals(AppConstants.STATUS_WARNING, service.classifyStatus(50.0, 15000L, 10000.0));
        assertEquals(AppConstants.STATUS_NORMAL, service.classifyStatus(80.0, 9000L, 5000.0));
        assertEquals(AppConstants.STATUS_NORMAL, service.classifyStatus(49.0, 14900L, 10000.0));
        assertEquals(AppConstants.STATUS_DROP, service.classifyStatus(-50.0, 500L, 1000.0));
        assertEquals(AppConstants.STATUS_DROP, service.classifyStatus(-100.0, 0L, 1000.0));
        assertEquals(AppConstants.STATUS_NORMAL, service.classifyStatus(-90.0, 90L, 900.0));
        assertEquals(AppConstants.STATUS_NORMAL, service.classifyStatus(-49.0, 5100L, 10000.0));
        assertEquals(AppConstants.STATUS_NORMAL, service.classifyStatus(0.0, 10000L, 10000.0));
    }

    @Test
    void getAvailableReportTimes_Test() {
        when(repository.findReportTimes()).thenReturn(List.of(LATEST, EARLIER));
        assertEquals(List.of(LATEST, EARLIER), service.getAvailableReportTimes());
    }
}
