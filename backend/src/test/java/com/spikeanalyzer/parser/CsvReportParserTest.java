package com.spikeanalyzer.parser;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import com.spikeanalyzer.dto.ApiDataRequest;
import java.nio.charset.StandardCharsets;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockMultipartFile;

class CsvReportParserTest {

    private final CsvReportParser parser = new CsvReportParser();

    @Test
    void parse_Test() {
        String csv = """
                @timestamp per month,Service Name,API Name,Failure Rate,Response Time (AVG),Count of Failures,Count of Invocation
                12/1/2026,svc-a,API-1,14.52%,41.87 milliseconds ms,72,"269,298"
                "2026-12-01","svc-b","(blank)","0.00%","(null) ms","(null)",1
                """;
        MockMultipartFile file = new MockMultipartFile(
                "file", "report.csv", "text/csv", csv.getBytes(StandardCharsets.UTF_8));

        List<ApiDataRequest> rows = parser.parse(file);

        assertEquals(2, rows.size());
        ApiDataRequest first = rows.get(0);
        assertEquals("svc-a", first.getServiceName());
        assertEquals(14.52, first.getFailureRate());
        assertEquals(41.87, first.getAvgResponseTimeMs());
        assertEquals(72L, first.getFailureCount());
        assertEquals(269298L, first.getInvocationCount());

        ApiDataRequest second = rows.get(1);
        assertEquals("(blank)", second.getApiName());
        assertNull(second.getAvgResponseTimeMs());
        assertNull(second.getFailureCount());
    }
}
