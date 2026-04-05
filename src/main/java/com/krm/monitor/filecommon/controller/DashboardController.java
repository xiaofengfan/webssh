package com.krm.monitor.filecommon.controller;

import com.krm.monitor.filecommon.model.AppService;
import com.krm.monitor.filecommon.model.Server;
import com.krm.monitor.filecommon.service.AppServiceService;
import com.krm.monitor.filecommon.service.MonitorDashboardService;
import com.krm.monitor.filecommon.service.ServerService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/dashboard")
public class DashboardController {

    private static final Logger logger = LoggerFactory.getLogger(DashboardController.class);

    @Autowired
    private MonitorDashboardService dashboardService;

    @Autowired
    private ServerService serverService;

    @Autowired
    private AppServiceService appServiceService;

    @GetMapping({"", "/", "/index"})
    public String index(Model model) {
        logger.info("Opening unified monitor dashboard");

        MonitorDashboardService.DashboardData data = dashboardService.getDashboardData();
        model.addAttribute("servers", data.getServers());
        model.addAttribute("services", data.getServices());
        model.addAttribute("statistics", data.getStatistics());

        List<AppService> alertServices = dashboardService.getAlertServices();
        model.addAttribute("alertServices", alertServices);
        model.addAttribute("alertServiceCount", alertServices.size());

        return "dashboard/index";
    }

    @GetMapping("/api/data")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> getDashboardData() {
        Map<String, Object> result = new HashMap<>();

        try {
            MonitorDashboardService.DashboardData data = dashboardService.getDashboardData();
            result.put("success", true);
            result.put("servers", data.getServers());
            result.put("services", data.getServices());
            result.put("statistics", data.getStatistics());
            result.put("alertServices", dashboardService.getAlertServices());
            result.put("alertServiceCount", dashboardService.getAlertServices().size());
        } catch (Exception e) {
            logger.error("Error getting dashboard data", e);
            result.put("success", false);
            result.put("message", e.getMessage());
        }

        return ResponseEntity.ok(result);
    }

    @GetMapping("/api/alert/statistics")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> getAlertStatistics() {
        Map<String, Object> result = new HashMap<>();

        try {
            Map<String, Object> alertStats = dashboardService.getAlertStatistics();
            result.put("success", true);
            result.putAll(alertStats);
        } catch (Exception e) {
            logger.error("Error getting alert statistics", e);
            result.put("success", false);
            result.put("message", e.getMessage());
        }

        return ResponseEntity.ok(result);
    }

    @GetMapping("/api/alert/services")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> getAlertServices() {
        Map<String, Object> result = new HashMap<>();

        try {
            List<AppService> alertServices = dashboardService.getAlertServices();
            result.put("success", true);
            result.put("alertServices", alertServices);
            result.put("alertServiceCount", alertServices.size());
        } catch (Exception e) {
            logger.error("Error getting alert services", e);
            result.put("success", false);
            result.put("message", e.getMessage());
        }

        return ResponseEntity.ok(result);
    }

    @GetMapping("/api/servers")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> getAllServers() {
        Map<String, Object> result = new HashMap<>();

        try {
            List<Server> servers = dashboardService.getAllServers();
            result.put("success", true);
            result.put("servers", servers);
        } catch (Exception e) {
            logger.error("Error getting servers", e);
            result.put("success", false);
            result.put("message", e.getMessage());
        }

        return ResponseEntity.ok(result);
    }

    @GetMapping("/api/services")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> getAllServices() {
        Map<String, Object> result = new HashMap<>();

        try {
            List<AppService> services = dashboardService.getAllServices();
            result.put("success", true);
            result.put("services", services);
        } catch (Exception e) {
            logger.error("Error getting services", e);
            result.put("success", false);
            result.put("message", e.getMessage());
        }

        return ResponseEntity.ok(result);
    }

    @GetMapping("/api/services/{serverId}")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> getServicesByServer(@PathVariable Long serverId) {
        Map<String, Object> result = new HashMap<>();

        try {
            List<AppService> services = dashboardService.getServicesByServerId(serverId);
            result.put("success", true);
            result.put("services", services);
        } catch (Exception e) {
            logger.error("Error getting services by server: {}", serverId, e);
            result.put("success", false);
            result.put("message", e.getMessage());
        }

        return ResponseEntity.ok(result);
    }

    @PostMapping("/api/service/{id}/start")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> startService(@PathVariable Long id) {
        Map<String, Object> result = new HashMap<>();

        try {
            boolean started = appServiceService.startService(id);
            result.put("success", started);
            result.put("message", started ? "服务启动成功" : "服务启动失败");
        } catch (Exception e) {
            logger.error("Error starting service: {}", id, e);
            result.put("success", false);
            result.put("message", e.getMessage());
        }

        return ResponseEntity.ok(result);
    }

    @PostMapping("/api/service/{id}/stop")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> stopService(@PathVariable Long id) {
        Map<String, Object> result = new HashMap<>();

        try {
            boolean stopped = appServiceService.stopService(id);
            result.put("success", stopped);
            result.put("message", stopped ? "服务停止成功" : "服务停止失败");
        } catch (Exception e) {
            logger.error("Error stopping service: {}", id, e);
            result.put("success", false);
            result.put("message", e.getMessage());
        }

        return ResponseEntity.ok(result);
    }

    @PostMapping("/api/service/{id}/restart")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> restartService(@PathVariable Long id) {
        Map<String, Object> result = new HashMap<>();

        try {
            boolean restarted = appServiceService.restartService(id);
            result.put("success", restarted);
            result.put("message", restarted ? "服务重启成功" : "服务重启失败");
        } catch (Exception e) {
            logger.error("Error restarting service: {}", id, e);
            result.put("success", false);
            result.put("message", e.getMessage());
        }

        return ResponseEntity.ok(result);
    }

    @PostMapping("/api/server/{id}/status")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> updateServerStatus(
            @PathVariable Long id,
            @RequestBody Map<String, String> request) {
        Map<String, Object> result = new HashMap<>();

        try {
            String status = request.get("status");
            Server server = serverService.updateServerStatus(id, status);
            if (server != null) {
                result.put("success", true);
                result.put("server", server);
            } else {
                result.put("success", false);
                result.put("message", "服务器不存在");
            }
        } catch (Exception e) {
            logger.error("Error updating server status: {}", id, e);
            result.put("success", false);
            result.put("message", e.getMessage());
        }

        return ResponseEntity.ok(result);
    }
}
