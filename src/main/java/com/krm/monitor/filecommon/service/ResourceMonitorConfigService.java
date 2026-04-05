package com.krm.monitor.filecommon.service;

import com.krm.monitor.filecommon.model.ResourceMonitorConfig;
import java.util.List;

public interface ResourceMonitorConfigService {

    List<ResourceMonitorConfig> getAllConfigs();

    List<ResourceMonitorConfig> getEnabledConfigs();

    List<ResourceMonitorConfig> getConfigsByType(String monitorType);

    ResourceMonitorConfig getConfigById(Long id);

    ResourceMonitorConfig saveConfig(ResourceMonitorConfig config);

    ResourceMonitorConfig updateConfig(ResourceMonitorConfig config);

    boolean deleteConfig(Long id);

    boolean toggleEnabled(Long id, boolean enabled);

    long getEnabledConfigCount();

    long getTotalConfigCount();
}