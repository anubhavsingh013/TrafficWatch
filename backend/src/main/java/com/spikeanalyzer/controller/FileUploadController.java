package com.spikeanalyzer.controller;

import com.spikeanalyzer.dto.FileUploadResponse;
import com.spikeanalyzer.service.FileUploadService;
import io.swagger.v3.oas.annotations.Operation;
import java.time.LocalDateTime;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/metrics")
public class FileUploadController {

    @Autowired
    private FileUploadService fileUploadService;

    @Operation(
            summary = "Upload an API metrics report",
            description = "Parses a CSV, JSON, XLS, or XLSX report and saves every row with the given reportTime, for example 2026-12-17T15:30. Only the configured services are saved. Returns 400 if the file was already uploaded."
    )
    @PostMapping(value = "/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<FileUploadResponse> uploadReport(
            @RequestParam("file") MultipartFile file,
            @RequestParam("reportTime") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime reportTime) {
        return ResponseEntity.ok(fileUploadService.uploadReport(file, reportTime));
    }
}
