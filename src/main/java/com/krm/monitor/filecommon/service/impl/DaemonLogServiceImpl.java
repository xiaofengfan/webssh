package com.krm.monitor.filecommon.service.impl;

import com.krm.monitor.filecommon.model.DaemonLog;
import com.krm.monitor.filecommon.model.AppService;
import com.krm.monitor.filecommon.repository.DaemonLogRepository;
import com.krm.monitor.filecommon.service.DaemonLogService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.List;

@Service
public class DaemonLogServiceImpl implements DaemonLogService {

    private static final Logger logger = LoggerFactory.getLogger(DaemonLogServiceImpl.class);

    @Autowired
    private DaemonLogRepository daemonLogRepository;

    @Override
    @Async
    @Transactional
    public void logMonitor(Long serviceId, String serviceName, String message, String result) {
        DaemonLog log = new DaemonLog();
        log.setServiceId(serviceId);
        log.setServiceName(serviceName);
        log.setLogType(DaemonLog.LOG_TYPE_MONITOR);
        log.setLogContent(message);
        log.setResult(result);
        log.setLogTime(new Date());

        if ("success".equalsIgnoreCase(result)) {
            log.setLogLevel(DaemonLog.LOG_LEVEL_INFO);
        } else if ("failure".equalsIgnoreCase(result) || "timeout".equalsIgnoreCase(result)) {
            log.setLogLevel(DaemonLog.LOG_LEVEL_ERROR);
        } else {
            log.setLogLevel(DaemonLog.LOG_LEVEL_WARN);
        }

        daemonLogRepository.save(log);
        logger.info("[{}] Monitor: {}", serviceName, message);
    }

    @Override
    @Async
    @Transactional
    public void logMonitor(AppService service, String message, String result) {
        DaemonLog log = new DaemonLog();
        log.setServiceId(service.getId());
        log.setServiceName(service.getServiceName());
        log.setLogType(DaemonLog.LOG_TYPE_MONITOR);
        log.setLogContent(message);
        log.setResult(result);
        log.setLogTime(new Date());

        if ("success".equalsIgnoreCase(result)) {
            log.setLogLevel(DaemonLog.LOG_LEVEL_INFO);
        } else if ("failure".equalsIgnoreCase(result) || "timeout".equalsIgnoreCase(result)) {
            log.setLogLevel(DaemonLog.LOG_LEVEL_ERROR);
        } else {
            log.setLogLevel(DaemonLog.LOG_LEVEL_WARN);
        }

        daemonLogRepository.save(log);
        logger.info("[{}] Monitor: {}", service.getServiceName(), message);
    }

    @Override
    @Async
    @Transactional
    public void logHandling(AppService service, String message, String result, String errorMessage) {
        DaemonLog log = new DaemonLog();
        log.setServiceId(service.getId());
        log.setServiceName(service.getServiceName());
        log.setLogType(DaemonLog.LOG_TYPE_HANDLING);
        log.setLogContent(message);
        log.setResult(result);
        log.setErrorMessage(errorMessage);
        log.setLogTime(new Date());

        if (DaemonLog.RESULT_SUCCESS.equals(result)) {
            log.setLogLevel(DaemonLog.LOG_LEVEL_INFO);
        } else {
            log.setLogLevel(DaemonLog.LOG_LEVEL_ERROR);
        }

        daemonLogRepository.save(log);
        logger.info("[{}] Handling: {}", service.getServiceName(), message);
    }

    @Override
    @Async
    @Transactional
    public void logNotification(AppService service, String message, String result) {
        DaemonLog log = new DaemonLog();
        log.setServiceId(service.getId());
        log.setServiceName(service.getServiceName());
        log.setLogType(DaemonLog.LOG_TYPE_NOTIFICATION);
        log.setLogContent(message);
        log.setResult(result);
        log.setLogTime(new Date());
        log.setLogLevel(DaemonLog.LOG_LEVEL_INFO);

        daemonLogRepository.save(log);
        logger.info("[{}] Notification: {}", service.getServiceName(), message);
    }

    @Override
    @Async
    @Transactional
    public void logRestart(AppService service, String message, String result, String errorMessage, Long duration) {
        DaemonLog log = new DaemonLog();
        log.setServiceId(service.getId());
        log.setServiceName(service.getServiceName());
        log.setLogType(DaemonLog.LOG_TYPE_RESTART);
        log.setLogContent(message);
        log.setResult(result);
        log.setErrorMessage(errorMessage);
        log.setDuration(duration);
        log.setLogTime(new Date());

        if (DaemonLog.RESULT_SUCCESS.equals(result)) {
            log.setLogLevel(DaemonLog.LOG_LEVEL_INFO);
        } else {
            log.setLogLevel(DaemonLog.LOG_LEVEL_ERROR);
        }

        daemonLogRepository.save(log);
        logger.info("[{}] Restart: {} (duration: {}ms)", service.getServiceName(), message, duration);
    }

    @Override
    @Transactional
    public void logStatusChange(AppService service, String oldStatus, String newStatus) {
        DaemonLog log = new DaemonLog();
        log.setServiceId(service.getId());
        log.setServiceName(service.getServiceName());
        log.setLogType(DaemonLog.LOG_TYPE_STATUS_CHANGE);
        log.setLogContent(String.format("服务状态变更: %s -> %s", oldStatus, newStatus));
        log.setResult(DaemonLog.RESULT_SUCCESS);
        log.setLogTime(new Date());
        log.setLogLevel(DaemonLog.LOG_LEVEL_INFO);
        log.setAdditionalInfo(String.format("{\"oldStatus\":\"%s\",\"newStatus\":\"%s\"}", oldStatus, newStatus));

        daemonLogRepository.save(log);
        logger.info("[{}] Status changed: {} -> {}", service.getServiceName(), oldStatus, newStatus);
    }

    @Override
    @Async
    @Transactional
    public void logError(AppService service, String message, String errorMessage) {
        DaemonLog log = new DaemonLog();
        log.setServiceId(service.getId());
        log.setServiceName(service.getServiceName());
        log.setLogType(DaemonLog.LOG_TYPE_MONITOR);
        log.setLogContent(message);
        log.setErrorMessage(errorMessage);
        log.setResult(DaemonLog.RESULT_FAILURE);
        log.setLogTime(new Date());
        log.setLogLevel(DaemonLog.LOG_LEVEL_ERROR);

        daemonLogRepository.save(log);
        logger.error("[{}] Error: {}", service.getServiceName(), message, errorMessage);
    }

    @Override
    @Async
    @Transactional
    public void logDebug(AppService service, String message) {
        DaemonLog log = new DaemonLog();
        log.setServiceId(service.getId());
        log.setServiceName(service.getServiceName());
        log.setLogType(DaemonLog.LOG_TYPE_MONITOR);
        log.setLogContent(message);
        log.setResult(DaemonLog.RESULT_SUCCESS);
        log.setLogTime(new Date());
        log.setLogLevel(DaemonLog.LOG_LEVEL_DEBUG);

        daemonLogRepository.save(log);
        logger.debug("[{}] Debug: {}", service.getServiceName(), message);
    }

    @Override
    public List<DaemonLog> getLogsByServiceId(Long serviceId, int limit) {
        return daemonLogRepository.findByServiceIdOrderByLogTimeDesc(serviceId).stream().limit(limit).toList();
    }

    @Override
    public List<DaemonLog> getLogsByServiceIdAndType(Long serviceId, String logType, int limit) {
        return daemonLogRepository.findByServiceIdAndLogTypeOrderByLogTimeDesc(serviceId, logType).stream().limit(limit).toList();
    }

    @Override
    public List<DaemonLog> getLogsByLogType(String logType, int limit) {
        return daemonLogRepository.findByLogTypeOrderByLogTimeDesc(logType).stream().limit(limit).toList();
    }

    @Override
    public List<DaemonLog> getRecentLogs(int limit) {
        Page<DaemonLog> page = daemonLogRepository.findAll(PageRequest.of(0, limit, Sort.by(Sort.Direction.DESC, "logTime")));
        return page.getContent();
    }

    @Override
    public List<DaemonLog> getLogsByTimeRange(Date startTime, Date endTime) {
        return daemonLogRepository.findByTimeRange(startTime, endTime);
    }

    @Override
    public long countByLogLevel(String logLevel) {
        return daemonLogRepository.countByLogLevel(logLevel);
    }

    @Override
    public long countByServiceIdAndLogLevel(Long serviceId, String logLevel) {
        return daemonLogRepository.countByServiceIdAndLogLevel(serviceId, logLevel);
    }

    @Override
    public long countByLogType(String logType) {
        return daemonLogRepository.countByLogType(logType);
    }

    @Override
    public List<Object[]> getLogStatistics() {
        return daemonLogRepository.countGroupByLogType();
    }

    @Override
    public List<DaemonLog> getLogsByLogLevel(String logLevel, int limit) {
        return daemonLogRepository.findByLogLevelWithLimit(logLevel, PageRequest.of(0, limit));
    }
}