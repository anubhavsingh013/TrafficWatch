package com.spikeanalyzer.controller;

import com.spikeanalyzer.dto.ApiDataRequest;
import com.spikeanalyzer.dto.ApiDataResponse;
import com.spikeanalyzer.dto.ReportSummaryResponse;
import com.spikeanalyzer.service.ApiDataService;
import io.swagger.v3.oas.annotations.Operation;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/metrics")
public class ApiDataController {

    @Autowired
    private ApiDataService service;

    @Operation(
            summary = "Create a single API metric record",
            description = "Saves one daily API metric entry into the database. Returns the saved record with its generated ID, or 400 if a duplicate already exists."
    )
    @PostMapping
    public ResponseEntity<ApiDataResponse> createApiData(@RequestBody ApiDataRequest request) {
        ApiDataResponse created = service.createApiData(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @Operation(
            summary = "List all API metric records",
            description = "Fetches every daily API metric stored in the database. Returns a list of all API usage, failure rate, and response time records."
    )
    @GetMapping
    public ResponseEntity<List<ApiDataResponse>> getAllApiData() {
        return ResponseEntity.ok(service.getAllApiData());
    }

    @Operation(
            summary = "List all uploaded reports",
            description = "Returns every saved report, newest first, with its report time, number of APIs, and uploaded file names."
    )
    @GetMapping("/reports")
    public ResponseEntity<List<ReportSummaryResponse>> getReports() {
        return ResponseEntity.ok(service.getReports());
    }

    @Operation(
            summary = "Get an API metric record by ID",
            description = "Looks up one specific API metric using its database ID. Returns the matching record, or 404 if no record exists with that ID."
    )
    @GetMapping("/{id}")
    public ResponseEntity<ApiDataResponse> getApiDataById(@PathVariable Long id) {
        return ResponseEntity.ok(service.getApiDataById(id));
    }

    @Operation(
            summary = "Delete an API metric record by ID",
            description = "Removes a single API metric record from the database using its ID. Returns 204 No Content on success, or 404 if not found."
    )
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteApiData(@PathVariable Long id) {
        service.deleteApiData(id);
        return ResponseEntity.noContent().build();
    }

    @Operation(
            summary = "Delete all API metrics for a report time",
            description = "Removes every API metric record and uploaded file entry for the given reportTime. Returns 204 No Content on success, or 404 if no data exists for that time."
    )
    @DeleteMapping
    public ResponseEntity<Void> deleteByReportTime(
            @RequestParam("reportTime") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime reportTime) {
        service.deleteByReportTime(reportTime);
        return ResponseEntity.noContent().build();
    }
}
