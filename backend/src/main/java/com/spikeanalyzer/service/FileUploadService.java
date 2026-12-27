package com.spikeanalyzer.service;

import com.spikeanalyzer.constants.AppConstants;
import com.spikeanalyzer.dto.ApiDataRequest;
import com.spikeanalyzer.dto.FileUploadResponse;
import com.spikeanalyzer.entity.ApiData;
import com.spikeanalyzer.entity.UploadedFile;
import com.spikeanalyzer.exception.BadRequestException;
import com.spikeanalyzer.parser.ReportFileParser;
import com.spikeanalyzer.repository.ApiDataRepository;
import com.spikeanalyzer.repository.UploadedFileRepository;
import com.spikeanalyzer.validator.ApiDataValidator;
import com.spikeanalyzer.validator.FileUploadValidator;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

@Service
public class FileUploadService {

    private static final Logger log = LoggerFactory.getLogger(FileUploadService.class);

    @Autowired
    private List<ReportFileParser> parsers;

    @Autowired
    private FileUploadValidator fileValidator;

    @Autowired
    private ApiDataValidator dataValidator;

    @Autowired
    private ApiDataRepository repository;

    @Autowired
    private UploadedFileRepository uploadedFileRepository;

    @Transactional
    public FileUploadResponse uploadReport(MultipartFile file, LocalDateTime reportTime) {
        fileValidator.validateFile(file);
        fileValidator.validateReportTime(reportTime);
        String fileName = file.getOriginalFilename().trim();
        log.info("Starting report upload for file='{}', reportTime={}", fileName, reportTime);
        fileValidator.validateNotAlreadyUploaded(fileName);

        String extension = fileValidator.extractExtension(fileName);
        ReportFileParser parser = null;
        for (ReportFileParser candidate : parsers) {
            if (candidate.supports(extension)) {
                parser = candidate;
            }
        }
        if (parser == null) {
            throw new BadRequestException("No parser available for extension: ." + extension);
        }
        List<ApiDataRequest> parsedRows = parser.parse(file);
        log.debug("Parsed {} rows from file='{}'", parsedRows.size(), fileName);

        FileUploadResponse response = persistUniqueRows(fileName, parsedRows, reportTime);
        uploadedFileRepository.save(new UploadedFile(fileName, LocalDateTime.now(), reportTime));
        log.info("Upload complete for file='{}': inserted={}, skippedDuplicates={}, invalid={}, otherServices={}",
                fileName, response.getInsertedCount(), response.getSkippedDuplicateCount(),
                response.getInvalidRowCount(), response.getOtherServiceCount());
        return response;
    }

    private FileUploadResponse persistUniqueRows(
            String fileName, List<ApiDataRequest> rows, LocalDateTime reportTime) {
        List<ApiData> rowsToSave = new ArrayList<>();
        Set<String> savedKeys = new HashSet<>();
        for (ApiData saved : repository.findByReportTime(reportTime)) {
            savedKeys.add(buildKey(saved.getServiceName(), saved.getApiName()));
        }
        int invalidCount = 0;
        int otherServiceCount = 0;
        int duplicateCount = 0;

        for (ApiDataRequest row : rows) {
            row.setReportTime(reportTime);
            if (!isValidRow(row)) {
                invalidCount++;
            } else if (!isMonitoredService(row)) {
                otherServiceCount++;
            } else if (!savedKeys.add(buildKey(row.getServiceName(), row.getApiName()))) {
                duplicateCount++;
            } else {
                rowsToSave.add(new ApiData(
                        reportTime, row.getServiceName().trim(), row.getApiName().trim(),
                        row.getFailureRate(), row.getAvgResponseTimeMs(),
                        row.getFailureCount(), row.getInvocationCount()));
            }
        }

        repository.saveAll(rowsToSave);
        return new FileUploadResponse(
                fileName, rows.size(), rowsToSave.size(), duplicateCount, invalidCount, otherServiceCount);
    }

    private boolean isValidRow(ApiDataRequest row) {
        try {
            dataValidator.validateCreateRequest(row);
            return true;
        } catch (BadRequestException ex) {
            return false;
        }
    }

    private boolean isMonitoredService(ApiDataRequest row) {
        String serviceName = row.getServiceName().trim().toLowerCase();
        for (String prefix : AppConstants.SERVICE_PREFIX) {
            if (serviceName.startsWith(prefix)) {
                return true;
            }
        }
        return false;
    }

    private String buildKey(String serviceName, String apiName) {
        return serviceName.trim() + AppConstants.KEY_SEPARATOR + apiName.trim();
    }
}
