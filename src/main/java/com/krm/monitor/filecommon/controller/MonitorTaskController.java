package com.krm.monitor.filecommon.controller;

import com.krm.monitor.filecommon.model.AppService;
import com.krm.monitor.filecommon.model.MonitorConfig;
import com.krm.monitor.filecommon.model.MonitorResult;
import com.krm.monitor.filecommon.scheduler.MonitorScheduler;
import com.krm.monitor.filecommon.service.AppServiceService;
import com.krm.monitor.filecommon.service.MonitorConfigService;
import com.krm.monitor.filecommon.service.MonitorService;
import com.krm.monitor.filecommon.service.DaemonLogService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/monitor-task")
public class MonitorTaskController {

    private static final Logger logger = LoggerFactory.getLogger(MonitorTaskController.class);

    @Autowired
    private MonitorConfigService monitorConfigService;

    @Autowired
    private MonitorService monitorService;

    @Autowired
    private AppServiceService appServiceService;

    @Autowired
    private DaemonLogService daemonLogService;

    @Autowired
    private MonitorScheduler monitorScheduler;

    @GetMapping("/list")
    public String listTasks(Model model,
                           @RequestParam(required = false) Long serviceId,
                           @RequestParam(required = false) String monitorType,
                           @RequestParam(required = false) Boolean enabled) {
        List<MonitorConfig> configs;
        if (serviceId != null) {
            configs = monitorConfigService.getConfigsByServiceId(serviceId);
        } else {
            configs = monitorConfigService.getAllConfigs();
        }

        if (monitorType != null && !monitorType.isEmpty()) {
            configs = configs.stream()
                    .filter(c -> monitorType.equals(c.getMonitorType()))
                    .collect(Collectors.toList());
        }

        if (enabled != null) {
            configs = configs.stream()
                    .filter(c -> enabled.equals(c.isEnabled()))
                    .collect(Collectors.toList());
        }

        List<AppService> services = appServiceService.getAllServices();
        long runningCount = configs.stream().filter(MonitorConfig::isEnabled).count();
        long totalCount = configs.size();

        model.addAttribute("configs", configs);
        model.addAttribute("services", services);
        model.addAttribute("totalCount", totalCount);
        model.addAttribute("enabledCount", runningCount);
        model.addAttribute("selectedServiceId", serviceId);
        model.addAttribute("selectedMonitorType", monitorType);
        model.addAttribute("selectedEnabled", enabled);

        return "monitor-task/list";
    }

    @GetMapping("/detail/{id}")
    public String taskDetail(@PathVariable Long id, Model model) {
        MonitorConfig config = monitorConfigService.getConfigById(id);
        if (config == null) {
            return "redirect:/monitor-task/list";
        }

        Long serviceId = config.getService() != null ? config.getService().getId() : null;
        List<MonitorResult> results = monitorService.getMonitorResultsByConfigId(id, 50);
        List<com.krm.monitor.filecommon.model.DaemonLog> logs = serviceId != null
                ? daemonLogService.getLogsByServiceId(serviceId, 100)
                : new java.util.ArrayList<>();

        model.addAttribute("config", config);
        model.addAttribute("results", results);
        model.addAttribute("logs", logs);

        return "monitor-task/detail";
    }

    @GetMapping("/service/{serviceId}")
    public String tasksByService(@PathVariable Long serviceId, Model model) {
        AppService service = appServiceService.getServiceById(serviceId);
        if (service == null) {
            return "redirect:/monitor-task/list";
        }

        List<MonitorConfig> configs = monitorConfigService.getConfigsByServiceId(serviceId);
        List<MonitorResult> results = monitorService.getMonitorResultsByServiceId(serviceId, 50);

        model.addAttribute("service", service);
        model.addAttribute("configs", configs);
        model.addAttribute("results", results);

        return "monitor-task/service-tasks";
    }

    @GetMapping("/api/list")
    @ResponseBody
    public Map<String, Object> getTasks(
            @RequestParam(required = false) Long serviceId,
            @RequestParam(required = false) String monitorType,
            @RequestParam(required = false) Boolean enabled) {
        Map<String, Object> result = new HashMap<>();
        try {
            List<MonitorConfig> configs;
            if (serviceId != null) {
                configs = monitorConfigService.getConfigsByServiceId(serviceId);
            } else {
                configs = monitorConfigService.getAllConfigs();
            }

            if (monitorType != null && !monitorType.isEmpty()) {
                configs = configs.stream()
                        .filter(c -> monitorType.equals(c.getMonitorType()))
                        .collect(Collectors.toList());
            }

            if (enabled != null) {
                configs = configs.stream()
                        .filter(c -> enabled.equals(c.isEnabled()))
                        .collect(Collectors.toList());
            }

            result.put("success", true);
            result.put("tasks", configs);
            result.put("totalCount", configs.size());
            result.put("enabledCount", configs.stream().filter(MonitorConfig::isEnabled).count());
        } catch (Exception e) {
            logger.error("Error getting tasks", e);
            result.put("success", false);
            result.put("message", e.getMessage());
        }
        return result;
    }

    @GetMapping("/api/{id}")
    @ResponseBody
    public Map<String, Object> getTask(@PathVariable Long id) {
        Map<String, Object> result = new HashMap<>();
        try {
            MonitorConfig config = monitorConfigService.getConfigById(id);
            if (config != null) {
                result.put("success", true);
                result.put("task", config);
            } else {
                result.put("success", false);
                result.put("message", "任务不存在");
            }
        } catch (Exception e) {
            logger.error("Error getting task: {}", id, e);
            result.put("success", false);
            result.put("message", e.getMessage());
        }
        return result;
    }

    @PostMapping("/api/save")
    @ResponseBody
    @Transactional
    public Map<String, Object> saveTask(@RequestBody MonitorConfig config) {
        Map<String, Object> result = new HashMap<>();
        try {
            if (config.getService() != null && config.getService().getId() != null) {
                Long serviceId = config.getService().getId();
                AppService service = appServiceService.getServiceById(serviceId);
                config.setService(service);
            }
            MonitorConfig saved = monitorConfigService.saveConfig(config);
            result.put("success", true);
            result.put("task", saved);
            result.put("message", "任务保存成功");
        } catch (Exception e) {
            logger.error("Error saving task", e);
            result.put("success", false);
            result.put("message", e.getMessage());
        }
        return result;
    }

    @PostMapping("/api/delete/{id}")
    @ResponseBody
    public Map<String, Object> deleteTask(@PathVariable Long id) {
        Map<String, Object> result = new HashMap<>();
        try {
            boolean deleted = monitorConfigService.deleteConfig(id);
            result.put("success", deleted);
            result.put("message", deleted ? "任务删除成功" : "任务不存在");
        } catch (Exception e) {
            logger.error("Error deleting task: {}", id, e);
            result.put("success", false);
            result.put("message", e.getMessage());
        }
        return result;
    }

    @PostMapping("/api/stop/{id}")
    @ResponseBody
    public Map<String, Object> stopTask(@PathVariable Long id) {
        Map<String, Object> result = new HashMap<>();
        try {
            MonitorConfig config = monitorConfigService.updateConfigStatus(id, false);
            if (config != null) {
                monitorScheduler.clearExecutionTime(id);
                result.put("success", true);
                result.put("message", "任务已停止");
            } else {
                result.put("success", false);
                result.put("message", "任务不存在");
            }
        } catch (Exception e) {
            logger.error("Error stopping task: {}", id, e);
            result.put("success", false);
            result.put("message", e.getMessage());
        }
        return result;
    }

    @PostMapping("/api/start/{id}")
    @ResponseBody
    public Map<String, Object> startTask(@PathVariable Long id) {
        Map<String, Object> result = new HashMap<>();
        try {
            MonitorConfig config = monitorConfigService.updateConfigStatus(id, true);
            if (config != null) {
                monitorScheduler.clearExecutionTime(id);
                result.put("success", true);
                result.put("message", "任务已启动");
            } else {
                result.put("success", false);
                result.put("message", "任务不存在");
            }
        } catch (Exception e) {
            logger.error("Error starting task: {}", id, e);
            result.put("success", false);
            result.put("message", e.getMessage());
        }
        return result;
    }

    @PostMapping("/api/toggle/{id}")
    @ResponseBody
    public Map<String, Object> toggleTask(@PathVariable Long id) {
        Map<String, Object> result = new HashMap<>();
        try {
            MonitorConfig config = monitorConfigService.getConfigById(id);
            if (config != null) {
                boolean newStatus = !config.isEnabled();
                monitorConfigService.updateConfigStatus(id, newStatus);
                monitorScheduler.clearExecutionTime(id);
                result.put("success", true);
                result.put("enabled", newStatus);
                result.put("message", newStatus ? "任务已启用" : "任务已禁用");
            } else {
                result.put("success", false);
                result.put("message", "任务不存在");
            }
        } catch (Exception e) {
            logger.error("Error toggling task: {}", id, e);
            result.put("success", false);
            result.put("message", e.getMessage());
        }
        return result;
    }

    @PostMapping("/api/execute/{id}")
    @ResponseBody
    public Map<String, Object> executeTask(@PathVariable Long id) {
        Map<String, Object> result = new HashMap<>();
        try {
            MonitorConfig config = monitorConfigService.getConfigById(id);
            if (config == null) {
                result.put("success", false);
                result.put("message", "任务不存在");
                return result;
            }

            monitorScheduler.clearExecutionTime(id);
            MonitorResult monitorResult = monitorService.executeMonitorById(id);

            result.put("success", "success".equals(monitorResult.getStatus()));
            result.put("result", monitorResult);
            result.put("message", "任务执行" + ("success".equals(monitorResult.getStatus()) ? "成功" : "失败"));
        } catch (Exception e) {
            logger.error("Error executing task: {}", id, e);
            result.put("success", false);
            result.put("message", e.getMessage());
        }
        return result;
    }

    @GetMapping("/api/results/{configId}")
    @ResponseBody
    public Map<String, Object> getTaskResults(
            @PathVariable Long configId,
            @RequestParam(defaultValue = "50") int limit) {
        Map<String, Object> result = new HashMap<>();
        try {
            List<MonitorResult> results = monitorService.getMonitorResultsByConfigId(configId, limit);
            result.put("success", true);
            result.put("results", results);
        } catch (Exception e) {
            logger.error("Error getting results for config: {}", configId, e);
            result.put("success", false);
            result.put("message", e.getMessage());
        }
        return result;
    }

    @GetMapping("/api/statistics")
    @ResponseBody
    public Map<String, Object> getStatistics() {
        Map<String, Object> result = new HashMap<>();
        try {
            List<MonitorConfig> configs = monitorConfigService.getAllConfigs();
            long totalCount = configs.size();
            long enabledCount = configs.stream().filter(MonitorConfig::isEnabled).count();
            long apiCount = configs.stream().filter(c -> "api".equals(c.getMonitorType())).count();
            long commandCount = configs.stream().filter(c -> "command".equals(c.getMonitorType())).count();

            result.put("success", true);
            result.put("totalCount", totalCount);
            result.put("enabledCount", enabledCount);
            result.put("disabledCount", totalCount - enabledCount);
            result.put("apiCount", apiCount);
            result.put("commandCount", commandCount);
        } catch (Exception e) {
            logger.error("Error getting statistics", e);
            result.put("success", false);
            result.put("message", e.getMessage());
        }
        return result;
    }
}