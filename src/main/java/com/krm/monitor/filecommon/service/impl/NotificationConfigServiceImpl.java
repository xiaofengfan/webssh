package com.krm.monitor.filecommon.service.impl;

import com.krm.monitor.filecommon.model.NotificationConfig;
import com.krm.monitor.filecommon.model.AppService;
import com.krm.monitor.filecommon.repository.NotificationConfigRepository;
import com.krm.monitor.filecommon.service.NotificationConfigService;
import com.krm.monitor.filecommon.service.ConfigVersionService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.List;

@Service
public class NotificationConfigServiceImpl implements NotificationConfigService {
    
    private static final Logger logger = LoggerFactory.getLogger(NotificationConfigServiceImpl.class);
    
    @Autowired
    private NotificationConfigRepository notificationConfigRepository;
    
    @Autowired
    private ConfigVersionService configVersionService;
    
    @Override
    @Transactional
    public NotificationConfig saveConfig(NotificationConfig config) {
        boolean isNew = config.getId() == null;
        String changeType = isNew ? "create" : "update";
        String changeDescription = isNew ? "创建通知配置" : "更新通知配置";
        
        if (isNew) {
            config.setCreatedAt(new Date());
        }
        config.setUpdatedAt(new Date());
        logger.info("Saving notification config: {}", config.getName());
        
        NotificationConfig saved = notificationConfigRepository.save(config);
        
        configVersionService.recordChange(saved.getId(), "notification_config", changeType, 
                changeDescription + ": " + saved.getName(), "system", saved);
        
        return saved;
    }
    
    @Override
    public NotificationConfig getConfigById(Long id) {
        return notificationConfigRepository.findById(id).orElse(null);
    }
    
    @Override
    public List<NotificationConfig> getAllConfigs() {
        return notificationConfigRepository.findAll();
    }
    
    @Override
    public List<NotificationConfig> getConfigsByService(AppService service) {
        return notificationConfigRepository.findByService(service);
    }
    
    @Override
    public List<NotificationConfig> getConfigsByServiceId(Long serviceId) {
        return notificationConfigRepository.findByServiceId(serviceId);
    }
    
    @Override
    public List<NotificationConfig> getConfigsByType(String notificationType) {
        return notificationConfigRepository.findByNotificationType(notificationType);
    }
    
    @Override
    public List<NotificationConfig> getEnabledConfigs() {
        return notificationConfigRepository.findByEnabled(true);
    }
    
    @Override
    public List<NotificationConfig> getEnabledConfigsByServiceId(Long serviceId) {
        return notificationConfigRepository.findByServiceIdAndEnabled(serviceId, true);
    }
    
    @Override
    @Transactional
    public boolean deleteConfig(Long id) {
        if (notificationConfigRepository.existsById(id)) {
            notificationConfigRepository.deleteById(id);
            logger.info("Deleted notification config with id: {}", id);
            return true;
        }
        return false;
    }
    
    @Override
    @Transactional
    public NotificationConfig updateConfigStatus(Long id, Boolean enabled) {
        NotificationConfig config = getConfigById(id);
        if (config != null) {
            config.setEnabled(enabled);
            config.setUpdatedAt(new Date());
            return notificationConfigRepository.save(config);
        }
        return null;
    }
}