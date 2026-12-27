package com.spikeanalyzer.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import java.time.LocalDateTime;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(
        name = "api_data",
        uniqueConstraints = @UniqueConstraint(
                name = "uk_api_data_time_service_api",
                columnNames = {"report_time", "service_name", "api_name"}
        ),
        indexes = @Index(
                name = "idx_api_data_service_api_time",
                columnList = "service_name, api_name, report_time"
        )
)
@Getter
@Setter
public class ApiData {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "report_time", nullable = false)
    private LocalDateTime reportTime;

    @Column(name = "service_name", nullable = false)
    private String serviceName;

    @Column(name = "api_name", nullable = false)
    private String apiName;

    @Column(name = "failure_rate")
    private Double failureRate;

    @Column(name = "avg_response_time_ms")
    private Double avgResponseTimeMs;

    @Column(name = "failure_count")
    private Long failureCount;

    @Column(name = "invocation_count", nullable = false)
    private Long invocationCount;

    public ApiData() {
    }

    public ApiData( LocalDateTime reportTime, String serviceName, String apiName,Double failureRate,Double avgResponseTimeMs,Long failureCount,Long invocationCount) {
        this.reportTime = reportTime;
        this.serviceName = serviceName;
        this.apiName = apiName;
        this.failureRate = failureRate;
        this.avgResponseTimeMs = avgResponseTimeMs;
        this.failureCount = failureCount;
        this.invocationCount = invocationCount;
    }
}
