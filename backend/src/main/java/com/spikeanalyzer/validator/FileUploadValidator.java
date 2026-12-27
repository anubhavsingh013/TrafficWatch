package com.spikeanalyzer.validator;

import com.spikeanalyzer.constants.AppConstants;
import com.spikeanalyzer.exception.BadRequestException;
import com.spikeanalyzer.repository.UploadedFileRepository;
import java.time.LocalDateTime;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

@Component
public class FileUploadValidator {

    @Autowired
    private UploadedFileRepository uploadedFileRepository;

    public void validateFile(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new BadRequestException("Uploaded file must not be empty.");
        }
        String fileName = file.getOriginalFilename();
        if (fileName == null || !fileName.contains(".")) {
            throw new BadRequestException("File must have a valid extension (.csv, .json, .xls, .xlsx).");
        }
        String extension = extractExtension(fileName);
        if (!AppConstants.SUPPORTED_EXTENSIONS.contains(extension)) {
            throw new BadRequestException("Unsupported file format: ." + extension
                    + ". Allowed formats: csv, json, xls, xlsx.");
        }
    }

    public void validateReportTime(LocalDateTime reportTime) {
        if (reportTime == null) {
            throw new BadRequestException(AppConstants.REPORT_TIME_REQUIRED);
        }
        if (reportTime.isAfter(LocalDateTime.now())) {
            throw new BadRequestException("Report time cannot be in the future.");
        }
    }

    public void validateNotAlreadyUploaded(String fileName) {
        if (uploadedFileRepository.existsByFileName(fileName)) {
            throw new BadRequestException("File '" + fileName + "' has already been uploaded.");
        }
    }

    public String extractExtension(String fileName) {
        int lastDot = fileName.lastIndexOf('.');
        return fileName.substring(lastDot + 1).toLowerCase();
    }
}
