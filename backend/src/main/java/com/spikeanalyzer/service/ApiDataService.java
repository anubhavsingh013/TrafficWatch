package com.spikeanalyzer.service;

import com.spikeanalyzer.constants.AppConstants;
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
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ApiDataService {

    private static final Logger log = LoggerFactory.getLogger(ApiDataService.class);

    @Autowired
    private ApiDataRepository repository;

    @Autowired
    private UploadedFileRepository uploadedFileRepository;

    @Autowired
    private ApiDataValidator validator;

    public ApiDataResponse createApiData(ApiDataRequest request) {
        validator.validateCreateRequest(request);
        boolean exists = repository.existsByReportTimeAndServiceNameAndApiName(
                request.getReportTime(), request.getServiceName().trim(), request.getApiName().trim());
        if (exists) {
            throw new BadRequestException("Metric record already exists for this time, service, and API.");
        }
        ApiData saved = repository.save(new ApiData(
                request.getReportTime(), request.getServiceName().trim(), request.getApiName().trim(),
                request.getFailureRate(), request.getAvgResponseTimeMs(),
                request.getFailureCount(), request.getInvocationCount()));
        log.info("Created API metric id={} for service='{}', api='{}', reportTime={}",
                saved.getId(), saved.getServiceName(), saved.getApiName(), saved.getReportTime());
        return ApiDataResponse.fromEntity(saved);
    }

    public List<ApiDataResponse> getAllApiData() {
        List<ApiDataResponse> responses = new ArrayList<>();
        for (ApiData row : repository.findAll()) {
            responses.add(ApiDataResponse.fromEntity(row));
        }
        return responses;
    }

    public ApiDataResponse getApiDataById(Long id) {
        validator.validateId(id);
        Optional<ApiData> row = repository.findById(id);
        if (row.isEmpty()) {
            throw new ResourceNotFoundException(AppConstants.METRIC_NOT_FOUND + id);
        }
        return ApiDataResponse.fromEntity(row.get());
    }

    public List<ReportSummaryResponse> getReports() {
        Map<LocalDateTime, List<String>> fileNamesByTime = new HashMap<>();
        for (UploadedFile file : uploadedFileRepository.findByReportTimeIsNotNull()) {
            fileNamesByTime.putIfAbsent(file.getReportTime(), new ArrayList<>());
            fileNamesByTime.get(file.getReportTime()).add(file.getFileName());
        }
        List<ReportSummaryResponse> reports = repository.findReportSummaries();
        for (ReportSummaryResponse report : reports) {
            report.setFileNames(fileNamesByTime.getOrDefault(report.getReportTime(), List.of()));
        }
        return reports;
    }

    public void deleteApiData(Long id) {
        validator.validateId(id);
        if (!repository.existsById(id)) {
            throw new ResourceNotFoundException(AppConstants.METRIC_NOT_FOUND + id);
        }
        repository.deleteById(id);
        log.info("Deleted API metric id={}", id);
    }

    @Transactional
    public void deleteByReportTime(LocalDateTime reportTime) {
        if (reportTime == null) {
            throw new BadRequestException(AppConstants.REPORT_TIME_REQUIRED);
        }
        if (!repository.existsByReportTime(reportTime)) {
            throw new ResourceNotFoundException("No metrics found for report time: " + reportTime);
        }
        long deleted = repository.deleteByReportTime(reportTime);
        uploadedFileRepository.deleteByReportTime(reportTime);
        log.info("Deleted {} API metrics for reportTime={}", deleted, reportTime);
    }

}
