package com.spikeanalyzer.parser;

import com.spikeanalyzer.constants.AppConstants;
import com.spikeanalyzer.dto.ApiDataRequest;
import com.spikeanalyzer.exception.FileProcessingException;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.DataFormatter;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.usermodel.WorkbookFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

@Component
public class ExcelReportParser implements ReportFileParser {

    private final DataFormatter formatter = new DataFormatter();

    @Override
    public boolean supports(String extension) {
        return AppConstants.XLS_EXTENSION.equalsIgnoreCase(extension)
                || AppConstants.XLSX_EXTENSION.equalsIgnoreCase(extension);
    }

    @Override
    public List<ApiDataRequest> parse(MultipartFile file) {
        List<ApiDataRequest> rows = new ArrayList<>();
        try (Workbook workbook = WorkbookFactory.create(file.getInputStream())) {
            Sheet sheet = workbook.getSheetAt(0);
            for (int i = 1; i <= sheet.getLastRowNum(); i++) {
                Row row = sheet.getRow(i);
                if (row != null) {
                    rows.add(mapRow(row));
                }
            }
            return rows;
        } catch (IOException ex) {
            throw new FileProcessingException("Failed to parse Excel file: " + ex.getMessage(), ex);
        }
    }

    private ApiDataRequest mapRow(Row row) {
        return new ApiDataRequest(
                null,
                ReportValueParser.clean(cellText(row.getCell(1))),
                ReportValueParser.clean(cellText(row.getCell(2))),
                ReportValueParser.parsePercentage(cellText(row.getCell(3))),
                ReportValueParser.parseResponseTimeMs(cellText(row.getCell(4))),
                ReportValueParser.parseLong(cellText(row.getCell(5))),
                ReportValueParser.parseLong(cellText(row.getCell(6)))
        );
    }

    private String cellText(Cell cell) {
        if (cell == null) {
            return null;
        }
        return formatter.formatCellValue(cell);
    }
}
