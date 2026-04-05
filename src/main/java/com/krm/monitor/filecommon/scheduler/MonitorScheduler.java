package com.krm.monitor.filecommon.scheduler;

import com.krm.monitor.filecommon.model.MonitorConfig;
import com.krm.monitor.filecommon.model.MonitorResult;
import com.krm.monitor.filecommon.model.DaemonLog;
import com.krm.monitor.filecommon.repository.MonitorConfigRepository;
import com.krm.monitor.filecommon.service.MonitorService;
import com.krm.monitor.filecommon.service.DisposalService;
import com.krm.monitor.filecommon.service.DaemonLogService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.stereotype.Component;

import java.util.Date;
import java.util.List;
import java.util.ArrayList;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

@Component
public class MonitorScheduler {

    private static final Logger logger = LoggerFactory.getLogger(MonitorScheduler.class);

    private final ConcurrentHashMap<Long, Date> lastExecutionTimes = new ConcurrentHashMap<>();

    @Autowired
    private MonitorConfigRepository monitorConfigRepository;

    @Autowired
    private MonitorService monitorService;

    @Autowired
    private DisposalService disposalService;

    @Autowired
    private DaemonLogService daemonLogService;

    @Value("${filemanager.system.monitor.interval:600000}")
    private long monitorInterval;

    @Scheduled(fixedRateString = "${filemanager.system.monitor.interval:60000}")
    @Transactional
    public void executeMonitors() {
        logger.info("Starting scheduled monitor execution");

        try {
            List<MonitorConfig> configs = monitorConfigRepository.findByEnabled(true);
            logger.info("Found {} enabled monitor configurations", configs.size());

            List<MonitorResult> failedResults = new ArrayList<>();

            for (MonitorConfig config : configs) {
                logger.debug("Checking monitor: {} (type: {}, interval: {}s)", config.getName(), config.getMonitorType(), config.getCheckInterval());
                if (shouldExecute(config)) {
                    Long configId = config.getId();
                    logger.info("Executing monitor: {} (type: {})", config.getName(), config.getMonitorType());
                    MonitorResult result = monitorService.executeMonitorById(configId);
                    logger.info("Monitor {} executed with status: {}", config.getName(), result.getStatus());

                    lastExecutionTimes.put(configId, new Date());

                    com.krm.monitor.filecommon.model.AppService service = config.getService();
                    String serviceName = service != null ? service.getServiceName() : "Unknown";
                    Long serviceId = service != null ? service.getId() : null;
                    daemonLogService.logMonitor(
                            serviceId,
                            serviceName,
                            "Monitor check: " + config.getName() + " - " + config.getMonitorType(),
                            result.getStatus() + " (response time: " + result.getResponseTime() + "ms)"
                    );

                    // 收集失败的监测结果
                    if ("failure".equals(result.getStatus()) || "timeout".equals(result.getStatus())) {
                        failedResults.add(result);
                    }
                } else {
                    logger.debug("Skipping monitor: {} (type: {}) - not time yet", config.getName(), config.getMonitorType());
                }
            }

            // 处理失败的监测结果
            if (!failedResults.isEmpty()) {
                logger.info("Processing {} failed monitor results", failedResults.size());
                disposalService.processFailedMonitors(failedResults);
            }
        } catch (Exception e) {
            logger.error("Error executing scheduled monitors", e);
        }

        logger.info("Scheduled monitor execution completed");
    }

    private boolean shouldExecute(MonitorConfig config) {
        Long configId = config.getId();
        Date lastExecution = lastExecutionTimes.get(configId);
        if (lastExecution == null) {
            logger.debug("First execution for monitor: {} (type: {})", config.getName(), config.getMonitorType());
            return true;
        }

        int checkIntervalSeconds = config.getCheckInterval() != null ? config.getCheckInterval() : 60;
        long intervalMillis = checkIntervalSeconds * 1000L;

        long timeSinceLastExecution = System.currentTimeMillis() - lastExecution.getTime();
        logger.debug("Monitor: {} (type: {}) - Last execution: {}, Time since: {}ms, Interval: {}ms", 
                config.getName(), config.getMonitorType(), lastExecution, timeSinceLastExecution, intervalMillis);

        return timeSinceLastExecution >= intervalMillis;
    }

    public void clearExecutionTime(Long configId) {
        lastExecutionTimes.remove(configId);
    }
}