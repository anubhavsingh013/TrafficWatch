package com.spikeanalyzer.repository;

import com.spikeanalyzer.dto.ApiBaseline;
import com.spikeanalyzer.dto.ReportSummaryResponse;
import com.spikeanalyzer.entity.ApiData;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Limit;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface ApiDataRepository extends JpaRepository<ApiData, Long> {

    boolean existsByReportTimeAndServiceNameAndApiName(
            LocalDateTime reportTime, String serviceName, String apiName);

    boolean existsByReportTime(LocalDateTime reportTime);

    List<ApiData> findByServiceName(String serviceName);

    List<ApiData> findByReportTime(LocalDateTime reportTime);

    List<ApiData> findByReportTimeGreaterThanEqualAndReportTimeLessThan(LocalDateTime start, LocalDateTime end);

    List<ApiData> findByServiceNameAndApiNameOrderByReportTimeDesc(
            String serviceName, String apiName, Limit limit);

    List<ApiData> findByAvgResponseTimeMsIsNotNullOrderByAvgResponseTimeMsDesc(Limit limit);

    @Query("select distinct a.reportTime from ApiData a order by a.reportTime desc")
    List<LocalDateTime> findReportTimes();

    @Query("""
            select new com.spikeanalyzer.dto.ReportSummaryResponse(a.reportTime, count(a))
            from ApiData a
            group by a.reportTime
            order by a.reportTime desc
            """)
    List<ReportSummaryResponse> findReportSummaries();

    @Query("select max(a.reportTime) from ApiData a")
    Optional<LocalDateTime> findLatestReportTime();

    @Query("select distinct a.serviceName from ApiData a order by a.serviceName")
    List<String> findServiceNames();

    @Query("""
            select new com.spikeanalyzer.dto.ApiBaseline(
                a.serviceName, a.apiName, avg(a.invocationCount), count(a), max(a.reportTime),
                avg(a.failureRate), avg(a.avgResponseTimeMs))
            from ApiData a
            where a.reportTime < :reportTime
            group by a.serviceName, a.apiName
            """)
    List<ApiBaseline> findBaselinesBefore(@Param("reportTime") LocalDateTime reportTime);

    @Modifying
    @Query("delete from ApiData a where a.reportTime = :reportTime")
    int deleteByReportTime(@Param("reportTime") LocalDateTime reportTime);
}
