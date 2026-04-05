package com.krm.monitor.filecommon.service;

import com.krm.monitor.filecommon.model.AppNode;
import com.krm.monitor.filecommon.model.AppService;
import com.krm.monitor.filecommon.model.Server;

import java.util.List;

public interface AppNodeService {
    
    AppNode saveNode(AppNode node);
    
    AppNode getNodeById(Long id);
    
    List<AppNode> getAllNodes();
    
    List<AppNode> getNodesByService(AppService service);
    
    List<AppNode> getNodesByServiceId(Long serviceId);
    
    List<AppNode> getNodesByServer(Server server);
    
    List<AppNode> getNodesByServerId(Long serverId);
    
    List<AppNode> getNodesByStatus(String status);
    
    List<AppNode> getNodesByHealthStatus(String healthStatus);
    
    List<AppNode> getNodesByServiceIdAndStatus(Long serviceId, String status);
    
    List<AppNode> getNodesByServiceIdAndHealthStatus(Long serviceId, String healthStatus);
    
    boolean deleteNode(Long id);
    
    AppNode updateNodeStatus(Long id, String status);
    
    AppNode updateNodeHealthStatus(Long id, String healthStatus);
    
    AppNode updateLastCheckTime(Long id);
    
    AppNode updateLastRestartTime(Long id);
}