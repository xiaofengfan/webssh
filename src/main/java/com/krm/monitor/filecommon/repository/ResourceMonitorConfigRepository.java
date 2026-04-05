package com.krm.monitor.filecommon.repository;

import com.krm.monitor.filecommon.model.ResourceMonitorConfig;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ResourceMonitorConfigRepository extends JpaRepository<ResourceMonitorConfig, Long> {

    List<ResourceMonitorConfig> findByEnabled(Boolean enabled);

    List<ResourceMonitorConfig> findByMonitorType(String monitorType);

    List<ResourceMonitorConfig> findByEnabledAndMonitorType(Boolean enabled, String monitorType);

    List<ResourceMonitorConfig> findByNameContaining(String name);
}