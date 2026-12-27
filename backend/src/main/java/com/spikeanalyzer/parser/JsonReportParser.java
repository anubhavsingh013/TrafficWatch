package com.spikeanalyzer.parser;

import com.spikeanalyzer.constants.AppConstants;
import com.spikeanalyzer.dto.ApiDataRequest;
import com.spikeanalyzer.exception.FileProcessingException;
import java.io.IOException;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;

@Component
public class JsonReportParser implements ReportFileParser {

    @Autowired
    private ObjectMapper objectMapper;

    @Override
    public boolean supports(String extension) {
        return AppConstants.JSON_EXTENSION.equalsIgnoreCase(extension);
    }

    @Override
    public List<ApiDataRequest> parse(MultipartFile file) {
        try {
            return objectMapper.readValue(file.getInputStream(), new TypeReference<List<ApiDataRequest>>() {
            });
        } catch (IOException ex) {
            throw new FileProcessingException("Failed to parse JSON file: " + ex.getMessage(), ex);
        }
    }
}
