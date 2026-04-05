package com.krm.monitor.filecommon.service;

import com.krm.monitor.filecommon.model.MonitorConfig;
import com.krm.monitor.filecommon.model.AppService;

import java.util.List;

public interface MonitorConfigService {
    
    MonitorConfig saveConfig(MonitorConfig config);
    
    MonitorConfig getConfigById(Long id);
    
    List<MonitorConfig> getAllConfigs();
    
    List<MonitorConfig> getConfigsByService(AppService service);
    
    List<MonitorConfig> getConfigsByServiceId(Long serviceId);
    
    List<MonitorConfig> getConfigsByType(String monitorType);
    
    List<MonitorConfig> getEnabledConfigs();
    
    List<MonitorConfig> getEnabledConfigsByServiceId(Long serviceId);
    
    boolean deleteConfig(Long id);
    
    MonitorConfig updateConfigStatus(Long id, Boolean enabled);
}