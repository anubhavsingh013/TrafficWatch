package com.spikeanalyzer.repository;

import com.spikeanalyzer.entity.UploadedFile;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface UploadedFileRepository extends JpaRepository<UploadedFile, Long> {

    boolean existsByFileName(String fileName);

    List<UploadedFile> findByReportTimeIsNotNull();

    void deleteByReportTime(LocalDateTime reportTime);
}
