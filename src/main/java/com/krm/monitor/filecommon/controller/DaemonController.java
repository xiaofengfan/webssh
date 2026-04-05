package com.krm.monitor.filecommon.controller;

import com.krm.monitor.filecommon.model.AppService;
import com.krm.monitor.filecommon.model.AppNode;
import com.krm.monitor.filecommon.model.MonitorResult;
import com.krm.monitor.filecommon.model.HandlingRecord;
import com.krm.monitor.filecommon.model.NotificationRecord;
import com.krm.monitor.filecommon.model.DaemonLog;
import com.krm.monitor.filecommon.service.AppServiceService;
import com.krm.monitor.filecommon.service.AppNodeService;
import com.krm.monitor.filecommon.service.MonitorService;
import com.krm.monitor.filecommon.service.DisposalService;
import com.krm.monitor.filecommon.service.DaemonLogService;
import com.krm.monitor.filecommon.service.SystemMonitorService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Collections;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/daemon")
public class DaemonController {

    @Autowired
    private AppServiceService appServiceService;

    @Autowired
    private AppNodeService appNodeService;

    @Autowired
    private MonitorService monitorService;

    @Autowired
    private DisposalService disposalService;

    @Autowired
    private DaemonLogService daemonLogService;

    @Autowired
    private SystemMonitorService systemMonitorService;

    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        List<AppService> services = appServiceService.getAllServices();

        long runningCount = services.stream().filter(s -> "running".equals(s.getStatus())).count();
        long errorCount = services.stream().filter(s -> "error".equals(s.getStatus())).count();
        long stoppedCount = services.stream().filter(s -> "stopped".equals(s.getStatus())).count();
        long maintenanceCount = services.stream().filter(s -> "maintenance".equals(s.getStatus())).count();

        long totalCount = services.size();
        long alertEnabledCount = services.stream().filter(s -> Boolean.TRUE.equals(s.getEnableAlert())).count();

        long errorLogCount = daemonLogService.countByLogLevel(DaemonLog.LOG_LEVEL_ERROR);
        long warnLogCount = daemonLogService.countByLogLevel(DaemonLog.LOG_LEVEL_WARN);
        long handledCount = daemonLogService.countByLogLevel(DaemonLog.LOG_LEVEL_INFO);

        List<DaemonLog> allErrorLogs = daemonLogService.getLogsByLogLevel(DaemonLog.LOG_LEVEL_ERROR, 50);
        List<DaemonLog> recentHandledLogs = daemonLogService.getLogsByLogLevel(DaemonLog.LOG_LEVEL_INFO, 50);

        List<DaemonLog> recentHandlingLogs = daemonLogService.getRecentLogs(20);

        model.addAttribute("services", services);
        model.addAttribute("runningCount", runningCount);
        model.addAttribute("errorCount", errorCount);
        model.addAttribute("stoppedCount", stoppedCount);
        model.addAttribute("maintenanceCount", maintenanceCount);
        model.addAttribute("totalCount", totalCount);
        model.addAttribute("alertEnabledCount", alertEnabledCount);
        model.addAttribute("errorLogCount", errorLogCount);
        model.addAttribute("warnLogCount", warnLogCount);
        model.addAttribute("handledCount", handledCount);
        model.addAttribute("recentHandlingLogs", recentHandlingLogs);
        model.addAttribute("errorLogs", allErrorLogs);
        model.addAttribute("handledLogs", recentHandledLogs);

        return "daemon/dashboard";
    }

    @GetMapping("/logs")
    public String logs(Model model,
                      @RequestParam(defaultValue = "0") int page,
                      @RequestParam(defaultValue = "20") int size,
                      @RequestParam(required = false) Long serviceId,
                      @RequestParam(required = false) String logType,
                      @RequestParam(required = false) String logLevel) {
        Page<DaemonLog> logPage;

        if (serviceId != null) {
            List<DaemonLog> logs = daemonLogService.getLogsByServiceId(serviceId, 1000);
            int fromIndex = page * size;
            int toIndex = Math.min(fromIndex + size, logs.size());
            List<DaemonLog> pageContent = fromIndex < logs.size() ? logs.subList(fromIndex, toIndex) : Collections.emptyList();
            logPage = new org.springframework.data.domain.PageImpl<>(pageContent, org.springframework.data.domain.PageRequest.of(page, size), logs.size());
        } else if (logType != null && !logType.isEmpty()) {
            List<DaemonLog> logs = daemonLogService.getLogsByLogType(logType, 1000);
            int fromIndex = page * size;
            int toIndex = Math.min(fromIndex + size, logs.size());
            List<DaemonLog> pageContent = fromIndex < logs.size() ? logs.subList(fromIndex, toIndex) : Collections.emptyList();
            logPage = new org.springframework.data.domain.PageImpl<>(pageContent, org.springframework.data.domain.PageRequest.of(page, size), logs.size());
        } else if (logLevel != null && !logLevel.isEmpty()) {
            List<DaemonLog> logs = daemonLogService.getLogsByLogLevel(logLevel, 1000);
            int fromIndex = page * size;
            int toIndex = Math.min(fromIndex + size, logs.size());
            List<DaemonLog> pageContent = fromIndex < logs.size() ? logs.subList(fromIndex, toIndex) : Collections.emptyList();
            logPage = new org.springframework.data.domain.PageImpl<>(pageContent, org.springframework.data.domain.PageRequest.of(page, size), logs.size());
        } else {
            List<DaemonLog> logs = daemonLogService.getRecentLogs(1000);
            int fromIndex = page * size;
            int toIndex = Math.min(fromIndex + size, logs.size());
            List<DaemonLog> pageContent = fromIndex < logs.size() ? logs.subList(fromIndex, toIndex) : Collections.emptyList();
            logPage = new org.springframework.data.domain.PageImpl<>(pageContent, org.springframework.data.domain.PageRequest.of(page, size), logs.size());
        }

        List<AppService> services = appServiceService.getAllServices();

        List<DaemonLog> monitorLogs = daemonLogService.getLogsByLogType("MONITOR", 100);
        List<DaemonLog> handlingLogs = daemonLogService.getLogsByLogType("HANDLING", 100);
        List<DaemonLog> serverErrorLogs = daemonLogService.getLogsByLogLevel("ERROR", 100);

        long monitorLogCount = daemonLogService.countByLogType("MONITOR");
        long handlingLogCount = daemonLogService.countByLogType("HANDLING");
        long serverErrorLogCount = daemonLogService.countByLogLevel("ERROR");

        model.addAttribute("logs", logPage.getContent());
        model.addAttribute("logPage", logPage);
        model.addAttribute("services", services);
        model.addAttribute("currentServiceId", serviceId);
        model.addAttribute("currentLogType", logType);
        model.addAttribute("currentLogLevel", logLevel);
        model.addAttribute("monitorLogs", monitorLogs);
        model.addAttribute("handlingLogs", handlingLogs);
        model.addAttribute("serverErrorLogs", serverErrorLogs);
        model.addAttribute("monitorLogCount", monitorLogCount);
        model.addAttribute("handlingLogCount", handlingLogCount);
        model.addAttribute("serverErrorLogCount", serverErrorLogCount);

        return "daemon/logs";
    }

    @GetMapping("/api/logs/recent")
    @ResponseBody
    public List<DaemonLog> getRecentLogs(@RequestParam(defaultValue = "10") int limit) {
        return daemonLogService.getRecentLogs(limit);
    }

    @GetMapping("/api/logs/service/{serviceId}")
    @ResponseBody
    public List<DaemonLog> getLogsByService(@PathVariable Long serviceId,
                                           @RequestParam(defaultValue = "50") int limit) {
        return daemonLogService.getLogsByServiceId(serviceId, limit);
    }

    @GetMapping("/api/logs/statistics")
    @ResponseBody
    public Map<String, Object> getLogStatistics() {
        Map<String, Object> stats = new HashMap<>();
        stats.put("errorCount", daemonLogService.countByLogLevel(DaemonLog.LOG_LEVEL_ERROR));
        stats.put("warnCount", daemonLogService.countByLogLevel(DaemonLog.LOG_LEVEL_WARN));
        stats.put("infoCount", daemonLogService.countByLogLevel(DaemonLog.LOG_LEVEL_INFO));
        stats.put("debugCount", daemonLogService.countByLogLevel(DaemonLog.LOG_LEVEL_DEBUG));
        stats.put("monitorCount", daemonLogService.countByLogType("MONITOR"));
        stats.put("handlingCount", daemonLogService.countByLogType("HANDLING"));
        stats.put("byType", daemonLogService.getLogStatistics());
        return stats;
    }

    @GetMapping("/api/logs")
    @ResponseBody
    public Page<DaemonLog> getLogs(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) Long serviceId,
            @RequestParam(required = false) String logType,
            @RequestParam(required = false) String logLevel) {

        List<DaemonLog> logs;
        PageRequest pageRequest = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "logTime"));

        if (serviceId != null) {
            logs = daemonLogService.getLogsByServiceId(serviceId, 1000);
        } else if (logType != null && !logType.isEmpty()) {
            logs = daemonLogService.getLogsByLogType(logType, 1000);
        } else if (logLevel != null && !logLevel.isEmpty()) {
            logs = daemonLogService.getLogsByLogLevel(logLevel, 1000);
        } else {
            logs = daemonLogService.getRecentLogs(1000);
        }

        int fromIndex = page * size;
        int toIndex = Math.min(fromIndex + size, logs.size());
        List<DaemonLog> pageContent = fromIndex < logs.size() ? logs.subList(fromIndex, toIndex) : Collections.emptyList();

        return new org.springframework.data.domain.PageImpl<>(pageContent, pageRequest, logs.size());
    }

    @GetMapping("/api/logs/type/{type}")
    @ResponseBody
    public Page<DaemonLog> getLogsByType(
            @PathVariable String type,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "50") int size) {

        List<DaemonLog> logs = daemonLogService.getLogsByLogType(type, 1000);
        PageRequest pageRequest = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "logTime"));

        int fromIndex = page * size;
        int toIndex = Math.min(fromIndex + size, logs.size());
        List<DaemonLog> pageContent = fromIndex < logs.size() ? logs.subList(fromIndex, toIndex) : Collections.emptyList();

        return new org.springframework.data.domain.PageImpl<>(pageContent, pageRequest, logs.size());
    }

    @GetMapping("/api/logs/level/{level}")
    @ResponseBody
    public Page<DaemonLog> getLogsByLevel(
            @PathVariable String level,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "50") int size) {

        List<DaemonLog> logs = daemonLogService.getLogsByLogLevel(level, 1000);
        PageRequest pageRequest = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "logTime"));

        int fromIndex = page * size;
        int toIndex = Math.min(fromIndex + size, logs.size());
        List<DaemonLog> pageContent = fromIndex < logs.size() ? logs.subList(fromIndex, toIndex) : Collections.emptyList();

        return new org.springframework.data.domain.PageImpl<>(pageContent, pageRequest, logs.size());
    }

    @GetMapping("/nodeList")
    public String nodeList(Model model) {
        List<AppNode> nodes = appNodeService.getAllNodes();
        model.addAttribute("nodes", nodes);
        return "daemon/nodeList";
    }

    @GetMapping("/serviceDetail/{id}")
    public String serviceDetail(@PathVariable Long id, Model model) {
        AppService service = appServiceService.getServiceById(id);
        List<AppNode> nodes = appNodeService.getNodesByServiceId(id);
        List<MonitorResult> monitorResults = monitorService.getMonitorResultsByServiceId(id, 50);
        List<HandlingRecord> handlingRecords = disposalService.getHandlingRecordsByServiceId(id, 50);
        List<NotificationRecord> notificationRecords = disposalService.getNotificationRecordsByServiceId(id, 50);
        List<DaemonLog> daemonLogs = daemonLogService.getLogsByServiceId(id, 100);

        model.addAttribute("service", service);
        model.addAttribute("nodes", nodes);
        model.addAttribute("monitorResults", monitorResults);
        model.addAttribute("handlingRecords", handlingRecords);
        model.addAttribute("notificationRecords", notificationRecords);
        model.addAttribute("daemonLogs", daemonLogs);

        return "daemon/serviceDetail";
    }

    @PostMapping("/restartService/{id}")
    @ResponseBody
    public Map<String, Object> restartService(@PathVariable Long id) {
        AppService service = appServiceService.getServiceById(id);
        HandlingRecord record = disposalService.executeRestart(service);

        daemonLogService.logRestart(service,
            "手动重启服务",
            "success".equals(record.getStatus()) ? DaemonLog.RESULT_SUCCESS : DaemonLog.RESULT_FAILURE,
            record.getErrorMessage(),
            record.getExecutionTime() != null ? record.getExecutionTime().longValue() : null);

        Map<String, Object> result = new HashMap<>();
        result.put("success", "success".equals(record.getStatus()));
        result.put("message", "success".equals(record.getStatus()) ? "服务重启成功" : "服务重启失败: " + record.getErrorMessage());
        return result;
    }

    @PostMapping("/restartNode/{id}")
    @ResponseBody
    public Map<String, Object> restartNode(@PathVariable Long id) {
        AppNode node = appNodeService.getNodeById(id);
        HandlingRecord record = disposalService.executeRestart(node);

        Map<String, Object> result = new HashMap<>();
        result.put("success", "success".equals(record.getStatus()));
        result.put("message", "success".equals(record.getStatus()) ? "节点重启成功" : "节点重启失败: " + record.getErrorMessage());
        return result;
    }

    @PostMapping("/executeMonitor/{id}")
    @ResponseBody
    public Map<String, Object> executeMonitor(@PathVariable Long id) {
        AppService service = appServiceService.getServiceById(id);
        List<MonitorResult> results = monitorService.executeMonitorsByServiceId(id);
        long successCount = results.stream().filter(r -> "success".equals(r.getStatus())).count();

        String resultMsg = String.format("监测执行完成，成功: %d, 失败: %d", successCount, results.size() - successCount);
        daemonLogService.logMonitor(service, resultMsg,
            successCount == results.size() ? DaemonLog.RESULT_SUCCESS :
                (successCount > 0 ? DaemonLog.RESULT_PARTIAL : DaemonLog.RESULT_FAILURE));

        Map<String, Object> result = new HashMap<>();
        result.put("success", successCount == results.size());
        result.put("message", resultMsg);
        return result;
    }

    @GetMapping("/api/statusCounts")
    @ResponseBody
    public Map<String, Long> getStatusCounts() {
        List<AppService> services = appServiceService.getAllServices();

        long runningCount = services.stream().filter(s -> "running".equals(s.getStatus())).count();
        long errorCount = services.stream().filter(s -> "error".equals(s.getStatus())).count();
        long stoppedCount = services.stream().filter(s -> "stopped".equals(s.getStatus())).count();

        Map<String, Long> result = new HashMap<>();
        result.put("running", runningCount);
        result.put("error", errorCount);
        result.put("stopped", stoppedCount);
        return result;
    }

    @GetMapping("/api/metrics")
    @ResponseBody
    public Map<String, Object> getMetrics() {
        Map<String, Object> metrics = new HashMap<>();
        metrics.put("systemMetrics", systemMonitorService.getCurrentMetrics());
        metrics.put("jvmMetrics", systemMonitorService.getJvmMetrics());
        return metrics;
    }

}