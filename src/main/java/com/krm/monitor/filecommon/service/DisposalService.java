package com.krm.monitor.filecommon.service;

import com.krm.monitor.filecommon.model.HandlingRecord;
import com.krm.monitor.filecommon.model.NotificationRecord;
import com.krm.monitor.filecommon.model.AppService;
import com.krm.monitor.filecommon.model.AppNode;
import com.krm.monitor.filecommon.model.DisposalStrategy;
import com.krm.monitor.filecommon.model.MonitorResult;

import java.util.List;

public interface DisposalService {
    
    HandlingRecord executeRestart(AppService service);
    
    HandlingRecord executeRestart(AppNode node);
    
    List<HandlingRecord> processFailedMonitors(List<MonitorResult> failedResults);
    
    List<NotificationRecord> sendNotifications(AppService service, String eventType, String message);
    
    List<HandlingRecord> getHandlingRecordsByServiceId(Long serviceId, int limit);
    
    List<NotificationRecord> getNotificationRecordsByServiceId(Long serviceId, int limit);
    
    boolean executeRestartCommand(String restartCommand, int timeout);
    
    void processServiceStatus(AppService service);
}