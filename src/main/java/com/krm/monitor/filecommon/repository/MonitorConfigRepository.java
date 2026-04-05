package com.krm.monitor.filecommon.repository;

import com.krm.monitor.filecommon.model.MonitorConfig;
import com.krm.monitor.filecommon.model.AppService;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MonitorConfigRepository extends JpaRepository<MonitorConfig, Long> {
    
    List<MonitorConfig> findByService(AppService service);
    
    List<MonitorConfig> findByServiceId(Long serviceId);
    
    List<MonitorConfig> findByMonitorType(String monitorType);
    
    List<MonitorConfig> findByEnabled(Boolean enabled);
    
    List<MonitorConfig> findByServiceIdAndEnabled(Long serviceId, Boolean enabled);
    
    List<MonitorConfig> findByServiceIdAndMonitorType(Long serviceId, String monitorType);
}