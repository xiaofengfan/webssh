package com.krm.monitor.filecommon.controller;

import com.krm.monitor.filecommon.model.AppService;
import com.krm.monitor.filecommon.model.MonitorConfig;
import com.krm.monitor.filecommon.service.AppServiceService;
import com.krm.monitor.filecommon.service.MonitorConfigService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/appservice")
public class AppServiceController {
    
    private static final Logger logger = LoggerFactory.getLogger(AppServiceController.class);
    
    @Autowired
    private AppServiceService appServiceService;

    @Autowired
    private MonitorConfigService monitorConfigService;

    @GetMapping("/list")
    public String listServices(@RequestParam(required = false) Long serverId, Model model) {
        logger.info("Listing all services");
        List<AppService> services;
        if (serverId != null) {
            services = appServiceService.getServicesByServerId(serverId);
        } else {
            services = appServiceService.getAllServices();
        }
        List<String> categories = appServiceService.getAllCategories();
        model.addAttribute("services", services);
        model.addAttribute("categories", categories);
        model.addAttribute("selectedServerId", serverId);
        return "appservice/list";
    }
    
    @GetMapping("/add")
    public String showAddForm(Model model) {
        logger.info("Showing add service form");
        model.addAttribute("service", new AppService());
        model.addAttribute("categories", appServiceService.getAllCategories());
        return "appservice/form";
    }
    
    @GetMapping("/edit/{id}")
    public String showEditForm(@PathVariable Long id, Model model) {
        logger.info("Showing edit service form for id: {}", id);
        AppService service = appServiceService.getServiceById(id);
        if (service == null) {
            return "redirect:/appservice/list";
        }
        model.addAttribute("service", service);
        model.addAttribute("categories", appServiceService.getAllCategories());
        return "appservice/form";
    }
    
    @PostMapping("/save")
    @ResponseBody
    public Map<String, Object> saveService(@RequestBody AppService service) {
        Map<String, Object> result = new HashMap<>();
        try {
            appServiceService.saveService(service);
            result.put("success", true);
            result.put("message", "服务配置保存成功");
        } catch (Exception e) {
            logger.error("Error saving service", e);
            result.put("success", false);
            result.put("message", "保存失败: " + e.getMessage());
        }
        return result;
    }
    
    @PostMapping("/delete/{id}")
    @ResponseBody
    public Map<String, Object> deleteService(@PathVariable Long id) {
        Map<String, Object> result = new HashMap<>();
        try {
            boolean deleted = appServiceService.deleteService(id);
            if (deleted) {
                result.put("success", true);
                result.put("message", "服务配置删除成功");
            } else {
                result.put("success", false);
                result.put("message", "服务配置不存在");
            }
        } catch (Exception e) {
            logger.error("Error deleting service", e);
            result.put("success", false);
            result.put("message", "删除失败: " + e.getMessage());
        }
        return result;
    }
    
    @PostMapping("/start/{id}")
    @ResponseBody
    public Map<String, Object> startService(@PathVariable Long id) {
        Map<String, Object> result = new HashMap<>();
        try {
            boolean started = appServiceService.startService(id);
            if (started) {
                result.put("success", true);
                result.put("message", "服务启动成功");
            } else {
                result.put("success", false);
                result.put("message", "服务启动失败");
            }
        } catch (Exception e) {
            logger.error("Error starting service", e);
            result.put("success", false);
            result.put("message", "启动失败: " + e.getMessage());
        }
        return result;
    }
    
    @PostMapping("/stop/{id}")
    @ResponseBody
    public Map<String, Object> stopService(@PathVariable Long id) {
        Map<String, Object> result = new HashMap<>();
        try {
            boolean stopped = appServiceService.stopService(id);
            if (stopped) {
                result.put("success", true);
                result.put("message", "服务停止成功");
            } else {
                result.put("success", false);
                result.put("message", "服务停止失败");
            }
        } catch (Exception e) {
            logger.error("Error stopping service", e);
            result.put("success", false);
            result.put("message", "停止失败: " + e.getMessage());
        }
        return result;
    }
    
    @PostMapping("/restart/{id}")
    @ResponseBody
    public Map<String, Object> restartService(@PathVariable Long id) {
        Map<String, Object> result = new HashMap<>();
        try {
            boolean restarted = appServiceService.restartService(id);
            if (restarted) {
                result.put("success", true);
                result.put("message", "服务重启成功");
            } else {
                result.put("success", false);
                result.put("message", "服务重启失败");
            }
        } catch (Exception e) {
            logger.error("Error restarting service", e);
            result.put("success", false);
            result.put("message", "重启失败: " + e.getMessage());
        }
        return result;
    }
    
    @PostMapping("/check/{id}")
    @ResponseBody
    public Map<String, Object> checkServiceStatus(@PathVariable Long id) {
        Map<String, Object> result = new HashMap<>();
        try {
            boolean isRunning = appServiceService.checkServiceStatus(id);
            result.put("success", true);
            result.put("isRunning", isRunning);
        } catch (Exception e) {
            logger.error("Error checking service status", e);
            result.put("success", false);
            result.put("message", "检查失败: " + e.getMessage());
        }
        return result;
    }
    
    @PostMapping("/execute/{id}")
    @ResponseBody
    public Map<String, Object> executeCommand(
            @PathVariable Long id,
            @RequestBody Map<String, Object> request) {
        Map<String, Object> result = new HashMap<>();
        try {
            String commandType = (String) request.get("commandType");
            @SuppressWarnings("unchecked")
            Map<String, String> params = (Map<String, String>) request.get("params");
            
            Map<String, Object> execResult = appServiceService.executeCommand(id, commandType, params);
            result.putAll(execResult);
        } catch (Exception e) {
            logger.error("Error executing command", e);
            result.put("success", false);
            result.put("message", "执行失败: " + e.getMessage());
        }
        return result;
    }
    
    @GetMapping("/api/all")
    @ResponseBody
    public List<AppService> getAllServicesApi() {
        return appServiceService.getAllServices();
    }
    
    @GetMapping("/api/server/{serverId}")
    @ResponseBody
    public List<AppService> getServicesByServerApi(@PathVariable Long serverId) {
        return appServiceService.getServicesByServerId(serverId);
    }
    
    @GetMapping("/api/categories")
    @ResponseBody
    public List<String> getCategoriesApi() {
        return appServiceService.getAllCategories();
    }
    
    @GetMapping("/api/search")
    @ResponseBody
    public List<AppService> searchServicesApi(@RequestParam String keyword) {
        return appServiceService.searchServices(keyword);
    }
    
    @PostMapping("/api/{id}/status")
    @ResponseBody
    public Map<String, Object> updateServiceStatus(@PathVariable Long id, @RequestBody Map<String, String> request) {
        Map<String, Object> result = new HashMap<>();
        try {
            String status = request.get("status");
            AppService service = appServiceService.updateServiceStatus(id, status);
            if (service != null) {
                result.put("success", true);
                result.put("service", service);
            } else {
                result.put("success", false);
                result.put("message", "服务不存在");
            }
        } catch (Exception e) {
            logger.error("Error updating service status", e);
            result.put("success", false);
            result.put("message", "更新失败: " + e.getMessage());
        }
        return result;
    }

    @GetMapping("/api/{id}/monitor-tasks")
    @ResponseBody
    public Map<String, Object> getMonitorTasks(@PathVariable Long id) {
        Map<String, Object> result = new HashMap<>();
        try {
            List<MonitorConfig> configs = monitorConfigService.getConfigsByServiceId(id);
            result.put("success", true);
            result.put("tasks", configs);
            result.put("count", configs.size());
        } catch (Exception e) {
            logger.error("Error getting monitor tasks for service: {}", id, e);
            result.put("success", false);
            result.put("message", e.getMessage());
        }
        return result;
    }
}