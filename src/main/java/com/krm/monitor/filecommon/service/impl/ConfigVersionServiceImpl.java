package com.krm.monitor.filecommon.service.impl;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.krm.monitor.filecommon.model.ConfigVersion;
import com.krm.monitor.filecommon.repository.ConfigVersionRepository;
import com.krm.monitor.filecommon.service.ConfigVersionService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Calendar;
import java.util.Date;
import java.util.List;

@Service
public class ConfigVersionServiceImpl implements ConfigVersionService {
    
    private static final Logger logger = LoggerFactory.getLogger(ConfigVersionServiceImpl.class);
    
    @Autowired
    private ConfigVersionRepository configVersionRepository;
    
    @Autowired
    private ObjectMapper objectMapper;
    
    @Override
    @Transactional
    public ConfigVersion saveVersion(ConfigVersion version) {
        logger.info("Saving config version: configId={}, configType={}, version={}", 
                version.getConfigId(), version.getConfigType(), version.getConfigVersion());
        return configVersionRepository.save(version);
    }
    
    @Override
    public ConfigVersion getVersionById(Long id) {
        return configVersionRepository.findById(id).orElse(null);
    }
    
    @Override
    public List<ConfigVersion> getVersionsByConfig(Long configId, String configType) {
        return configVersionRepository.findByConfigIdAndConfigTypeOrderByOperationTimeDesc(configId, configType);
    }
    
    @Override
    public List<ConfigVersion> getAllVersions(String configType) {
        return configVersionRepository.findByConfigTypeOrderByOperationTimeDesc(configType);
    }
    
    @Override
    public List<ConfigVersion> getVersionsByOperator(String operator) {
        return configVersionRepository.findByOperatorOrderByOperationTimeDesc(operator);
    }
    
    @Override
    public List<ConfigVersion> getVersionsByTimeRange(Date startTime, Date endTime) {
        return configVersionRepository.findByTimeRange(startTime, endTime);
    }
    
    @Override
    public ConfigVersion getLatestVersion(Long configId, String configType) {
        return configVersionRepository.findFirstByConfigIdAndConfigTypeOrderByOperationTimeDesc(configId, configType);
    }
    
    @Override
    public List<String> getVersionList(Long configId, String configType) {
        return configVersionRepository.findVersionsByConfigId(configId, configType);
    }
    
    @Override
    public ConfigVersion getSpecificVersion(Long configId, String configType, String version) {
        return configVersionRepository.findByConfigIdAndConfigTypeAndConfigVersion(configId, configType, version);
    }
    
    @Override
    @Transactional
    public boolean deleteOldVersions(int keepDays) {
        try {
            Calendar calendar = Calendar.getInstance();
            calendar.add(Calendar.DAY_OF_MONTH, -keepDays);
            Date beforeTime = calendar.getTime();
            
            configVersionRepository.deleteByOperationTimeBefore(beforeTime);
            logger.info("Deleted config versions older than {} days", keepDays);
            return true;
        } catch (Exception e) {
            logger.error("Error deleting old config versions", e);
            return false;
        }
    }
    
    @Override
    public String createConfigSnapshot(Object config) {
        try {
            return objectMapper.writeValueAsString(config);
        } catch (JsonProcessingException e) {
            logger.error("Error creating config snapshot", e);
            return null;
        }
    }
    
    @Override
    public Object restoreFromSnapshot(String snapshot, Class<?> targetClass) {
        try {
            return objectMapper.readValue(snapshot, targetClass);
        } catch (JsonProcessingException e) {
            logger.error("Error restoring from snapshot", e);
            return null;
        }
    }
    
    @Override
    public ConfigVersion recordChange(Long configId, String configType, String changeType, 
                                       String changeDescription, String operator, Object config) {
        try {
            ConfigVersion previous = getLatestVersion(configId, configType);
            
            ConfigVersion version = new ConfigVersion();
            version.setConfigId(configId);
            version.setConfigType(configType);
            version.setConfigVersion(generateVersionNumber());
            version.setConfigSnapshot(createConfigSnapshot(config));
            version.setChangeType(changeType);
            version.setChangeDescription(changeDescription);
            version.setOperator(operator);
            
            if (previous != null) {
                version.setPreviousVersion(previous.getConfigVersion());
            }
            
            return saveVersion(version);
        } catch (Exception e) {
            logger.error("Error recording config change", e);
            return null;
        }
    }
    
    private String generateVersionNumber() {
        return "v" + System.currentTimeMillis();
    }
}