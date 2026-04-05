package com.krm.monitor.filecommon.repository;

import com.krm.monitor.filecommon.model.NotificationConfig;
import com.krm.monitor.filecommon.model.AppService;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface NotificationConfigRepository extends JpaRepository<NotificationConfig, Long> {
    
    List<NotificationConfig> findByService(AppService service);
    
    List<NotificationConfig> findByServiceId(Long serviceId);
    
    List<NotificationConfig> findByNotificationType(String notificationType);
    
    List<NotificationConfig> findByEnabled(Boolean enabled);
    
    List<NotificationConfig> findByServiceIdAndEnabled(Long serviceId, Boolean enabled);
    
    List<NotificationConfig> findByServiceIdAndNotificationType(Long serviceId, String notificationType);
}