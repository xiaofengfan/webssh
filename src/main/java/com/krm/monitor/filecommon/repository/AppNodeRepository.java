package com.krm.monitor.filecommon.repository;

import com.krm.monitor.filecommon.model.AppNode;
import com.krm.monitor.filecommon.model.AppService;
import com.krm.monitor.filecommon.model.Server;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AppNodeRepository extends JpaRepository<AppNode, Long> {
    
    List<AppNode> findByService(AppService service);
    
    List<AppNode> findByServiceId(Long serviceId);
    
    List<AppNode> findByServer(Server server);
    
    List<AppNode> findByServerId(Long serverId);
    
    List<AppNode> findByStatus(String status);
    
    List<AppNode> findByHealthStatus(String healthStatus);
    
    List<AppNode> findByServiceIdAndStatus(Long serviceId, String status);
    
    List<AppNode> findByServiceIdAndHealthStatus(Long serviceId, String healthStatus);
}