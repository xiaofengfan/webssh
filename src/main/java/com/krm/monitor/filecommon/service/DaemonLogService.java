package com.krm.monitor.filecommon.service;

import com.krm.monitor.filecommon.model.DaemonLog;
import com.krm.monitor.filecommon.model.AppService;

import java.util.Date;
import java.util.List;

public interface DaemonLogService {

    void logMonitor(Long serviceId, String serviceName, String message, String result);

    void logMonitor(AppService service, String message, String result);

    void logHandling(AppService service, String message, String result, String errorMessage);

    void logNotification(AppService service, String message, String result);

    void logRestart(AppService service, String message, String result, String errorMessage, Long duration);

    void logStatusChange(AppService service, String oldStatus, String newStatus);

    void logError(AppService service, String message, String errorMessage);

    void logDebug(AppService service, String message);

    List<DaemonLog> getLogsByServiceId(Long serviceId, int limit);

    List<DaemonLog> getLogsByServiceIdAndType(Long serviceId, String logType, int limit);

    List<DaemonLog> getLogsByLogType(String logType, int limit);

    List<DaemonLog> getRecentLogs(int limit);

    List<DaemonLog> getLogsByTimeRange(Date startTime, Date endTime);

    long countByLogLevel(String logLevel);

    long countByServiceIdAndLogLevel(Long serviceId, String logLevel);

    long countByLogType(String logType);

    List<Object[]> getLogStatistics();

    List<DaemonLog> getLogsByLogLevel(String logLevel, int limit);
}