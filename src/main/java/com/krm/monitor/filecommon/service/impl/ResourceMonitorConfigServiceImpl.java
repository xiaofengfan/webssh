package com.krm.monitor.filecommon.service.impl;

import com.krm.monitor.filecommon.model.ResourceMonitorConfig;
import com.krm.monitor.filecommon.repository.ResourceMonitorConfigRepository;
import com.krm.monitor.filecommon.service.ResourceMonitorConfigService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class ResourceMonitorConfigServiceImpl implements ResourceMonitorConfigService {

    private static final Logger logger = LoggerFactory.getLogger(ResourceMonitorConfigServiceImpl.class);

    @Autowired
    private ResourceMonitorConfigRepository repository;

    @Override
    public List<ResourceMonitorConfig> getAllConfigs() {
        return repository.findAll();
    }

    @Override
    public List<ResourceMonitorConfig> getEnabledConfigs() {
        return repository.findByEnabled(true);
    }

    @Override
    public List<ResourceMonitorConfig> getConfigsByType(String monitorType) {
        return repository.findByMonitorType(monitorType);
    }

    @Override
    public ResourceMonitorConfig getConfigById(Long id) {
        return repository.findById(id).orElse(null);
    }

    @Override
    public ResourceMonitorConfig saveConfig(ResourceMonitorConfig config) {
        return repository.save(config);
    }

    @Override
    public ResourceMonitorConfig updateConfig(ResourceMonitorConfig config) {
        if (config.getId() == null) {
            return null;
        }
        return repository.save(config);
    }

    @Override
    public boolean deleteConfig(Long id) {
        if (repository.existsById(id)) {
            repository.deleteById(id);
            return true;
        }
        return false;
    }

    @Override
    public boolean toggleEnabled(Long id, boolean enabled) {
        ResourceMonitorConfig config = repository.findById(id).orElse(null);
        if (config != null) {
            config.setEnabled(enabled);
            repository.save(config);
            return true;
        }
        return false;
    }

    @Override
    public long getEnabledConfigCount() {
        return repository.findByEnabled(true).size();
    }

    @Override
    public long getTotalConfigCount() {
        return repository.count();
    }
}