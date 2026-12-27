package com.spikeanalyzer.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.when;

import com.spikeanalyzer.dto.ApiAnalysisResponse;
import com.spikeanalyzer.dto.ApiDataResponse;
import com.spikeanalyzer.dto.ApiTrendPointResponse;
import com.spikeanalyzer.dto.DashboardSummaryResponse;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ApiAnalysisToolsTest {

    @Mock
    private SpikeAnalysisService spikeAnalysisService;

    @InjectMocks
    private ApiAnalysisTools tools;

    @Test
    void getDashboardSummary_Test() {
        DashboardSummaryResponse summary = new DashboardSummaryResponse(2, 1, 0, 1, 0, 0, 370L);
        when(spikeAnalysisService.getDashboardSummary(null)).thenReturn(summary);
        assertSame(summary, tools.getDashboardSummary());
    }

    @Test
    void getAllApiAnalysis_Test() {
        List<ApiAnalysisResponse> analyses = List.of();
        when(spikeAnalysisService.analyzeAllApis()).thenReturn(analyses);
        assertSame(analyses, tools.getAllApiAnalysis());
    }

    @Test
    void getApisByStatus_Test() {
        List<ApiAnalysisResponse> spikes = List.of();
        when(spikeAnalysisService.getApisByStatus("spike")).thenReturn(spikes);
        assertSame(spikes, tools.getApisByStatus("spike"));
    }

    @Test
    void getHighFailureApis_Test() {
        List<ApiAnalysisResponse> highFailures = List.of();
        when(spikeAnalysisService.getHighFailureApis()).thenReturn(highFailures);
        assertSame(highFailures, tools.getHighFailureApis());
    }

    @Test
    void getTopInvokedApis_Test() {
        List<ApiAnalysisResponse> top = List.of();
        when(spikeAnalysisService.getTopInvokedApis(5)).thenReturn(top);
        assertSame(top, tools.getTopInvokedApis(5));
    }

    @Test
    void getSlowestApis_Test() {
        List<ApiDataResponse> slowest = List.of();
        when(spikeAnalysisService.getSlowestApis(5)).thenReturn(slowest);
        assertSame(slowest, tools.getSlowestApis(5));
    }

    @Test
    void getMetricsByService_Test() {
        List<ApiDataResponse> metrics = List.of();
        when(spikeAnalysisService.getMetricsByService("svc-a")).thenReturn(metrics);
        assertSame(metrics, tools.getMetricsByService("svc-a"));
    }

    @Test
    void getMetricsByDate_Test() {
        LocalDate date = LocalDate.of(2026, 12, 1);
        List<ApiDataResponse> metrics = List.of();
        when(spikeAnalysisService.getMetricsByDate(date)).thenReturn(metrics);
        assertSame(metrics, tools.getMetricsByDate("2026-12-01"));
    }

    @Test
    void getAllServiceNames_Test() {
        List<String> services = List.of("svc-a", "svc-b");
        when(spikeAnalysisService.getAllServiceNames()).thenReturn(services);
        assertEquals(services, tools.getAllServiceNames());
    }

    @Test
    void getApiTrend_Test() {
        List<ApiTrendPointResponse> trend = List.of();
        when(spikeAnalysisService.getApiTrend("svc-a", "BCC")).thenReturn(trend);
        assertSame(trend, tools.getApiTrend("svc-a", "BCC"));
    }
}
