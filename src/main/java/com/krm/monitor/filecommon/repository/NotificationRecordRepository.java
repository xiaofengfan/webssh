package com.krm.monitor.filecommon.repository;

import com.krm.monitor.filecommon.model.NotificationRecord;
import com.krm.monitor.filecommon.model.AppService;
import com.krm.monitor.filecommon.model.NotificationConfig;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Date;
import java.util.List;

@Repository
public interface NotificationRecordRepository extends JpaRepository<NotificationRecord, Long> {

    List<NotificationRecord> findByService(AppService service);

    List<NotificationRecord> findByServiceId(Long serviceId);

    List<NotificationRecord> findByNotificationConfig(NotificationConfig notificationConfig);

    List<NotificationRecord> findByNotificationConfigId(Long notificationConfigId);

    List<NotificationRecord> findByNotificationType(String notificationType);

    List<NotificationRecord> findByStatus(String status);

    List<NotificationRecord> findByServiceIdAndStatus(Long serviceId, String status);

    List<NotificationRecord> findByServiceIdAndNotificationType(Long serviceId, String notificationType);

    List<NotificationRecord> findByServiceIdAndNotificationTimeAfter(Long serviceId, Date after);

    List<NotificationRecord> findByServiceIdOrderByNotificationTimeDesc(Long serviceId, Pageable pageable);

    List<NotificationRecord> findByNotificationConfigIdOrderByNotificationTimeDesc(Long configId, Pageable pageable);

    List<NotificationRecord> findByServiceIdOrderByNotificationTimeDesc(Long serviceId);

    List<NotificationRecord> findByNotificationConfigIdOrderByNotificationTimeDesc(Long configId);
}
