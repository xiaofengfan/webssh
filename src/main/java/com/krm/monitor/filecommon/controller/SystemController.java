package com.krm.monitor.filecommon.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import com.krm.monitor.filecommon.model.SystemResource;
import com.krm.monitor.filecommon.service.SystemMonitorService;

import java.util.List;
import java.util.Map;
import java.util.HashMap;

/**
 * 系统监控控制器，处理系统监控相关的HTTP请求
 */
@Controller
@RequestMapping("/system")
public class SystemController {

    private static final Logger logger = LoggerFactory.getLogger(SystemController.class);

    @Autowired
    private SystemMonitorService systemMonitorService;

    /**
     * 显示系统监控仪表盘
     */
    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        logger.info("Opening system dashboard");

        // 获取当前系统资源使用情况
        SystemResource resource = systemMonitorService.getSystemResource();
        model.addAttribute("resource", resource);

        // 获取系统资源历史数据（最近30分钟）
        List<SystemResource> resourceHistory = systemMonitorService.getSystemResourceHistory(30);
        model.addAttribute("resourceHistory", resourceHistory);

        return "system/dashboard";
    }

    /**
     * 获取实时系统资源使用情况
     */
    @GetMapping("/resource")
    @ResponseBody
    public SystemResource getSystemResource() {
        logger.debug("Getting current system resource");

        return systemMonitorService.getSystemResource();
    }

    /**
     * 获取系统资源历史数据
     */
    @GetMapping("/resource/history")
    @ResponseBody
    public List<SystemResource> getSystemResourceHistory(@RequestParam(defaultValue = "30") int minutes) {
        logger.debug("Getting system resource history for {} minutes", minutes);

        return systemMonitorService.getSystemResourceHistory(minutes);
    }

    /**
     * 获取系统资源统计信息
     */
    @GetMapping("/resource/statistics")
    @ResponseBody
    public SystemMonitorService.SystemResourceStatistics getSystemResourceStatistics(
            @RequestParam(defaultValue = "60") int minutes) {
        logger.debug("Getting system resource statistics for {} minutes", minutes);

        return systemMonitorService.getSystemResourceStatistics(minutes);
    }

    /**
     * 清理过期的系统资源历史数据
     */
    @PostMapping("/resource/cleanup")
    @ResponseBody
    public Map<String, Object> cleanupSystemResourceData(
            @RequestParam(defaultValue = "7") int days) {
        Map<String, Object> result = new HashMap<>();
        
        try {
            systemMonitorService.cleanupOldResourceData(days);
            result.put("success", true);
            result.put("message", "清理成功，删除了" + days + "天前的历史数据");
        } catch (Exception e) {
            logger.error("Error cleaning up system resource data", e);
            result.put("success", false);
            result.put("message", "清理失败: " + e.getMessage());
        }
        
        return result;
    }

    /**
     * 显示进程管理页面
     */
    @GetMapping("/processes")
    public String processes(Model model) {
        logger.info("Opening process management page");

        // 获取当前运行的进程列表
        List<String> processes = systemMonitorService.getRunningProcesses();
        model.addAttribute("processes", processes);

        return "system/processes";
    }

    /**
     * 获取实时进程列表
     */
    @GetMapping("/processes/list")
    @ResponseBody
    public List<String> getRunningProcesses() {
        logger.debug("Getting running processes");

        return systemMonitorService.getRunningProcesses();
    }

    /**
     * 显示磁盘使用情况页面
     */
    @GetMapping("/disk")
    public String diskUsage(Model model) {
        logger.info("Opening disk usage page");

        // 获取磁盘使用情况
        String diskUsage = systemMonitorService.getDiskUsage();
        model.addAttribute("diskUsage", diskUsage);

        return "system/disk";
    }

    /**
     * 显示内存使用情况页面
     */
    @GetMapping("/memory")
    public String memoryUsage(Model model) {
        logger.info("Opening memory usage page");

        // 获取内存使用情况
        String memoryUsage = systemMonitorService.getMemoryUsage();
        model.addAttribute("memoryUsage", memoryUsage);

        return "system/memory";
    }

    /**
     * 显示CPU使用情况页面
     */
    @GetMapping("/cpu")
    public String cpuUsage(Model model) {
        logger.info("Opening CPU usage page");

        // 获取CPU使用情况
        String cpuUsage = systemMonitorService.getCpuUsage();
        model.addAttribute("cpuUsage", cpuUsage);

        return "system/cpu";
    }

    /**
     * 显示网络连接页面
     */
    @GetMapping("/network")
    public String networkConnections(Model model) {
        logger.info("Opening network connections page");

        // 获取网络连接信息
        String networkConnections = systemMonitorService.getNetworkConnections();
        model.addAttribute("networkConnections", networkConnections);

        return "system/network";
    }

    /**
     * 显示系统负载页面
     */
    @GetMapping("/load")
    public String systemLoad(Model model) {
        logger.info("Opening system load page");

        // 获取系统负载信息
        String systemLoad = systemMonitorService.getSystemLoad();
        model.addAttribute("systemLoad", systemLoad);

        return "system/load";
    }

    /**
     * 处理错误
     */
    @ExceptionHandler(Exception.class)
    public String handleException(Exception e, Model model) {
        logger.error("Error in SystemController", e);
        model.addAttribute("error", "An error occurred: " + e.getMessage());
        return "error";
    }
}