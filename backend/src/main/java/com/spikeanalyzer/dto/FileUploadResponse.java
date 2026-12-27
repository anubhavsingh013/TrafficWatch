package com.spikeanalyzer.dto;

import lombok.Getter;

@Getter
public class FileUploadResponse {

    private final String fileName;
    private final int totalRows;
    private final int insertedCount;
    private final int skippedDuplicateCount;
    private final int invalidRowCount;
    private final int otherServiceCount;

    public FileUploadResponse(
            String fileName,
            int totalRows,
            int insertedCount,
            int skippedDuplicateCount,
            int invalidRowCount,
            int otherServiceCount) {
        this.fileName = fileName;
        this.totalRows = totalRows;
        this.insertedCount = insertedCount;
        this.skippedDuplicateCount = skippedDuplicateCount;
        this.invalidRowCount = invalidRowCount;
        this.otherServiceCount = otherServiceCount;
    }
}
