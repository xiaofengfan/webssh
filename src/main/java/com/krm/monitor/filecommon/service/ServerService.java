package com.krm.monitor.filecommon.service;

import com.krm.monitor.filecommon.model.Server;

import java.util.List;

public interface ServerService {
    
    Server saveServer(Server server);
    
    Server getServerById(Long id);
    
    List<Server> getAllServers();
    
    List<Server> getServersByCategory(String category);
    
    List<Server> getServersByStatus(String status);
    
    List<String> getAllCategories();
    
    Server getServerByCode(String serverCode);
    
    Server getServerByIp(String ipAddress);
    
    List<Server> searchServers(String keyword);
    
    boolean deleteServer(Long id);
    
    Server updateServerStatus(Long id, String status);
    
    Server updateServerLoadCapacity(Long id, Integer loadCapacity);
}