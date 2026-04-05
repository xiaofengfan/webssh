package com.krm.monitor.filecommon.service;

import com.krm.monitor.filecommon.model.AppService;

import java.util.List;
import java.util.Map;

public interface AppServiceService {
    
    AppService saveService(AppService service);
    
    AppService getServiceById(Long id);
    
    List<AppService> getAllServices();
    
    List<AppService> getServicesByServerId(Long serverId);
    
    List<AppService> getServicesByCategory(String category);
    
    List<AppService> getServicesByStatus(String status);
    
    List<String> getAllCategories();
    
    AppService getServiceByCode(String serviceCode);
    
    List<AppService> searchServices(String keyword);
    
    boolean deleteService(Long id);
    
    AppService updateServiceStatus(Long id, String status);
    
    boolean startService(Long id);
    
    boolean stopService(Long id);
    
    boolean restartService(Long id);
    
    boolean checkServiceStatus(Long id);
    
    Map<String, Object> executeCommand(Long id, String commandType, Map<String, String> params);
}