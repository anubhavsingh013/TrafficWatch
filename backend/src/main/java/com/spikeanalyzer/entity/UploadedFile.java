package com.spikeanalyzer.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.LocalDateTime;
import lombok.Getter;

@Entity
@Table(name = "uploaded_file")
@Getter
public class UploadedFile {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "file_name", nullable = false, unique = true)
    private String fileName;

    @Column(name = "uploaded_at", nullable = false)
    private LocalDateTime uploadedAt;

    @Column(name = "report_time")
    private LocalDateTime reportTime;

    public UploadedFile() {
    }

    public UploadedFile(String fileName, LocalDateTime uploadedAt, LocalDateTime reportTime) {
        this.fileName = fileName;
        this.uploadedAt = uploadedAt;
        this.reportTime = reportTime;
    }
}
