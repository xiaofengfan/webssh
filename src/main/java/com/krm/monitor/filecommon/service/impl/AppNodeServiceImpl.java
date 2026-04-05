package com.krm.monitor.filecommon.service.impl;

import com.krm.monitor.filecommon.model.AppNode;
import com.krm.monitor.filecommon.model.AppService;
import com.krm.monitor.filecommon.model.Server;
import com.krm.monitor.filecommon.repository.AppNodeRepository;
import com.krm.monitor.filecommon.service.AppNodeService;
import com.krm.monitor.filecommon.service.ConfigVersionService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.List;

@Service
public class AppNodeServiceImpl implements AppNodeService {
    
    private static final Logger logger = LoggerFactory.getLogger(AppNodeServiceImpl.class);
    
    @Autowired
    private AppNodeRepository appNodeRepository;
    
    @Autowired
    private ConfigVersionService configVersionService;
    
    @Override
    @Transactional
    public AppNode saveNode(AppNode node) {
        boolean isNew = node.getId() == null;
        String changeType = isNew ? "create" : "update";
        String changeDescription = isNew ? "创建应用节点" : "更新应用节点";
        
        if (isNew) {
            node.setCreatedAt(new Date());
        }
        node.setUpdatedAt(new Date());
        logger.info("Saving app node: {}", node.getNodeName());
        
        AppNode saved = appNodeRepository.save(node);
        
        configVersionService.recordChange(saved.getId(), "app_node", changeType, 
                changeDescription + ": " + saved.getNodeName(), "system", saved);
        
        return saved;
    }
    
    @Override
    public AppNode getNodeById(Long id) {
        return appNodeRepository.findById(id).orElse(null);
    }
    
    @Override
    public List<AppNode> getAllNodes() {
        return appNodeRepository.findAll();
    }
    
    @Override
    public List<AppNode> getNodesByService(AppService service) {
        return appNodeRepository.findByService(service);
    }
    
    @Override
    public List<AppNode> getNodesByServiceId(Long serviceId) {
        return appNodeRepository.findByServiceId(serviceId);
    }
    
    @Override
    public List<AppNode> getNodesByServer(Server server) {
        return appNodeRepository.findByServer(server);
    }
    
    @Override
    public List<AppNode> getNodesByServerId(Long serverId) {
        return appNodeRepository.findByServerId(serverId);
    }
    
    @Override
    public List<AppNode> getNodesByStatus(String status) {
        return appNodeRepository.findByStatus(status);
    }
    
    @Override
    public List<AppNode> getNodesByHealthStatus(String healthStatus) {
        return appNodeRepository.findByHealthStatus(healthStatus);
    }
    
    @Override
    public List<AppNode> getNodesByServiceIdAndStatus(Long serviceId, String status) {
        return appNodeRepository.findByServiceIdAndStatus(serviceId, status);
    }
    
    @Override
    public List<AppNode> getNodesByServiceIdAndHealthStatus(Long serviceId, String healthStatus) {
        return appNodeRepository.findByServiceIdAndHealthStatus(serviceId, healthStatus);
    }
    
    @Override
    @Transactional
    public boolean deleteNode(Long id) {
        if (appNodeRepository.existsById(id)) {
            appNodeRepository.deleteById(id);
            logger.info("Deleted app node with id: {}", id);
            return true;
        }
        return false;
    }
    
    @Override
    @Transactional
    public AppNode updateNodeStatus(Long id, String status) {
        AppNode node = getNodeById(id);
        if (node != null) {
            node.setStatus(status);
            node.setUpdatedAt(new Date());
            return appNodeRepository.save(node);
        }
        return null;
    }
    
    @Override
    @Transactional
    public AppNode updateNodeHealthStatus(Long id, String healthStatus) {
        AppNode node = getNodeById(id);
        if (node != null) {
            node.setHealthStatus(healthStatus);
            node.setUpdatedAt(new Date());
            return appNodeRepository.save(node);
        }
        return null;
    }
    
    @Override
    @Transactional
    public AppNode updateLastCheckTime(Long id) {
        AppNode node = getNodeById(id);
        if (node != null) {
            node.setLastCheckTime(new Date());
            node.setUpdatedAt(new Date());
            return appNodeRepository.save(node);
        }
        return null;
    }
    
    @Override
    @Transactional
    public AppNode updateLastRestartTime(Long id) {
        AppNode node = getNodeById(id);
        if (node != null) {
            node.setLastRestartTime(new Date());
            node.setUpdatedAt(new Date());
            return appNodeRepository.save(node);
        }
        return null;
    }
}