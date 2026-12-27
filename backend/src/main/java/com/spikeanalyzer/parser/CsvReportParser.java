package com.spikeanalyzer.parser;

import com.opencsv.CSVReader;
import com.opencsv.exceptions.CsvValidationException;
import com.spikeanalyzer.constants.AppConstants;
import com.spikeanalyzer.dto.ApiDataRequest;
import com.spikeanalyzer.exception.FileProcessingException;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

@Component
public class CsvReportParser implements ReportFileParser {

    @Override
    public boolean supports(String extension) {
        return AppConstants.CSV_EXTENSION.equalsIgnoreCase(extension);
    }

    @Override
    public List<ApiDataRequest> parse(MultipartFile file) {
        List<ApiDataRequest> rows = new ArrayList<>();
        try (CSVReader reader = new CSVReader(
                new InputStreamReader(file.getInputStream(), StandardCharsets.UTF_8))) {
            reader.readNext();
            String[] line = reader.readNext();
            while (line != null) {
                if (line.length >= AppConstants.REPORT_COLUMN_COUNT) {
                    rows.add(mapRow(line));
                }
                line = reader.readNext();
            }
            return rows;
        } catch (IOException | CsvValidationException ex) {
            throw new FileProcessingException("Failed to parse CSV file: " + ex.getMessage(), ex);
        }
    }

    private ApiDataRequest mapRow(String[] cols) {
        return new ApiDataRequest(
                null,
                ReportValueParser.clean(cols[1]),
                ReportValueParser.clean(cols[2]),
                ReportValueParser.parsePercentage(cols[3]),
                ReportValueParser.parseResponseTimeMs(cols[4]),
                ReportValueParser.parseLong(cols[5]),
                ReportValueParser.parseLong(cols[6])
        );
    }
}
