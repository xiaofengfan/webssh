package com.krm.monitor.filecommon.service.impl;

import com.krm.monitor.filecommon.model.HandlingRecord;
import com.krm.monitor.filecommon.model.NotificationRecord;
import com.krm.monitor.filecommon.model.AppService;
import com.krm.monitor.filecommon.model.AppNode;
import com.krm.monitor.filecommon.model.DisposalStrategy;
import com.krm.monitor.filecommon.model.MonitorResult;
import com.krm.monitor.filecommon.model.NotificationConfig;
import com.krm.monitor.filecommon.repository.HandlingRecordRepository;
import com.krm.monitor.filecommon.repository.NotificationRecordRepository;
import com.krm.monitor.filecommon.repository.DisposalStrategyRepository;
import com.krm.monitor.filecommon.repository.NotificationConfigRepository;
import com.krm.monitor.filecommon.repository.MonitorResultRepository;
import com.krm.monitor.filecommon.service.DisposalService;
import com.krm.monitor.filecommon.service.AppServiceService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

@Service
public class DisposalServiceImpl implements DisposalService {

    private static final Logger logger = LoggerFactory.getLogger(DisposalServiceImpl.class);

    @Autowired
    private HandlingRecordRepository handlingRecordRepository;

    @Autowired
    private NotificationRecordRepository notificationRecordRepository;

    @Autowired
    private DisposalStrategyRepository disposalStrategyRepository;

    @Autowired
    private NotificationConfigRepository notificationConfigRepository;

    @Autowired
    private MonitorResultRepository monitorResultRepository;

    @Autowired
    private AppServiceService appServiceService;

    @Override
    @Transactional
    public HandlingRecord executeRestart(AppService service) {
        HandlingRecord record = new HandlingRecord();
        record.setService(service);
        record.setActionType("restart");
        record.setStatus("pending");

        try {
            List<DisposalStrategy> strategies = disposalStrategyRepository.findByServiceId(service.getId());
            DisposalStrategy strategy = strategies != null && !strategies.isEmpty() ? strategies.get(0) : null;
            if (strategy != null && strategy.isAutoRestart()) {
                record.setStrategy(strategy);
                record.setActionDetails("Executing restart command: " + strategy.getRestartCommand());

                boolean success = executeRestartCommand(strategy.getRestartCommand(), strategy.getRestartTimeout());

                record.setStatus(success ? "success" : "failure");
                if (!success) {
                    record.setErrorMessage("Restart command failed with exit code: " + (success ? 0 : 1));
                }
            } else {
                record.setStatus("failure");
                record.setErrorMessage("No auto-restart strategy configured");
            }
        } catch (Exception e) {
            record.setStatus("failure");
            record.setErrorMessage(e.getMessage());
            logger.error("Error executing restart for service: {}", service.getServiceName(), e);
        }

        return handlingRecordRepository.save(record);
    }

    @Override
    @Transactional
    public HandlingRecord executeRestart(AppNode node) {
        HandlingRecord record = new HandlingRecord();
        record.setNode(node);
        record.setService(node.getService());
        record.setActionType("restart");
        record.setStatus("pending");

        try {
            List<DisposalStrategy> strategies = disposalStrategyRepository.findByServiceId(node.getService().getId());
            DisposalStrategy strategy = strategies != null && !strategies.isEmpty() ? strategies.get(0) : null;
            if (strategy != null && strategy.isAutoRestart()) {
                record.setStrategy(strategy);
                record.setActionDetails("Executing restart command: " + strategy.getRestartCommand() + " on node: " + node.getName());

                boolean success = executeRestartCommand(strategy.getRestartCommand(), strategy.getRestartTimeout());

                record.setStatus(success ? "success" : "failure");
                if (!success) {
                    record.setErrorMessage("Restart command failed");
                }
            } else {
                record.setStatus("failure");
                record.setErrorMessage("No auto-restart strategy configured");
            }
        } catch (Exception e) {
            record.setStatus("failure");
            record.setErrorMessage(e.getMessage());
            logger.error("Error executing restart for node: {}", node.getName(), e);
        }

        return handlingRecordRepository.save(record);
    }

    @Override
    @Transactional
    public List<HandlingRecord> processFailedMonitors(List<MonitorResult> failedResults) {
        List<HandlingRecord> records = new ArrayList<>();
        for (MonitorResult result : failedResults) {
            AppService service = result.getService();
            List<DisposalStrategy> strategies = disposalStrategyRepository.findByServiceId(service.getId());
            DisposalStrategy strategy = strategies != null && !strategies.isEmpty() ? strategies.get(0) : null;

            if (strategy != null && strategy.isAutoRestart()) {
                int failureCount = getConsecutiveFailureCount(service);
                if (failureCount >= strategy.getFailureThreshold()) {
                    records.add(executeRestart(service));
                }
            }
        }
        return records;
    }

    @Override
    @Transactional
    public List<NotificationRecord> sendNotifications(AppService service, String eventType, String message) {
        List<NotificationRecord> records = new ArrayList<>();
        List<NotificationConfig> configs = notificationConfigRepository.findByServiceId(service.getId());

        for (NotificationConfig config : configs) {
            if (config.isEnabled()) {
                NotificationRecord record = new NotificationRecord();
                record.setService(service);
                record.setNotificationConfig(config);
                record.setNotificationType(config.getNotificationType());
                record.setRecipients(config.getRecipients());
                record.setSubject(eventType);
                record.setContent(message);
                record.setStatus("pending");
                records.add(notificationRecordRepository.save(record));
            }
        }
        return records;
    }

    @Override
    @Transactional
    public void processServiceStatus(AppService service) {
        if ("error".equals(service.getStatus())) {
            List<DisposalStrategy> strategies = disposalStrategyRepository.findByServiceId(service.getId());
            DisposalStrategy strategy = strategies != null && !strategies.isEmpty() ? strategies.get(0) : null;
            if (strategy != null && strategy.isAutoRestart()) {
                executeRestart(service);
            }
        }
    }

    @Override
    public boolean executeRestartCommand(String restartCommand, int timeout) {
        try {
            ProcessBuilder pb = new ProcessBuilder(restartCommand.split(" "));
            pb.redirectErrorStream(true);
            Process process = pb.start();

            boolean finished = process.waitFor(timeout, TimeUnit.SECONDS);

            if (!finished) {
                process.destroy();
                return false;
            }

            int exitCode = process.exitValue();
            return exitCode == 0;
        } catch (Exception e) {
            logger.error("Error executing restart command: {}", restartCommand, e);
            return false;
        }
    }

    @Override
    public List<HandlingRecord> getHandlingRecordsByServiceId(Long serviceId, int limit) {
        return handlingRecordRepository.findByServiceIdOrderByHandlingTimeDesc(serviceId, PageRequest.of(0, limit));
    }

    public List<NotificationRecord> getNotificationRecordsByServiceId(Long serviceId, int limit) {
        return notificationRecordRepository.findByServiceIdOrderByNotificationTimeDesc(serviceId, PageRequest.of(0, limit));
    }

    private int getConsecutiveFailureCount(AppService service) {
        List<MonitorResult> results = monitorResultRepository.findByServiceIdOrderByCheckTimeDesc(service.getId(), PageRequest.of(0, 10));
        int count = 0;
        for (MonitorResult result : results) {
            if ("failure".equals(result.getStatus()) || "timeout".equals(result.getStatus())) {
                count++;
            } else {
                break;
            }
        }
        return count;
    }
}
