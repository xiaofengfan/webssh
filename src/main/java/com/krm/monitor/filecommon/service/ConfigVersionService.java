package com.krm.monitor.filecommon.service;

import com.krm.monitor.filecommon.model.ConfigVersion;

import java.util.Date;
import java.util.List;
import java.util.Map;

public interface ConfigVersionService {
    
    ConfigVersion saveVersion(ConfigVersion version);
    
    ConfigVersion getVersionById(Long id);
    
    List<ConfigVersion> getVersionsByConfig(Long configId, String configType);
    
    List<ConfigVersion> getAllVersions(String configType);
    
    List<ConfigVersion> getVersionsByOperator(String operator);
    
    List<ConfigVersion> getVersionsByTimeRange(Date startTime, Date endTime);
    
    ConfigVersion getLatestVersion(Long configId, String configType);
    
    List<String> getVersionList(Long configId, String configType);
    
    ConfigVersion getSpecificVersion(Long configId, String configType, String version);
    
    boolean deleteOldVersions(int keepDays);
    
    String createConfigSnapshot(Object config);
    
    Object restoreFromSnapshot(String snapshot, Class<?> targetClass);
    
    ConfigVersion recordChange(Long configId, String configType, String changeType, 
                               String changeDescription, String operator, Object config);
}