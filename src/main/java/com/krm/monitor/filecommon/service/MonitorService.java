package com.krm.monitor.filecommon.service;

import com.krm.monitor.filecommon.model.MonitorConfig;
import com.krm.monitor.filecommon.model.MonitorResult;
import com.krm.monitor.filecommon.model.AppService;
import com.krm.monitor.filecommon.model.AppNode;

import java.util.List;

public interface MonitorService {
    
    MonitorResult executeMonitor(MonitorConfig config);
    
    MonitorResult executeMonitor(MonitorConfig config, AppNode node);
    
    List<MonitorResult> executeAllMonitors();
    
    List<MonitorResult> executeMonitorsByService(AppService service);
    
    List<MonitorResult> executeMonitorsByServiceId(Long serviceId);
    
    List<MonitorResult> getMonitorResultsByServiceId(Long serviceId, int limit);
    
    List<MonitorResult> getMonitorResultsByConfigId(Long configId, int limit);

    MonitorResult executeMonitorById(Long configId);

    boolean checkApiMonitor(MonitorConfig config, MonitorResult result);
    
    boolean checkCommandMonitor(MonitorConfig config, MonitorResult result);
    
    void updateServiceStatusBasedOnResults(AppService service);
}