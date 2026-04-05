package com.krm.monitor.filecommon.repository;

import com.krm.monitor.filecommon.model.CommandPublishRecord;
import com.krm.monitor.filecommon.model.ManagedCommand;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CommandPublishRecordRepository extends JpaRepository<CommandPublishRecord, Long> {

    List<CommandPublishRecord> findByCommandOrderByPublishTimeDesc(ManagedCommand command);

    List<CommandPublishRecord> findByServerIp(String serverIp);

    List<CommandPublishRecord> findByStatus(String status);

    long countByCommand(ManagedCommand command);

    List<CommandPublishRecord> findByCommandId(Long commandId);

    @Query("SELECT COUNT(DISTINCT c.serverIp || c.deployPath) FROM CommandPublishRecord c WHERE c.command = :command AND c.status = 'success'")
    long countDistinctNodesByCommand(ManagedCommand command);
}