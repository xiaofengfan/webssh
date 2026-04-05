package com.krm.monitor.filecommon.repository;

import com.krm.monitor.filecommon.model.DaemonLog;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Date;
import java.util.List;

@Repository
public interface DaemonLogRepository extends JpaRepository<DaemonLog, Long> {

    List<DaemonLog> findByServiceIdOrderByLogTimeDesc(Long serviceId);

    List<DaemonLog> findByServiceIdAndLogTypeOrderByLogTimeDesc(Long serviceId, String logType);

    @Query("SELECT d FROM DaemonLog d WHERE d.logLevel = :logLevel ORDER BY d.logTime DESC")
    List<DaemonLog> findByLogLevel(@Param("logLevel") String logLevel);

    @Query("SELECT d FROM DaemonLog d WHERE d.logLevel = :logLevel ORDER BY d.logTime DESC")
    List<DaemonLog> findByLogLevelWithLimit(@Param("logLevel") String logLevel, Pageable pageable);

    List<DaemonLog> findByLogTypeOrderByLogTimeDesc(String logType);

    Page<DaemonLog> findByLogTypeOrderByLogTimeDesc(String logType, Pageable pageable);

    Page<DaemonLog> findByServiceIdOrderByLogTimeDesc(Long serviceId, Pageable pageable);

    @Query("SELECT d FROM DaemonLog d WHERE d.logTime BETWEEN :startTime AND :endTime ORDER BY d.logTime DESC")
    List<DaemonLog> findByTimeRange(@Param("startTime") Date startTime, @Param("endTime") Date endTime);

    @Query("SELECT d FROM DaemonLog d WHERE d.serviceId = :serviceId AND d.logTime BETWEEN :startTime AND :endTime ORDER BY d.logTime DESC")
    List<DaemonLog> findByServiceIdAndTimeRange(@Param("serviceId") Long serviceId, @Param("startTime") Date startTime, @Param("endTime") Date endTime);

    @Query("SELECT COUNT(d) FROM DaemonLog d WHERE d.logLevel = :logLevel")
    long countByLogLevel(@Param("logLevel") String logLevel);

    @Query("SELECT COUNT(d) FROM DaemonLog d WHERE d.serviceId = :serviceId AND d.logLevel = :logLevel")
    long countByServiceIdAndLogLevel(@Param("serviceId") Long serviceId, @Param("logLevel") String logLevel);

    @Query("SELECT COUNT(d) FROM DaemonLog d WHERE d.logType = :logType")
    long countByLogType(@Param("logType") String logType);

    @Query("SELECT d.logType, COUNT(d) FROM DaemonLog d GROUP BY d.logType")
    List<Object[]> countGroupByLogType();

    @Query("SELECT d.logLevel, COUNT(d) FROM DaemonLog d GROUP BY d.logLevel")
    List<Object[]> countGroupByLogLevel();
}