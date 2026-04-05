package com.krm.monitor.filecommon.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import com.krm.monitor.filecommon.model.CommandHistory;
import com.krm.monitor.filecommon.model.CommandAlias;
import com.krm.monitor.filecommon.model.CommandResult;
import com.krm.monitor.filecommon.service.CommandService;

import java.util.List;

import static org.springframework.web.util.UriUtils.encode;

/**
 * 命令执行控制器，处理命令执行相关的HTTP请求
 */
@Controller
@RequestMapping("/command")
public class CommandController {

    private static final Logger logger = LoggerFactory.getLogger(CommandController.class);

    @Autowired
    private CommandService commandService;

    /**
     * 显示命令终端页面
     */
    @GetMapping("/terminal")
    public String terminal(Model model) {
        logger.info("Opening command terminal");

        // 获取命令历史记录
        List<CommandHistory> history = commandService.getCommandHistory();
        model.addAttribute("history", history);

        // 获取命令别名
        List<CommandAlias> aliases = commandService.getCommandAliases();
        model.addAttribute("aliases", aliases);

        return "command/terminal";
    }

    /**
     * 执行命令
     */
    @PostMapping("/execute")
    @ResponseBody
    public CommandResult executeCommand(@RequestParam String command) {
        logger.info("Executing command: {}", command);

        CommandResult result = commandService.executeCommand(command);
        return result;
    }

    /**
     * 获取命令历史记录
     */
    @GetMapping("/history")
    @ResponseBody
    public List<CommandHistory> getCommandHistory() {
        logger.info("Getting command history");

        return commandService.getCommandHistory();
    }

    /**
     * 显示命令别名管理页面
     */
    @GetMapping("/aliases")
    public String manageAliases(Model model) {
        logger.info("Managing command aliases");

        List<CommandAlias> aliases = commandService.getCommandAliases();
        model.addAttribute("aliases", aliases);

        return "command/aliases";
    }

    /**
     * 创建命令别名
     */
    @PostMapping("/alias/create")
    @ResponseBody
    public boolean createAlias(@RequestParam String name, @RequestParam String command,
                              @RequestParam(required = false) String description) {
        logger.info("Creating command alias: {} -> {}", name, command);

        return commandService.saveCommandAlias(name, command, description);
    }

    /**
     * 删除命令别名
     */
    @PostMapping("/alias/delete")
    @ResponseBody
    public boolean deleteAlias(@RequestParam String name) {
        logger.info("Deleting command alias: {}", name);

        return commandService.deleteCommandAlias(name);
    }

    /**
     * 处理错误
     */
    @ExceptionHandler(Exception.class)
    public String handleException(Exception e, Model model) {
        logger.error("Error in CommandController", e);
        model.addAttribute("error", "An error occurred: " + e.getMessage());
        return "error";
    }



}