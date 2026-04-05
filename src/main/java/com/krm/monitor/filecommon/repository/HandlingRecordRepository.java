package com.krm.monitor.filecommon.repository;

import com.krm.monitor.filecommon.model.HandlingRecord;
import com.krm.monitor.filecommon.model.AppService;
import com.krm.monitor.filecommon.model.AppNode;
import com.krm.monitor.filecommon.model.DisposalStrategy;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Date;
import java.util.List;

@Repository
public interface HandlingRecordRepository extends JpaRepository<HandlingRecord, Long> {

    List<HandlingRecord> findByService(AppService service);

    List<HandlingRecord> findByServiceId(Long serviceId);

    List<HandlingRecord> findByNode(AppNode node);

    List<HandlingRecord> findByNodeId(Long nodeId);

    List<HandlingRecord> findByStrategy(DisposalStrategy strategy);

    List<HandlingRecord> findByStrategyId(Long strategyId);

    List<HandlingRecord> findByActionType(String actionType);

    List<HandlingRecord> findByStatus(String status);

    List<HandlingRecord> findByServiceIdAndStatus(Long serviceId, String status);

    List<HandlingRecord> findByServiceIdAndActionType(Long serviceId, String actionType);

    List<HandlingRecord> findByServiceIdAndHandlingTimeAfter(Long serviceId, Date after);

    List<HandlingRecord> findByServiceIdOrderByHandlingTimeDesc(Long serviceId, Pageable pageable);

    List<HandlingRecord> findByNodeIdOrderByHandlingTimeDesc(Long nodeId, Pageable pageable);

    List<HandlingRecord> findByServiceIdOrderByHandlingTimeDesc(Long serviceId);

    List<HandlingRecord> findByNodeIdOrderByHandlingTimeDesc(Long nodeId);
}
