package com.krm.monitor.filecommon.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import com.krm.monitor.filecommon.model.AppServer;
import com.krm.monitor.filecommon.model.AppServer.ServerStatus;
import com.krm.monitor.filecommon.model.AppServer.ServerType;
import com.krm.monitor.filecommon.model.ServerMonitorLog;
import com.krm.monitor.filecommon.model.ServerRuntimeInfo;
import com.krm.monitor.filecommon.service.AppServerService;

import java.util.*;

/**
 * 应用服务器管理控制器
 */
@Controller
@RequestMapping("/appserver")
public class AppServerController {

    private static final Logger logger = LoggerFactory.getLogger(AppServerController.class);

    @Autowired
    private AppServerService appServerService;

    /**
     * 显示服务器管理主页面 - 统一监控仪表板
     */
    @GetMapping({"", "/", "/index"})
    public String index(Model model) {
        logger.info("Loading unified monitor dashboard");
        model.addAttribute("serverTypes", appServerService.getServerTypes());
        return "appserver/index";
    }

    /**
     * 获取所有服务器列表（JSON）
     */
    @GetMapping("/list")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> getServerList() {
        Map<String, Object> result = new HashMap<>();
        
        try {
            List<AppServer> servers = appServerService.getAllServers();
            AppServerService.ServerStatistics statistics = appServerService.getServerStatistics();
            
            result.put("success", true);
            result.put("servers", servers);
            result.put("statistics", statistics);
        } catch (Exception e) {
            logger.error("Error getting server list", e);
            result.put("success", false);
            result.put("message", e.getMessage());
        }
        
        return ResponseEntity.ok(result);
    }

    /**
     * 获取单个服务器详情
     */
    @GetMapping("/{id}")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> getServer(@PathVariable Long id) {
        Map<String, Object> result = new HashMap<>();
        
        try {
            AppServer server = appServerService.getServerById(id);
            if (server != null) {
                result.put("success", true);
                result.put("server", server);
            } else {
                result.put("success", false);
                result.put("message", "服务器不存在");
            }
        } catch (Exception e) {
            logger.error("Error getting server: {}", id, e);
            result.put("success", false);
            result.put("message", e.getMessage());
        }
        
        return ResponseEntity.ok(result);
    }

    /**
     * 创建新服务器
     */
    @PostMapping("/create")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> createServer(@RequestBody AppServer server) {
        Map<String, Object> result = new HashMap<>();
        
        try {
            AppServer savedServer = appServerService.saveServer(server);
            result.put("success", true);
            result.put("server", savedServer);
            result.put("message", "服务器创建成功");
        } catch (Exception e) {
            logger.error("Error creating server", e);
            result.put("success", false);
            result.put("message", e.getMessage());
        }
        
        return ResponseEntity.ok(result);
    }

    /**
     * 更新服务器
     */
    @PostMapping("/update/{id}")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> updateServer(@PathVariable Long id, @RequestBody AppServer server) {
        Map<String, Object> result = new HashMap<>();
        
        try {
            server.setId(id);
            AppServer updatedServer = appServerService.updateServer(server);
            if (updatedServer != null) {
                result.put("success", true);
                result.put("server", updatedServer);
                result.put("message", "服务器更新成功");
            } else {
                result.put("success", false);
                result.put("message", "服务器不存在");
            }
        } catch (Exception e) {
            logger.error("Error updating server: {}", id, e);
            result.put("success", false);
            result.put("message", e.getMessage());
        }
        
        return ResponseEntity.ok(result);
    }

    /**
     * 删除服务器
     */
    @PostMapping("/delete/{id}")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> deleteServer(@PathVariable Long id) {
        Map<String, Object> result = new HashMap<>();
        
        try {
            boolean success = appServerService.deleteServer(id);
            if (success) {
                result.put("success", true);
                result.put("message", "服务器删除成功");
            } else {
                result.put("success", false);
                result.put("message", "服务器不存在");
            }
        } catch (Exception e) {
            logger.error("Error deleting server: {}", id, e);
            result.put("success", false);
            result.put("message", e.getMessage());
        }
        
        return ResponseEntity.ok(result);
    }

    /**
     * 启动服务器
     */
    @PostMapping("/start/{id}")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> startServer(@PathVariable Long id) {
        Map<String, Object> result = new HashMap<>();
        
        try {
            boolean success = appServerService.startServer(id);
            result.put("success", success);
            result.put("message", success ? "服务器启动成功" : "服务器启动失败");
            
            // 返回最新状态
            AppServer server = appServerService.getServerById(id);
            result.put("server", server);
        } catch (Exception e) {
            logger.error("Error starting server: {}", id, e);
            result.put("success", false);
            result.put("message", e.getMessage());
        }
        
        return ResponseEntity.ok(result);
    }

    /**
     * 停止服务器
     */
    @PostMapping("/stop/{id}")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> stopServer(@PathVariable Long id) {
        Map<String, Object> result = new HashMap<>();
        
        try {
            boolean success = appServerService.stopServer(id);
            result.put("success", success);
            result.put("message", success ? "服务器停止成功" : "服务器停止失败");
            
            // 返回最新状态
            AppServer server = appServerService.getServerById(id);
            result.put("server", server);
        } catch (Exception e) {
            logger.error("Error stopping server: {}", id, e);
            result.put("success", false);
            result.put("message", e.getMessage());
        }
        
        return ResponseEntity.ok(result);
    }

    /**
     * 重启服务器
     */
    @PostMapping("/restart/{id}")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> restartServer(@PathVariable Long id) {
        Map<String, Object> result = new HashMap<>();
        
        try {
            boolean success = appServerService.restartServer(id);
            result.put("success", success);
            result.put("message", success ? "服务器重启成功" : "服务器重启失败");
            
            // 返回最新状态
            AppServer server = appServerService.getServerById(id);
            result.put("server", server);
        } catch (Exception e) {
            logger.error("Error restarting server: {}", id, e);
            result.put("success", false);
            result.put("message", e.getMessage());
        }
        
        return ResponseEntity.ok(result);
    }

    /**
     * 批量启动服务器
     */
    @PostMapping("/batch/start")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> batchStartServers(@RequestBody List<Long> ids) {
        Map<String, Object> result = new HashMap<>();
        
        try {
            List<String> results = appServerService.batchStartServers(ids);
            result.put("success", true);
            result.put("results", results);
        } catch (Exception e) {
            logger.error("Error batch starting servers", e);
            result.put("success", false);
            result.put("message", e.getMessage());
        }
        
        return ResponseEntity.ok(result);
    }

    /**
     * 批量停止服务器
     */
    @PostMapping("/batch/stop")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> batchStopServers(@RequestBody List<Long> ids) {
        Map<String, Object> result = new HashMap<>();
        
        try {
            List<String> results = appServerService.batchStopServers(ids);
            result.put("success", true);
            result.put("results", results);
        } catch (Exception e) {
            logger.error("Error batch stopping servers", e);
            result.put("success", false);
            result.put("message", e.getMessage());
        }
        
        return ResponseEntity.ok(result);
    }

    /**
     * 获取服务器运行时信息
     */
    @GetMapping("/runtime/{id}")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> getRuntimeInfo(@PathVariable Long id) {
        Map<String, Object> result = new HashMap<>();
        
        try {
            ServerRuntimeInfo runtimeInfo = appServerService.getRuntimeInfo(id);
            if (runtimeInfo != null) {
                result.put("success", true);
                result.put("runtimeInfo", runtimeInfo);
            } else {
                result.put("success", false);
                result.put("message", "无法获取运行时信息");
            }
        } catch (Exception e) {
            logger.error("Error getting runtime info: {}", id, e);
            result.put("success", false);
            result.put("message", e.getMessage());
        }
        
        return ResponseEntity.ok(result);
    }

    /**
     * 获取服务器日志
     */
    @GetMapping("/logs/{id}")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> getServerLogs(@PathVariable Long id, 
            @RequestParam(defaultValue = "100") int lines) {
        Map<String, Object> result = new HashMap<>();
        
        try {
            List<String> logs = appServerService.getServerLogs(id, lines);
            result.put("success", true);
            result.put("logs", logs);
        } catch (Exception e) {
            logger.error("Error getting server logs: {}", id, e);
            result.put("success", false);
            result.put("message", e.getMessage());
        }
        
        return ResponseEntity.ok(result);
    }

    /**
     * 获取监控日志
     */
    @GetMapping("/monitor-logs")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> getMonitorLogs(
            @RequestParam(required = false) Long serverId,
            @RequestParam(defaultValue = "50") int limit) {
        Map<String, Object> result = new HashMap<>();
        
        try {
            List<ServerMonitorLog> logs = appServerService.getMonitorLogs(serverId, limit);
            result.put("success", true);
            result.put("logs", logs);
        } catch (Exception e) {
            logger.error("Error getting monitor logs", e);
            result.put("success", false);
            result.put("message", e.getMessage());
        }
        
        return ResponseEntity.ok(result);
    }

    /**
     * 执行健康检查
     */
    @PostMapping("/health-check/{id}")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> healthCheck(@PathVariable Long id) {
        Map<String, Object> result = new HashMap<>();
        
        try {
            boolean passed = appServerService.healthCheck(id);
            ServerRuntimeInfo runtimeInfo = appServerService.getRuntimeInfo(id);
            
            result.put("success", true);
            result.put("passed", passed);
            result.put("runtimeInfo", runtimeInfo);
        } catch (Exception e) {
            logger.error("Error performing health check: {}", id, e);
            result.put("success", false);
            result.put("message", e.getMessage());
        }
        
        return ResponseEntity.ok(result);
    }

    /**
     * 获取服务器统计信息
     */
    @GetMapping("/statistics")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> getStatistics() {
        Map<String, Object> result = new HashMap<>();
        
        try {
            AppServerService.ServerStatistics statistics = appServerService.getServerStatistics();
            result.put("success", true);
            result.put("statistics", statistics);
        } catch (Exception e) {
            logger.error("Error getting statistics", e);
            result.put("success", false);
            result.put("message", e.getMessage());
        }
        
        return ResponseEntity.ok(result);
    }

    /**
     * 显示服务器详情页面
     */
    @GetMapping("/detail/{id}")
    public String detailPage(@PathVariable Long id, Model model) {
        AppServer server = appServerService.getServerById(id);
        if (server == null) {
            return "redirect:/appserver";
        }
        
        model.addAttribute("server", server);
        model.addAttribute("runtimeInfo", appServerService.getRuntimeInfo(id));
        
        return "appserver/detail";
    }

    /**
     * 显示服务器日志页面
     */
    @GetMapping("/logs-page/{id}")
    public String logsPage(@PathVariable Long id, Model model) {
        AppServer server = appServerService.getServerById(id);
        if (server == null) {
            return "redirect:/appserver";
        }
        
        model.addAttribute("server", server);
        
        return "appserver/logs";
    }

    /**
     * 显示添加服务器页面
     */
    @GetMapping("/add")
    public String addPage(Model model) {
        model.addAttribute("serverTypes", appServerService.getServerTypes());
        return "appserver/add";
    }

    /**
     * 显示编辑服务器页面
     */
    @GetMapping("/edit/{id}")
    public String editPage(@PathVariable Long id, Model model) {
        AppServer server = appServerService.getServerById(id);
        if (server == null) {
            return "redirect:/appserver";
        }
        
        model.addAttribute("server", server);
        model.addAttribute("serverTypes", appServerService.getServerTypes());
        
        return "appserver/edit";
    }
}
