package com.krm.monitor.filecommon.service.impl;

import com.krm.monitor.filecommon.model.AppService;
import com.krm.monitor.filecommon.repository.AppServiceRepository;
import com.krm.monitor.filecommon.service.AppServiceService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class AppServiceServiceImpl implements AppServiceService {
    
    private static final Logger logger = LoggerFactory.getLogger(AppServiceServiceImpl.class);
    
    @Autowired
    private AppServiceRepository appServiceRepository;
    
    @Override
    @Transactional
    public AppService saveService(AppService service) {
        boolean isNew = service.getId() == null;
        
        if (isNew) {
            service.setCreateTime(new Date());
            service.setLockVersion(1);
        } else {
            AppService existing = appServiceRepository.findById(service.getId()).orElse(null);
            if (existing != null) {
                service.setCreateTime(existing.getCreateTime());
                service.setLockVersion(existing.getLockVersion() + 1);
            }
        }
        service.setUpdateTime(new Date());
        service.setConfigVersion(generateConfigVersion());
        logger.info("Saving service: {}", service.getServiceName());
        
        return appServiceRepository.save(service);
    }
    
    private String generateConfigVersion() {
        return "v" + System.currentTimeMillis();
    }
    
    @Override
    public AppService getServiceById(Long id) {
        return appServiceRepository.findById(id).orElse(null);
    }
    
    @Override
    public List<AppService> getAllServices() {
        return appServiceRepository.findAll();
    }
    
    @Override
    public List<AppService> getServicesByServerId(Long serverId) {
        return appServiceRepository.findByServerId(serverId);
    }
    
    @Override
    public List<AppService> getServicesByCategory(String category) {
        return appServiceRepository.findByCategory(category);
    }
    
    @Override
    public List<AppService> getServicesByStatus(String status) {
        return appServiceRepository.findByStatus(status);
    }
    
    @Override
    public List<String> getAllCategories() {
        return appServiceRepository.findAllCategories();
    }
    
    @Override
    public AppService getServiceByCode(String serviceCode) {
        return appServiceRepository.findByServiceCode(serviceCode);
    }
    
    @Override
    public List<AppService> searchServices(String keyword) {
        return appServiceRepository.searchServices(keyword);
    }
    
    @Override
    @Transactional
    public boolean deleteService(Long id) {
        if (appServiceRepository.existsById(id)) {
            appServiceRepository.deleteById(id);
            logger.info("Deleted service with id: {}", id);
            return true;
        }
        return false;
    }
    
    @Override
    @Transactional
    public AppService updateServiceStatus(Long id, String status) {
        AppService service = getServiceById(id);
        if (service != null) {
            service.setStatus(status);
            service.setUpdateTime(new Date());
            return appServiceRepository.save(service);
        }
        return null;
    }
    
    @Override
    @Transactional
    public boolean startService(Long id) {
        AppService service = getServiceById(id);
        if (service == null) {
            logger.error("Service not found with id: {}", id);
            return false;
        }
        
        try {
            logger.info("Starting service: {}", service.getServiceName());
            
            Map<String, Object> result = executeCommandInternal(service, "start", null);
            boolean success = (Boolean) result.get("success");
            
            if (success) {
                service.setStatus("running");
                service.setLastRunTime(new Date());
                service.setLastRunStatus("success");
                appServiceRepository.save(service);
                logger.info("Service started successfully: {}", service.getServiceName());
            } else {
                service.setLastRunStatus("error");
                service.setLastError((String) result.get("error"));
                appServiceRepository.save(service);
                logger.error("Failed to start service: {}", service.getServiceName());
            }
            
            return success;
        } catch (Exception e) {
            logger.error("Error starting service: {}", service.getServiceName(), e);
            return false;
        }
    }
    
    @Override
    @Transactional
    public boolean stopService(Long id) {
        AppService service = getServiceById(id);
        if (service == null) {
            logger.error("Service not found with id: {}", id);
            return false;
        }
        
        try {
            logger.info("Stopping service: {}", service.getServiceName());
            
            Map<String, Object> result = executeCommandInternal(service, "stop", null);
            boolean success = (Boolean) result.get("success");
            
            if (success) {
                service.setStatus("stopped");
                service.setLastRunTime(new Date());
                service.setLastRunStatus("success");
                appServiceRepository.save(service);
                logger.info("Service stopped successfully: {}", service.getServiceName());
            } else {
                service.setLastRunStatus("error");
                service.setLastError((String) result.get("error"));
                appServiceRepository.save(service);
                logger.error("Failed to stop service: {}", service.getServiceName());
            }
            
            return success;
        } catch (Exception e) {
            logger.error("Error stopping service: {}", service.getServiceName(), e);
            return false;
        }
    }
    
    @Override
    @Transactional
    public boolean restartService(Long id) {
        AppService service = getServiceById(id);
        if (service == null) {
            logger.error("Service not found with id: {}", id);
            return false;
        }
        
        try {
            logger.info("Restarting service: {}", service.getServiceName());
            
            Map<String, Object> result = executeCommandInternal(service, "restart", null);
            boolean success = (Boolean) result.get("success");
            
            if (success) {
                service.setStatus("running");
                service.setLastRunTime(new Date());
                service.setLastRunStatus("success");
                appServiceRepository.save(service);
                logger.info("Service restarted successfully: {}", service.getServiceName());
            } else {
                service.setLastRunStatus("error");
                service.setLastError((String) result.get("error"));
                appServiceRepository.save(service);
                logger.error("Failed to restart service: {}", service.getServiceName());
            }
            
            return success;
        } catch (Exception e) {
            logger.error("Error restarting service: {}", service.getServiceName(), e);
            return false;
        }
    }
    
    @Override
    @Transactional
    public boolean checkServiceStatus(Long id) {
        AppService service = getServiceById(id);
        if (service == null) {
            logger.error("Service not found with id: {}", id);
            return false;
        }
        
        try {
            Map<String, Object> result = executeCommandInternal(service, "check", null);
            boolean isRunning = (Boolean) result.get("success");
            
            String newStatus = isRunning ? "running" : "stopped";
            if (!newStatus.equals(service.getStatus())) {
                service.setStatus(newStatus);
                service.setUpdateTime(new Date());
                appServiceRepository.save(service);
            }
            
            return isRunning;
        } catch (Exception e) {
            logger.error("Error checking service status: {}", service.getServiceName(), e);
            return false;
        }
    }
    
    @Override
    public Map<String, Object> executeCommand(Long id, String commandType, Map<String, String> params) {
        AppService service = getServiceById(id);
        if (service == null) {
            Map<String, Object> result = new HashMap<>();
            result.put("success", false);
            result.put("error", "Service not found");
            return result;
        }
        
        return executeCommandInternal(service, commandType, params);
    }
    
    private Map<String, Object> executeCommandInternal(AppService service, String commandType, Map<String, String> params) {
        Map<String, Object> result = new HashMap<>();
        
        try {
            String command = getCommand(service, commandType);
            
            if (command == null || command.trim().isEmpty()) {
                result.put("success", false);
                result.put("error", "Command not configured for type: " + commandType);
                return result;
            }
            
            if ("template".equals(service.getCommandType())) {
                command = applyTemplate(command, params);
            }
            
            logger.debug("Executing command: {}", command);
            
            Process process = Runtime.getRuntime().exec(command);
            int exitCode = process.waitFor();
            
            result.put("success", exitCode == 0);
            result.put("exitCode", exitCode);
            
            if (exitCode == 0) {
                result.put("message", "Command executed successfully");
            } else {
                result.put("error", "Command failed with exit code: " + exitCode);
            }
            
        } catch (Exception e) {
            result.put("success", false);
            result.put("error", e.getMessage());
            logger.error("Error executing command", e);
        }
        
        return result;
    }
    
    private String getCommand(AppService service, String commandType) {
        switch (commandType) {
            case "start":
                return service.getStartCommand();
            case "stop":
                return service.getStopCommand();
            case "restart":
                return service.getRestartCommand();
            case "check":
                return service.getCheckCommand();
            default:
                return null;
        }
    }
    
    private String applyTemplate(String template, Map<String, String> params) {
        if (template == null || params == null) {
            return template;
        }
        
        String result = template;
        for (Map.Entry<String, String> entry : params.entrySet()) {
            result = result.replace("${" + entry.getKey() + "}", entry.getValue());
        }
        
        return result;
    }
}