package com.spikeanalyzer.validator;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

import com.spikeanalyzer.exception.BadRequestException;
import com.spikeanalyzer.repository.UploadedFileRepository;
import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockMultipartFile;

@ExtendWith(MockitoExtension.class)
class FileUploadValidatorTest {

    @Mock
    private UploadedFileRepository uploadedFileRepository;

    @InjectMocks
    private FileUploadValidator validator;

    @Test
    void validateFile_Test() {
        MockMultipartFile validCsv = new MockMultipartFile(
                "file", "report.csv", "text/csv", "header\nrow".getBytes());
        assertDoesNotThrow(() -> validator.validateFile(validCsv));

        MockMultipartFile validXlsx = new MockMultipartFile(
                "file", "report.xlsx", "application/octet-stream", "data".getBytes());
        assertDoesNotThrow(() -> validator.validateFile(validXlsx));

        assertThrows(BadRequestException.class, () -> validator.validateFile(null));

        MockMultipartFile empty = new MockMultipartFile("file", "report.csv", "text/csv", new byte[0]);
        assertThrows(BadRequestException.class, () -> validator.validateFile(empty));

        MockMultipartFile noExt = new MockMultipartFile("file", "report", "text/plain", "data".getBytes());
        assertThrows(BadRequestException.class, () -> validator.validateFile(noExt));

        MockMultipartFile badExt = new MockMultipartFile("file", "report.pdf", "application/pdf", "data".getBytes());
        assertThrows(BadRequestException.class, () -> validator.validateFile(badExt));
    }

    @Test
    void validateReportTime_Test() {
        LocalDateTime today = LocalDateTime.now();
        assertDoesNotThrow(() -> validator.validateReportTime(today.minusDays(1)));
        assertThrows(BadRequestException.class, () -> validator.validateReportTime(null));
        assertThrows(BadRequestException.class, () -> validator.validateReportTime(today.plusDays(2)));
    }

    @Test
    void validateNotAlreadyUploaded_Test() {
        when(uploadedFileRepository.existsByFileName("daily.csv")).thenReturn(false);
        assertDoesNotThrow(() -> validator.validateNotAlreadyUploaded("daily.csv"));

        when(uploadedFileRepository.existsByFileName("daily.csv")).thenReturn(true);
        assertThrows(BadRequestException.class, () -> validator.validateNotAlreadyUploaded("daily.csv"));
    }

    @Test
    void extractExtension_Test() {
        assertEquals("csv", validator.extractExtension("daily.CSV"));
        assertEquals("xlsx", validator.extractExtension("api.metrics.xlsx"));
    }
}
