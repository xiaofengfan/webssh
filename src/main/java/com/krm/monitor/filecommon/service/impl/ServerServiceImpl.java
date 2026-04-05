package com.krm.monitor.filecommon.service.impl;

import com.krm.monitor.filecommon.model.Server;
import com.krm.monitor.filecommon.repository.ServerRepository;
import com.krm.monitor.filecommon.service.ServerService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.List;

@Service
public class ServerServiceImpl implements ServerService {
    
    private static final Logger logger = LoggerFactory.getLogger(ServerServiceImpl.class);
    
    @Autowired
    private ServerRepository serverRepository;
    
    @Override
    @Transactional
    public Server saveServer(Server server) {
        boolean isNew = server.getId() == null;
        
        if (isNew) {
            server.setCreateTime(new Date());
            server.setVersion(1);
        } else {
            Server existing = serverRepository.findById(server.getId()).orElse(null);
            if (existing != null) {
                server.setCreateTime(existing.getCreateTime());
                server.setVersion(existing.getVersion() + 1);
            }
        }
        server.setUpdateTime(new Date());
        logger.info("Saving server: {}", server.getServerName());
        
        return serverRepository.save(server);
    }
    
    @Override
    public Server getServerById(Long id) {
        return serverRepository.findById(id).orElse(null);
    }
    
    @Override
    public List<Server> getAllServers() {
        return serverRepository.findAll();
    }
    
    @Override
    public List<Server> getServersByCategory(String category) {
        return serverRepository.findByCategory(category);
    }
    
    @Override
    public List<Server> getServersByStatus(String status) {
        return serverRepository.findByStatus(status);
    }
    
    @Override
    public List<String> getAllCategories() {
        return serverRepository.findAllCategories();
    }
    
    @Override
    public Server getServerByCode(String serverCode) {
        return serverRepository.findByServerCode(serverCode);
    }
    
    @Override
    public Server getServerByIp(String ipAddress) {
        return serverRepository.findByIpAddress(ipAddress);
    }
    
    @Override
    public List<Server> searchServers(String keyword) {
        return serverRepository.searchServers(keyword);
    }
    
    @Override
    @Transactional
    public boolean deleteServer(Long id) {
        if (serverRepository.existsById(id)) {
            serverRepository.deleteById(id);
            logger.info("Deleted server with id: {}", id);
            return true;
        }
        return false;
    }
    
    @Override
    @Transactional
    public Server updateServerStatus(Long id, String status) {
        Server server = getServerById(id);
        if (server != null) {
            server.setStatus(status);
            server.setUpdateTime(new Date());
            return serverRepository.save(server);
        }
        return null;
    }
    
    @Override
    @Transactional
    public Server updateServerLoadCapacity(Long id, Integer loadCapacity) {
        Server server = getServerById(id);
        if (server != null) {
            server.setLoadCapacity(loadCapacity);
            server.setUpdateTime(new Date());
            return serverRepository.save(server);
        }
        return null;
    }
}