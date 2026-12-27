package com.spikeanalyzer.constants;

import java.util.List;
import java.util.Set;

public final class AppConstants {

    public static final String CHAT_RETRY_INSTRUCTION =
            "\n\nAnswer the question above using the real data. Reply in plain language that a non-technical person "
                    + "can understand. Do not include any tool name, function name, parameter, JSON, code, database detail, "
                    + "or backend logic. Do not explain how you found the answer. Give only the final answer.";
    public static final List<String> BLOCKED_REPLY_WORDS = List.of(
            "getDashboardSummary", "getAllApiAnalysis", "getApisByStatus", "getHighFailureApis",
            "getTopInvokedApis", "getSlowestApis", "getMetricsByService", "getMetricsByDate",
            "getAllServiceNames", "getApiTrend",
            "\"parameters\"", "\"arguments\"",
            "function call", "Function call", "tool call", "Tool call");
    public static final String CHAT_FALLBACK_REPLY =
            "Sorry, I can not answer that right now. Please try asking again in different way.";
    public static final String CHAT_UNAVAILABLE = "Agent is tired and is not available at the moment. Please try again later.";

    public static final String STATUS_SPIKE = "SPIKE";
    public static final String STATUS_WARNING = "WARNING";
    public static final String STATUS_NORMAL = "NORMAL";
    public static final String STATUS_DROP = "DROP";
    public static final String STATUS_NEW = "NEW";
    public static final String STATUS_REMOVED = "REMOVED";
    public static final Set<String> TRAFFIC_STATUSES = Set.of(
            STATUS_SPIKE, STATUS_WARNING, STATUS_NORMAL, STATUS_DROP, STATUS_NEW, STATUS_REMOVED);
    public static final List<String> SERVICE_PREFIX = List.of(
            "sdpco","sdpso","sdpba");


    public static final double PERCENT = 100.0;
    public static final double ROUNDING_FACTOR = 100.0;
    public static final double MIN_BASELINE = 1.0;
    public static final int DEFAULT_RESULT_LIMIT = 5;
    public static final int HISTORY_LIMIT = 30;
    public static final int SPIKE_THRESHOLD = 200;
    public static final int SPIKE_MIN_INVOKATION = 50000;
    public static final int WARN_THRESHOLD = 50;
    public static final int WARN_MIN_INVOKATION = 10000;
    public static final int DROP_THRESHOLD = 50;
    public static final int DROP_MIN_INVOKATION = 1000;
    public static final int HIGH_FAILURE_THRESHOLD = 50;
    public static final String KEY_SEPARATOR = "|";

    public static final String CSV_EXTENSION = "csv";
    public static final String JSON_EXTENSION = "json";
    public static final String XLS_EXTENSION = "xls";
    public static final String XLSX_EXTENSION = "xlsx";
    public static final Set<String> SUPPORTED_EXTENSIONS = Set.of(
            CSV_EXTENSION, JSON_EXTENSION, XLS_EXTENSION, XLSX_EXTENSION);
    public static final int REPORT_COLUMN_COUNT = 7;

    public static final String DEFAULT_ROLE = "USER";
    public static final int MIN_PASSWORD_LENGTH = 4;
    public static final int MAX_MESSAGE_LENGTH = 1000;
    public static final int MAX_STORED_MESSAGES = 10;


    public static final String SERVICE_NAME_REQUIRED = "Service name is required.";
    public static final String API_NAME_REQUIRED = "API name is required.";
    public static final String REPORT_TIME_REQUIRED = "Report time is required.";
    public static final String METRIC_NOT_FOUND = "API metric not found with id: ";

    private AppConstants() {
    }
}
