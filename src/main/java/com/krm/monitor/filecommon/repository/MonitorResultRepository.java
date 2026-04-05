package com.krm.monitor.filecommon.repository;

import com.krm.monitor.filecommon.model.MonitorResult;
import com.krm.monitor.filecommon.model.MonitorConfig;
import com.krm.monitor.filecommon.model.AppService;
import com.krm.monitor.filecommon.model.AppNode;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Date;
import java.util.List;

@Repository
public interface MonitorResultRepository extends JpaRepository<MonitorResult, Long> {

    List<MonitorResult> findByMonitorConfig(MonitorConfig monitorConfig);

    List<MonitorResult> findByMonitorConfigId(Long monitorConfigId);

    List<MonitorResult> findByService(AppService service);

    List<MonitorResult> findByServiceId(Long serviceId);

    List<MonitorResult> findByNode(AppNode node);

    List<MonitorResult> findByNodeId(Long nodeId);

    List<MonitorResult> findByStatus(String status);

    List<MonitorResult> findByServiceIdAndStatus(Long serviceId, String status);

    List<MonitorResult> findByServiceIdAndCheckTimeAfter(Long serviceId, Date after);

    List<MonitorResult> findByServiceIdOrderByCheckTimeDesc(Long serviceId, Pageable pageable);

    List<MonitorResult> findByMonitorConfigIdOrderByCheckTimeDesc(Long configId, Pageable pageable);

    List<MonitorResult> findByServiceIdOrderByCheckTimeDesc(Long serviceId);

    List<MonitorResult> findByMonitorConfigIdOrderByCheckTimeDesc(Long configId);

    List<MonitorResult> findByStatusAndCheckTimeAfter(String status, Date after);

    List<MonitorResult> findByServiceIdAndStatusIn(Long serviceId, List<String> statuses);

    List<MonitorResult> findByCheckTimeAfter(Date date);
}