package com.spikeanalyzer.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.spikeanalyzer.dto.ApiDataRequest;
import com.spikeanalyzer.dto.FileUploadResponse;
import com.spikeanalyzer.entity.ApiData;
import com.spikeanalyzer.parser.ReportFileParser;
import com.spikeanalyzer.repository.ApiDataRepository;
import com.spikeanalyzer.repository.UploadedFileRepository;
import com.spikeanalyzer.validator.ApiDataValidator;
import com.spikeanalyzer.validator.FileUploadValidator;
import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.util.ReflectionTestUtils;

@ExtendWith(MockitoExtension.class)
class FileUploadServiceTest {

    @Mock
    private ReportFileParser csvParser;

    @Mock
    private ApiDataRepository repository;

    @Mock
    private UploadedFileRepository uploadedFileRepository;

    @Spy
    private ApiDataValidator dataValidator = new ApiDataValidator();

    @Spy
    private FileUploadValidator fileValidator = new FileUploadValidator();

    @InjectMocks
    private FileUploadService service;

    @BeforeEach
    void setUp() {
        ReflectionTestUtils.setField(fileValidator, "uploadedFileRepository", uploadedFileRepository);
        ReflectionTestUtils.setField(service, "parsers", List.of(csvParser));
    }

    @Test
    void uploadReport_Test() {
        MockMultipartFile file = new MockMultipartFile(
                "file", "daily.csv", "text/csv", "sample".getBytes());
        LocalDateTime reportTime = LocalDateTime.of(2026, 12, 17, 15, 30);

        ApiDataRequest fresh = new ApiDataRequest(null, "sdpco-a", "API-1", 0.0, null, null, 115L);
        ApiDataRequest inFileDup = new ApiDataRequest(null, "sdpco-a", "API-1", 0.0, null, null, 115L);
        ApiDataRequest dbDup = new ApiDataRequest(null, "sdpso-b", "API-2", 0.0, null, null, 94L);
        ApiDataRequest invalid = new ApiDataRequest(null, "", "API-3", 0.0, null, null, 10L);
        ApiDataRequest otherService = new ApiDataRequest(null, "sdpca-c", "API-4", 0.0, null, null, 50L);

        when(uploadedFileRepository.existsByFileName("daily.csv")).thenReturn(false);
        when(csvParser.supports("csv")).thenReturn(true);
        when(csvParser.parse(file)).thenReturn(List.of(fresh, inFileDup, dbDup, invalid, otherService));
        when(repository.findByReportTime(reportTime)).thenReturn(List.of(
                new ApiData(reportTime, "sdpso-b", "API-2", 0.0, null, null, 94L)));

        FileUploadResponse response = service.uploadReport(file, reportTime);

        assertEquals(reportTime, fresh.getReportTime());
        assertEquals("daily.csv", response.getFileName());
        assertEquals(5, response.getTotalRows());
        assertEquals(1, response.getInsertedCount());
        assertEquals(2, response.getSkippedDuplicateCount());
        assertEquals(1, response.getInvalidRowCount());
        assertEquals(1, response.getOtherServiceCount());
        verify(repository).saveAll(any());
        verify(uploadedFileRepository).save(any());
    }
}
