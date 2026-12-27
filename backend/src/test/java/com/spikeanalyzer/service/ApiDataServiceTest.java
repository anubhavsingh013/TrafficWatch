package com.spikeanalyzer.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.spikeanalyzer.dto.ApiDataRequest;
import com.spikeanalyzer.dto.ApiDataResponse;
import com.spikeanalyzer.dto.ReportSummaryResponse;
import com.spikeanalyzer.entity.ApiData;
import com.spikeanalyzer.entity.UploadedFile;
import com.spikeanalyzer.exception.BadRequestException;
import com.spikeanalyzer.exception.ResourceNotFoundException;
import com.spikeanalyzer.repository.ApiDataRepository;
import com.spikeanalyzer.repository.UploadedFileRepository;
import com.spikeanalyzer.validator.ApiDataValidator;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ApiDataServiceTest {

    @Mock
    private ApiDataRepository repository;

    @Mock
    private UploadedFileRepository uploadedFileRepository;

    @Spy
    private ApiDataValidator validator = new ApiDataValidator();

    @InjectMocks
    private ApiDataService service;

    @Test
    void createApiData_Test() {
        LocalDateTime date = LocalDateTime.of(2026, 12, 1, 0, 0);
        ApiDataRequest request = new ApiDataRequest(
                date, "sdpca-boomerang-svc-v2", "BCC", 0.0, null, null, 115L);
        ApiData saved = new ApiData(date, "sdpca-boomerang-svc-v2", "BCC", 0.0, null, null, 115L);
        saved.setId(1L);

        when(repository.existsByReportTimeAndServiceNameAndApiName(date, "sdpca-boomerang-svc-v2", "BCC"))
                .thenReturn(false);
        when(repository.save(any(ApiData.class))).thenReturn(saved);

        ApiDataResponse response = service.createApiData(request);
        assertEquals(1L, response.getId());
        assertEquals("BCC", response.getApiName());
        assertEquals(115L, response.getInvocationCount());

        when(repository.existsByReportTimeAndServiceNameAndApiName(date, "sdpca-boomerang-svc-v2", "BCC"))
                .thenReturn(true);
        assertThrows(BadRequestException.class, () -> service.createApiData(request));
    }

    @Test
    void getAllApiData_Test() {
        ApiData entity = new ApiData(
                LocalDateTime.of(2026, 12, 1, 0, 0), "sdpca-cnum-svc-v2", "CNUM", 0.0, null, null, 114L);
        entity.setId(2L);
        when(repository.findAll()).thenReturn(List.of(entity));

        List<ApiDataResponse> results = service.getAllApiData();
        assertEquals(1, results.size());
        assertEquals("CNUM", results.get(0).getApiName());
    }

    @Test
    void getApiDataById_Test() {
        ApiData entity = new ApiData(
                LocalDateTime.of(2026, 12, 1, 0, 0), "sdpca-dyd-entity-svc-v2", "DYD", 0.0, null, null, 9185L);
        entity.setId(3L);
        when(repository.findById(3L)).thenReturn(Optional.of(entity));

        ApiDataResponse response = service.getApiDataById(3L);
        assertEquals(9185L, response.getInvocationCount());

        when(repository.findById(99L)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> service.getApiDataById(99L));
    }

    @Test
    void getReports_Test() {
        LocalDateTime withFile = LocalDateTime.of(2026, 12, 18, 16, 0);
        LocalDateTime withoutFile = LocalDateTime.of(2026, 12, 18, 15, 30);
        when(repository.findReportSummaries()).thenReturn(List.of(
                new ReportSummaryResponse(withFile, 213L), new ReportSummaryResponse(withoutFile, 212L)));
        when(uploadedFileRepository.findByReportTimeIsNotNull())
                .thenReturn(List.of(new UploadedFile("daily.csv", withFile, withFile)));

        List<ReportSummaryResponse> reports = service.getReports();
        assertEquals(2, reports.size());
        assertEquals(213L, reports.get(0).getApiCount());
        assertEquals(List.of("daily.csv"), reports.get(0).getFileNames());
        assertEquals(List.of(), reports.get(1).getFileNames());
    }

    @Test
    void deleteApiData_Test() {
        when(repository.existsById(1L)).thenReturn(true);
        service.deleteApiData(1L);
        verify(repository).deleteById(1L);

        when(repository.existsById(99L)).thenReturn(false);
        assertThrows(ResourceNotFoundException.class, () -> service.deleteApiData(99L));
    }

    @Test
    void deleteByReportTime_Test() {
        LocalDateTime reportTime = LocalDateTime.of(2026, 12, 18, 15, 30);
        when(repository.existsByReportTime(reportTime)).thenReturn(true);
        when(repository.deleteByReportTime(reportTime)).thenReturn(212);

        service.deleteByReportTime(reportTime);
        verify(repository).deleteByReportTime(reportTime);
        verify(uploadedFileRepository).deleteByReportTime(reportTime);

        when(repository.existsByReportTime(reportTime)).thenReturn(false);
        assertThrows(ResourceNotFoundException.class, () -> service.deleteByReportTime(reportTime));
        assertThrows(BadRequestException.class, () -> service.deleteByReportTime(null));
    }
}
