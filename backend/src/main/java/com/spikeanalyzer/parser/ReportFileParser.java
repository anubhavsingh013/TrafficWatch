package com.spikeanalyzer.parser;

import com.spikeanalyzer.dto.ApiDataRequest;
import java.util.List;
import org.springframework.web.multipart.MultipartFile;

public interface ReportFileParser {

    boolean supports(String extension);

    List<ApiDataRequest> parse(MultipartFile file);
}
