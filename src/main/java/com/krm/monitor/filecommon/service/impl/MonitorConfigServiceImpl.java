package com.krm.monitor.filecommon.service.impl;

import com.krm.monitor.filecommon.model.MonitorConfig;
import com.krm.monitor.filecommon.model.AppService;
import com.krm.monitor.filecommon.repository.MonitorConfigRepository;
import com.krm.monitor.filecommon.service.MonitorConfigService;
import com.krm.monitor.filecommon.service.ConfigVersionService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.List;

@Service
public class MonitorConfigServiceImpl implements MonitorConfigService {
    
    private static final Logger logger = LoggerFactory.getLogger(MonitorConfigServiceImpl.class);
    
    @Autowired
    private MonitorConfigRepository monitorConfigRepository;
    
    @Autowired
    private ConfigVersionService configVersionService;
    
    @Override
    @Transactional
    public MonitorConfig saveConfig(MonitorConfig config) {
        boolean isNew = config.getId() == null;
        String changeType = isNew ? "create" : "update";
        String changeDescription = isNew ? "创建监测配置" : "更新监测配置";
        
        if (isNew) {
            config.setCreatedAt(new Date());
        }
        config.setUpdatedAt(new Date());
        logger.info("Saving monitor config: {}", config.getName());
        
        MonitorConfig saved = monitorConfigRepository.save(config);
        
        configVersionService.recordChange(saved.getId(), "monitor_config", changeType, 
                changeDescription + ": " + saved.getName(), "system", saved);
        
        return saved;
    }
    
    @Override
    public MonitorConfig getConfigById(Long id) {
        return monitorConfigRepository.findById(id).orElse(null);
    }
    
    @Override
    public List<MonitorConfig> getAllConfigs() {
        return monitorConfigRepository.findAll();
    }
    
    @Override
    public List<MonitorConfig> getConfigsByService(AppService service) {
        return monitorConfigRepository.findByService(service);
    }
    
    @Override
    public List<MonitorConfig> getConfigsByServiceId(Long serviceId) {
        return monitorConfigRepository.findByServiceId(serviceId);
    }
    
    @Override
    public List<MonitorConfig> getConfigsByType(String monitorType) {
        return monitorConfigRepository.findByMonitorType(monitorType);
    }
    
    @Override
    public List<MonitorConfig> getEnabledConfigs() {
        return monitorConfigRepository.findByEnabled(true);
    }
    
    @Override
    public List<MonitorConfig> getEnabledConfigsByServiceId(Long serviceId) {
        return monitorConfigRepository.findByServiceIdAndEnabled(serviceId, true);
    }
    
    @Override
    @Transactional
    public boolean deleteConfig(Long id) {
        if (monitorConfigRepository.existsById(id)) {
            monitorConfigRepository.deleteById(id);
            logger.info("Deleted monitor config with id: {}", id);
            return true;
        }
        return false;
    }
    
    @Override
    @Transactional
    public MonitorConfig updateConfigStatus(Long id, Boolean enabled) {
        MonitorConfig config = getConfigById(id);
        if (config != null) {
            config.setEnabled(enabled);
            config.setUpdatedAt(new Date());
            return monitorConfigRepository.save(config);
        }
        return null;
    }
}