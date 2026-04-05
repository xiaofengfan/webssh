package com.krm.monitor.filecommon.service;

import com.krm.monitor.filecommon.model.NotificationConfig;
import com.krm.monitor.filecommon.model.AppService;

import java.util.List;

public interface NotificationConfigService {
    
    NotificationConfig saveConfig(NotificationConfig config);
    
    NotificationConfig getConfigById(Long id);
    
    List<NotificationConfig> getAllConfigs();
    
    List<NotificationConfig> getConfigsByService(AppService service);
    
    List<NotificationConfig> getConfigsByServiceId(Long serviceId);
    
    List<NotificationConfig> getConfigsByType(String notificationType);
    
    List<NotificationConfig> getEnabledConfigs();
    
    List<NotificationConfig> getEnabledConfigsByServiceId(Long serviceId);
    
    boolean deleteConfig(Long id);
    
    NotificationConfig updateConfigStatus(Long id, Boolean enabled);
}