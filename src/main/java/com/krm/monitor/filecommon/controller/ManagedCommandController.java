package com.krm.monitor.filecommon.controller;

import com.krm.monitor.filecommon.model.CommandPublishRecord;
import com.krm.monitor.filecommon.model.ManagedCommand;
import com.krm.monitor.filecommon.model.Server;
import com.krm.monitor.filecommon.service.ManagedCommandService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Collections;

@Controller
@RequestMapping("/managed-command")
public class ManagedCommandController {

    private static final Logger logger = LoggerFactory.getLogger(ManagedCommandController.class);

    @Autowired
    private ManagedCommandService managedCommandService;

    @GetMapping("/list")
    public String listCommands(Model model) {
        logger.info("Listing all managed commands");
        List<ManagedCommand> commands = managedCommandService.getAllCommands();
        List<String> categories = managedCommandService.getAllCategories();
        model.addAttribute("commands", commands);
        model.addAttribute("categories", categories);
        return "managed-command/list";
    }

    @GetMapping("/add")
    public String showAddForm(Model model) {
        logger.info("Showing add command form");
        model.addAttribute("command", new ManagedCommand());
        model.addAttribute("categories", managedCommandService.getAllCategories());
        return "managed-command/form";
    }

    @GetMapping("/edit/{id}")
    public String showEditForm(@PathVariable Long id, Model model) {
        logger.info("Showing edit command form for id: {}", id);
        ManagedCommand command = managedCommandService.getCommandById(id);
        if (command == null) {
            return "redirect:/managed-command/list";
        }
        model.addAttribute("command", command);
        model.addAttribute("categories", managedCommandService.getAllCategories());
        return "managed-command/form";
    }

    @GetMapping("/detail/{id}")
    public String viewCommandDetail(@PathVariable Long id, Model model) {
        logger.info("Viewing command detail for id: {}", id);
        ManagedCommand command = managedCommandService.getCommandById(id);
        if (command == null) {
            return "redirect:/managed-command/list";
        }
        List<CommandPublishRecord> publishRecords = managedCommandService.getPublishRecords(id);
        List<Server> servers = managedCommandService.getAvailableServers();
        model.addAttribute("command", command);
        model.addAttribute("publishRecords", publishRecords);
        model.addAttribute("servers", servers);
        return "managed-command/detail";
    }

    @PostMapping("/save")
    @ResponseBody
    public Map<String, Object> saveCommand(@RequestBody ManagedCommand command) {
        Map<String, Object> result = new HashMap<>();
        try {
            boolean success;
            if (command.getId() != null) {
                success = managedCommandService.updateCommand(command);
            } else {
                success = managedCommandService.saveCommand(command);
            }
            if (success) {
                result.put("success", true);
                result.put("message", "命令保存成功");
            } else {
                result.put("success", false);
                result.put("message", "命令保存失败");
            }
        } catch (Exception e) {
            logger.error("Error saving command", e);
            result.put("success", false);
            result.put("message", "保存失败: " + e.getMessage());
        }
        return result;
    }

    @PostMapping("/delete/{id}")
    @ResponseBody
    public Map<String, Object> deleteCommand(@PathVariable Long id) {
        Map<String, Object> result = new HashMap<>();
        try {
            boolean deleted = managedCommandService.deleteCommand(id);
            if (deleted) {
                result.put("success", true);
                result.put("message", "命令删除成功");
            } else {
                result.put("success", false);
                result.put("message", "命令删除失败");
            }
        } catch (Exception e) {
            logger.error("Error deleting command", e);
            result.put("success", false);
            result.put("message", "删除失败: " + e.getMessage());
        }
        return result;
    }

    @PostMapping("/publish")
    @ResponseBody
    public Map<String, Object> publishCommand(@RequestBody Map<String, Object> request) {
        try {
            Long commandId = Long.valueOf(request.get("commandId").toString());
            Long serverId = Long.valueOf(request.get("serverId").toString());
            String deployPath = request.get("deployPath") != null ? request.get("deployPath").toString() : "";

            return managedCommandService.publishCommand(commandId, serverId, deployPath);
        } catch (Exception e) {
            logger.error("Error publishing command", e);
            Map<String, Object> result = new HashMap<>();
            result.put("success", false);
            result.put("message", "发布失败: " + e.getMessage());
            return result;
        }
    }

    @PostMapping("/test")
    @ResponseBody
    public Map<String, Object> testCommand(@RequestBody Map<String, Object> request) {
        Map<String, Object> result = new HashMap<>();
        try {
            Long commandId = Long.valueOf(request.get("commandId").toString());
            String testServerLocation = request.get("testServerLocation") != null ?
                    request.get("testServerLocation").toString() : null;

            boolean success = managedCommandService.testCommand(commandId, testServerLocation);
            result.put("success", success);
            if (success) {
                result.put("message", "命令测试已启动");
            } else {
                result.put("message", "命令测试启动失败");
            }
        } catch (Exception e) {
            logger.error("Error testing command", e);
            result.put("success", false);
            result.put("message", "测试失败: " + e.getMessage());
        }
        return result;
    }

    @PostMapping("/status/update")
    @ResponseBody
    public Map<String, Object> updateStatus(@RequestBody Map<String, Object> request) {
        Map<String, Object> result = new HashMap<>();
        try {
            Long commandId = Long.valueOf(request.get("commandId").toString());
            String statusStr = request.get("status").toString();
            ManagedCommand.CommandStatus status = ManagedCommand.CommandStatus.valueOf(statusStr);

            boolean success = managedCommandService.updateCommandStatus(commandId, status);
            result.put("success", success);
            if (success) {
                result.put("message", "状态更新成功");
            } else {
                result.put("message", "状态更新失败");
            }
        } catch (Exception e) {
            logger.error("Error updating command status", e);
            result.put("success", false);
            result.put("message", "状态更新失败: " + e.getMessage());
        }
        return result;
    }

    @GetMapping("/api/all")
    @ResponseBody
    public List<ManagedCommand> getAllCommandsApi() {
        return managedCommandService.getAllCommands();
    }

    @GetMapping("/api/search")
    @ResponseBody
    public List<ManagedCommand> searchCommandsApi(@RequestParam String keyword) {
        return managedCommandService.searchCommands(keyword);
    }

    @GetMapping("/api/categories")
    @ResponseBody
    public List<String> getCategoriesApi() {
        return managedCommandService.getAllCategories();
    }

    @GetMapping("/api/servers")
    @ResponseBody
    public List<Server> getServersApi() {
        return managedCommandService.getAvailableServers();
    }

    @GetMapping("/api/publish-records/{commandId}")
    @ResponseBody
    public List<CommandPublishRecord> getPublishRecordsApi(@PathVariable Long commandId) {
        return managedCommandService.getPublishRecords(commandId);
    }

    @PostMapping("/api/execute")
    @ResponseBody
    public Map<String, Object> executeCommandApi(@RequestBody Map<String, Object> request) {
        Map<String, Object> result = new HashMap<>();
        try {
            Long commandId = Long.valueOf(request.get("commandId").toString());
            Long serverId = Long.valueOf(request.get("serverId").toString());

            Map<String, Object> execResult = managedCommandService.executeCommandOnServer(commandId, serverId);
            return execResult;
        } catch (Exception e) {
            logger.error("Error executing command", e);
            result.put("success", false);
            result.put("message", e.getMessage());
            return result;
        }
    }

    @PostMapping("/api/validate")
    @ResponseBody
    public Map<String, Object> validateCommandApi(@RequestBody Map<String, Object> request) {
        try {
            String commandDefinition = request.get("commandDefinition") != null ?
                    request.get("commandDefinition").toString() : "";
            return managedCommandService.validateCommandDefinition(commandDefinition);
        } catch (Exception e) {
            logger.error("Error validating command", e);
            Map<String, Object> error = new HashMap<>();
            error.put("valid", false);
            error.put("errors", Collections.singletonList("验证失败: " + e.getMessage()));
            return error;
        }
    }

    @GetMapping("/logs")
    public String showLogsPage() {
        logger.info("Showing command logs page");
        return "managed-command/logs";
    }

    @GetMapping("/api/all-logs")
    @ResponseBody
    public List<Map<String, Object>> getAllLogsApi() {
        List<ManagedCommand> commands = managedCommandService.getAllCommands();
        List<Map<String, Object>> allLogs = new java.util.ArrayList<>();

        for (ManagedCommand cmd : commands) {
            List<CommandPublishRecord> records = managedCommandService.getPublishRecords(cmd.getId());
            for (CommandPublishRecord record : records) {
                Map<String, Object> logEntry = new HashMap<>();
                logEntry.put("id", record.getId());
                logEntry.put("commandId", cmd.getId());
                logEntry.put("commandName", cmd.getCommandName());
                logEntry.put("commandCode", cmd.getCommandCode());
                logEntry.put("serverName", record.getServerName());
                logEntry.put("serverIp", record.getServerIp());
                logEntry.put("deployPath", record.getDeployPath());
                logEntry.put("publishTime", record.getPublishTime());
                logEntry.put("publishedBy", record.getPublishedBy());
                logEntry.put("status", record.getStatus());
                logEntry.put("executeLog", record.getExecuteLog());
                logEntry.put("publishResult", record.getPublishResult());
                allLogs.add(logEntry);
            }
        }

        allLogs.sort((a, b) -> {
            Object timeA = a.get("publishTime");
            Object timeB = b.get("publishTime");
            if (timeA == null && timeB == null) return 0;
            if (timeA == null) return 1;
            if (timeB == null) return -1;
            return ((java.util.Date) timeB).compareTo((java.util.Date) timeA);
        });

        return allLogs;
    }
}