package com.krm.monitor.filecommon.controller;

import com.krm.monitor.filecommon.model.ResourceMonitorConfig;
import com.krm.monitor.filecommon.service.ResourceMonitorConfigService;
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
import java.util.ArrayList;

@Controller
@RequestMapping("/resource-monitor")
public class ResourceMonitorConfigController {

    private static final Logger logger = LoggerFactory.getLogger(ResourceMonitorConfigController.class);

    @Autowired
    private ResourceMonitorConfigService service;

    @GetMapping("/config")
    public String configPage(Model model) {
        List<ResourceMonitorConfig> configs = service.getAllConfigs();
        model.addAttribute("configs", configs);
        model.addAttribute("totalCount", service.getTotalConfigCount());
        model.addAttribute("enabledCount", service.getEnabledConfigCount());
        return "resource-monitor/config";
    }

    @GetMapping("/api/configs")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> getAllConfigs() {
        Map<String, Object> result = new HashMap<>();
        try {
            List<ResourceMonitorConfig> configs = service.getAllConfigs();
            result.put("success", true);
            result.put("configs", configs);
            result.put("totalCount", service.getTotalConfigCount());
            result.put("enabledCount", service.getEnabledConfigCount());
        } catch (Exception e) {
            logger.error("Error getting configs", e);
            result.put("success", false);
            result.put("message", e.getMessage());
        }
        return ResponseEntity.ok(result);
    }

    @GetMapping("/api/config/{id}")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> getConfig(@PathVariable Long id) {
        Map<String, Object> result = new HashMap<>();
        try {
            ResourceMonitorConfig config = service.getConfigById(id);
            if (config != null) {
                result.put("success", true);
                result.put("config", config);
            } else {
                result.put("success", false);
                result.put("message", "配置不存在");
            }
        } catch (Exception e) {
            logger.error("Error getting config: {}", id, e);
            result.put("success", false);
            result.put("message", e.getMessage());
        }
        return ResponseEntity.ok(result);
    }

    @PostMapping("/api/config")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> createConfig(@RequestBody ResourceMonitorConfig config) {
        Map<String, Object> result = new HashMap<>();
        try {
            ResourceMonitorConfig saved = service.saveConfig(config);
            result.put("success", true);
            result.put("config", saved);
            result.put("message", "配置创建成功");
        } catch (Exception e) {
            logger.error("Error creating config", e);
            result.put("success", false);
            result.put("message", e.getMessage());
        }
        return ResponseEntity.ok(result);
    }

    @PutMapping("/api/config/{id}")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> updateConfig(@PathVariable Long id, @RequestBody ResourceMonitorConfig config) {
        Map<String, Object> result = new HashMap<>();
        try {
            config.setId(id);
            ResourceMonitorConfig updated = service.updateConfig(config);
            if (updated != null) {
                result.put("success", true);
                result.put("config", updated);
                result.put("message", "配置更新成功");
            } else {
                result.put("success", false);
                result.put("message", "配置不存在");
            }
        } catch (Exception e) {
            logger.error("Error updating config: {}", id, e);
            result.put("success", false);
            result.put("message", e.getMessage());
        }
        return ResponseEntity.ok(result);
    }

    @DeleteMapping("/api/config/{id}")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> deleteConfig(@PathVariable Long id) {
        Map<String, Object> result = new HashMap<>();
        try {
            boolean success = service.deleteConfig(id);
            result.put("success", success);
            result.put("message", success ? "配置删除成功" : "配置不存在");
        } catch (Exception e) {
            logger.error("Error deleting config: {}", id, e);
            result.put("success", false);
            result.put("message", e.getMessage());
        }
        return ResponseEntity.ok(result);
    }

    @PostMapping("/api/config/{id}/toggle")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> toggleEnabled(@PathVariable Long id, @RequestParam boolean enabled) {
        Map<String, Object> result = new HashMap<>();
        try {
            boolean success = service.toggleEnabled(id, enabled);
            result.put("success", success);
            result.put("message", success ? "状态更新成功" : "配置不存在");
        } catch (Exception e) {
            logger.error("Error toggling config: {}", id, e);
            result.put("success", false);
            result.put("message", e.getMessage());
        }
        return ResponseEntity.ok(result);
    }

    @GetMapping("/api/types")
    @ResponseBody
    public ResponseEntity<List<String>> getMonitorTypes() {
        List<String> types = new ArrayList<>();
        types.add("API");
        types.add("COMMAND");
        types.add("PORT");
        types.add("PROCESS");
        return ResponseEntity.ok(types);
    }
}