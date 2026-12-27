package com.spikeanalyzer.parser;

import com.spikeanalyzer.exception.FileProcessingException;

public final class ReportValueParser {

    private ReportValueParser() {
    }

    public static Double parsePercentage(String raw) {
        String cleaned = clean(raw);
        if (cleaned == null) {
            return null;
        }
        return parseDoubleValue(cleaned.replace("%", "").trim());
    }

    public static Double parseResponseTimeMs(String raw) {
        String cleaned = clean(raw);
        if (cleaned == null) {
            return null;
        }
        String withoutUnit = cleaned.replace("milliseconds", "").replace("ms", "").trim();
        return parseDoubleValue(withoutUnit);
    }

    public static Long parseLong(String raw) {
        String cleaned = clean(raw);
        if (cleaned == null) {
            return null;
        }
        try {
            return Long.parseLong(cleaned.replace(",", "").trim());
        } catch (NumberFormatException ex) {
            throw new FileProcessingException("Invalid numeric value: " + raw, ex);
        }
    }

    public static String clean(String raw) {
        if (raw == null) {
            return null;
        }
        String trimmed = raw.trim();
        if (trimmed.isEmpty() || trimmed.equalsIgnoreCase("(null)") || trimmed.equalsIgnoreCase("null")) {
            return null;
        }
        return trimmed;
    }

    private static Double parseDoubleValue(String value) {
        String cleaned = clean(value);
        if (cleaned == null) {
            return null;
        }
        try {
            return Double.parseDouble(cleaned.replace(",", ""));
        } catch (NumberFormatException ex) {
            throw new FileProcessingException("Invalid decimal value: " + value, ex);
        }
    }
}
