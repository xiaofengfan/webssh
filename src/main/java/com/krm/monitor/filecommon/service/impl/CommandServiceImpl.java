package com.krm.monitor.filecommon.service.impl;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.krm.monitor.filecommon.model.CommandHistory;
import com.krm.monitor.filecommon.model.CommandAlias;
import com.krm.monitor.filecommon.model.CommandResult;
import com.krm.monitor.filecommon.service.CommandService;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.concurrent.*;
import java.util.regex.Pattern;

/**
 * 命令执行服务实现类，实现命令执行相关的方法
 */
@Service
public class CommandServiceImpl implements CommandService {

    private static final Logger logger = LoggerFactory.getLogger(CommandServiceImpl.class);

    @Value("${filemanager.command.timeout}")
    private int commandTimeout;

    @Value("${filemanager.command.allowed}")
    private boolean commandAllowed;

    @Value("${filemanager.command.allowed-patterns}")
    private String allowedPatterns;

    @Value("${filemanager.command.blocked-patterns}")
    private String blockedPatterns;

    // 用于存储命令历史记录的内存缓存
    private final List<CommandHistory> commandHistory = new CopyOnWriteArrayList<>();

    // 用于存储命令别名的内存缓存
    private final Map<String, CommandAlias> commandAliases = new ConcurrentHashMap<>();

    // 线程池用于执行命令
    private final ExecutorService executorService = Executors.newCachedThreadPool();

    // 维护当前工作目录，改为普通实例变量并确保线程安全
    private volatile File currentWorkingDirectory = new File(System.getProperty("user.home"));

    /**
     * 执行系统命令
     */
    @Override
    public CommandResult executeCommand(String command) {
        if (command == null || command.trim().isEmpty()) {
            return new CommandResult("", "命令不能为空", 1);
        }

        // 检查命令执行是否被允许
        if (!commandAllowed) {
            return new CommandResult(command, "命令执行已禁用", 1);
        }

        // 检查命令是否允许执行
        if (!isCommandAllowed(command)) {
            return new CommandResult(command, "命令不允许执行: " + command, 1);
        }

        // 替换命令别名
        String processedCommand = processCommandAliases(command);

        logger.info("Executing command: {}", processedCommand);

        CommandResult result = new CommandResult();
        result.setCommand(command);

        try {
            // 特殊处理cd命令
            if (processedCommand.trim().toLowerCase().startsWith("cd ")) {
                return handleCdCommand(processedCommand.trim());
            }

            // 创建进程构建器
            ProcessBuilder processBuilder = new ProcessBuilder();

            // 根据操作系统设置shell
            if (System.getProperty("os.name").toLowerCase().contains("win")) {
                processBuilder.command("cmd.exe", "/c", processedCommand);
            } else {
                processBuilder.command("bash", "-c", processedCommand);
            }

            // 设置工作目录为当前工作目录
            processBuilder.directory(getCurrentWorkingDirectory());

            // 合并标准错误到标准输出
            processBuilder.redirectErrorStream(true);

            // 启动进程
            Process process = processBuilder.start();

            // 使用Future在超时后终止进程
            Future<String> future = executorService.submit(() -> {
                try {
                    // 根据操作系统选择正确的编码
                    String charsetName = System.getProperty("os.name").toLowerCase().contains("win")
                            ? "GBK" : StandardCharsets.UTF_8.name();

                    try (BufferedReader reader = new BufferedReader(
                            new InputStreamReader(process.getInputStream(), charsetName))) {
                        StringBuilder output = new StringBuilder();
                        String line;
                        while ((line = reader.readLine()) != null) {
                            output.append(line).append("\n");
                        }
                        return output.toString();
                    }
                } catch (IOException e) {
                    throw new RuntimeException(e);
                }
            });

            String output;
            try {
                // 等待命令执行完成，但不超过超时时间
                output = future.get(commandTimeout, TimeUnit.SECONDS);
                // 获取退出码
                int exitCode = process.waitFor();
                result.setExitCode(exitCode);
                result.setSuccess(exitCode == 0);
            } catch (TimeoutException e) {
                // 超时，销毁进程
                process.destroy();
                future.cancel(true);
                output = "命令执行超时，已在" + commandTimeout + "秒后终止";
                result.setExitCode(1);
                result.setSuccess(false);
            }

            result.setOutput(output);
            logger.info("Command executed: {}, exit code: {}, working directory: {}",
                    processedCommand, result.getExitCode(), getCurrentWorkingDirectory().getAbsolutePath());

            // 保存命令历史
            saveCommandHistory(command, output);

        } catch (Exception e) {
            logger.error("Error executing command: {}", processedCommand, e);
            result.setOutput("执行命令出错: " + e.getMessage());
            result.setExitCode(1);
            result.setSuccess(false);
        }

        return result;
    }

    /**
     * 处理cd命令
     */
    private CommandResult handleCdCommand(String command) {
        CommandResult result = new CommandResult();
        result.setCommand(command);

        try {
            // 提取目标路径
            String path = command.substring(3).trim();

            // 如果路径为空或为~，切换到用户主目录
            if (path.isEmpty() || path.equals("~")) {
                setCurrentWorkingDirectory(new File(System.getProperty("user.home")));
                result.setOutput("切换到主目录: " + getCurrentWorkingDirectory().getAbsolutePath());
                result.setExitCode(0);
                result.setSuccess(true);
                return result;
            }

            // 特殊处理Windows盘符，比如"D:"
            if (System.getProperty("os.name").toLowerCase().contains("win") &&
                    path.matches("^[a-zA-Z]:$")) {
                try {
                    // 对于Windows盘符，需要使用该盘符的默认目录
                    File driveDir = new File(path + "\\");
                    if (driveDir.exists() && driveDir.isDirectory()) {
                        setCurrentWorkingDirectory(driveDir);
                        result.setOutput("切换到驱动器: " + getCurrentWorkingDirectory().getAbsolutePath());
                        result.setExitCode(0);
                        result.setSuccess(true);
                        return result;
                    } else {
                        result.setOutput("驱动器不存在或无法访问: " + path);
                        result.setExitCode(1);
                        result.setSuccess(false);
                        return result;
                    }
                } catch (Exception e) {
                    logger.error("Error handling Windows drive path: {}", path, e);
                    result.setOutput("切换到驱动器出错: " + e.getMessage());
                    result.setExitCode(1);
                    result.setSuccess(false);
                    return result;
                }
            }

            // 创建目标文件对象
            File targetDir;
            if (path.startsWith("/") || (System.getProperty("os.name").toLowerCase().contains("win") &&
                    (path.contains(":") || path.startsWith("\\")))) {
                // 绝对路径（包括Windows的\\开头的路径）
                targetDir = new File(path);
            } else {
                // 相对路径，基于当前工作目录
                targetDir = new File(getCurrentWorkingDirectory(), path);
            }

            logger.info("Target directory: {}", targetDir.getAbsolutePath());

            // 规范化路径，防止路径遍历
            File canonicalDir = targetDir.getCanonicalFile();
            logger.info("Canonical directory: {}", canonicalDir.getAbsolutePath());

            // 检查目录是否存在且是目录
            if (!canonicalDir.exists()) {
                result.setOutput("目录不存在: " + path);
                result.setExitCode(1);
                result.setSuccess(false);
                return result;
            }

            if (!canonicalDir.isDirectory()) {
                result.setOutput("不是目录: " + path);
                result.setExitCode(1);
                result.setSuccess(false);
                return result;
            }

            // 确保不会访问父目录（可选，根据安全需求）
            // 如果需要严格限制在某个根目录内，可以取消下面的注释
            /*
            File rootDir = new File(System.getProperty("user.home"));
            if (!canonicalDir.getAbsolutePath().startsWith(rootDir.getAbsolutePath())) {
                result.setOutput("访问被拒绝: 无法离开主目录范围");
                result.setExitCode(1);
                result.setSuccess(false);
                return result;
            }
            */

            // 更新当前工作目录
            setCurrentWorkingDirectory(canonicalDir);
            result.setOutput("切换到目录: " + getCurrentWorkingDirectory().getAbsolutePath());
            result.setExitCode(0);
            result.setSuccess(true);

        } catch (IOException e) {
            logger.error("Error handling cd command", e);
            result.setOutput("处理cd命令出错: " + e.getMessage());
            result.setExitCode(1);
            result.setSuccess(false);
        }

        return result;
    }

    /**
     * 获取当前工作目录（线程安全）
     */
    private synchronized File getCurrentWorkingDirectory() {
        return currentWorkingDirectory;
    }

    /**
     * 设置当前工作目录（线程安全）
     */
    private synchronized void setCurrentWorkingDirectory(File directory) {
        this.currentWorkingDirectory = directory;
        logger.info("Changed working directory to: {}", directory.getAbsolutePath());
    }

    /**
     * 获取命令执行历史记录
     */
    @Override
    public List<CommandHistory> getCommandHistory() {
        return new ArrayList<>(commandHistory);
    }

    /**
     * 保存命令执行历史记录
     */
    @Override
    public boolean saveCommandHistory(String command, String result) {
        try {
            CommandHistory history = new CommandHistory();
            history.setId(System.currentTimeMillis());
            history.setCommand(command);
            history.setResult(result);
            history.setSuccess(result != null && !result.contains("执行命令出错") && !result.contains("命令执行超时"));
            history.setExecutionTime(new Date());
            history.setUsername(System.getProperty("user.name"));

            // 添加到历史记录列表的开头
            commandHistory.add(0, history);

            // 限制历史记录数量，只保留最近的100条
            if (commandHistory.size() > 100) {
                commandHistory.remove(commandHistory.size() - 1);
            }

            return true;
        } catch (Exception e) {
            logger.error("Error saving command history", e);
            return false;
        }
    }

    /**
     * 获取命令别名列表
     */
    @Override
    public List<CommandAlias> getCommandAliases() {
        return new ArrayList<>(commandAliases.values());
    }

    /**
     * 保存命令别名
     */
    @Override
    public boolean saveCommandAlias(String name, String command) {
        return saveCommandAlias(name, command, null);
    }

    /**
     * 保存命令别名（带描述）
     */
    @Override
    public boolean saveCommandAlias(String name, String command, String description) {
        if (name == null || name.trim().isEmpty() || command == null || command.trim().isEmpty()) {
            return false;
        }

        try {
            CommandAlias alias = new CommandAlias();
            alias.setId(System.currentTimeMillis());
            alias.setName(name.trim());
            alias.setCommand(command.trim());
            alias.setDescription(description);
            alias.setCreatedTime(new Date());
            alias.setUsername(System.getProperty("user.name"));

            commandAliases.put(name.trim(), alias);
            logger.info("Command alias saved: {} -> {}", name, command);
            return true;
        } catch (Exception e) {
            logger.error("Error saving command alias", e);
            return false;
        }
    }

    /**
     * 删除命令别名
     */
    @Override
    public boolean deleteCommandAlias(String name) {
        if (name == null || name.trim().isEmpty()) {
            return false;
        }

        try {
            CommandAlias removed = commandAliases.remove(name.trim());
            if (removed != null) {
                logger.info("Command alias deleted: {}", name);
                return true;
            }
            return false;
        } catch (Exception e) {
            logger.error("Error deleting command alias", e);
            return false;
        }
    }

    /**
     * 检查命令是否允许执行
     */
    @Override
    public boolean isCommandAllowed(String command) {
        if (command == null || command.trim().isEmpty()) {
            return false;
        }

        // 如果没有配置允许的命令模式，则默认允许所有命令
        if (allowedPatterns == null || allowedPatterns.trim().isEmpty() || "*".equals(allowedPatterns)) {
            // 但仍然检查是否在阻止列表中
            return !isCommandBlocked(command);
        }

        // 检查命令是否匹配任何允许的模式（只需要匹配命令的开头部分）
        String[] patterns = allowedPatterns.split("\\|");
        for (String pattern : patterns) {
            String trimmedPattern = pattern.trim();
            // 如果模式以^开头，则直接使用find()匹配命令开头
            // 如果模式不以^开头，则添加^以确保只匹配命令开头
            String adjustedPattern = trimmedPattern.startsWith("^") ? trimmedPattern : "^" + trimmedPattern;

            if (Pattern.compile(adjustedPattern).matcher(command).find()) {
                // 如果命令在允许列表中，再检查是否在阻止列表中
                return !isCommandBlocked(command);
            }
        }

        return false;
    }

    /**
     * 检查命令是否被阻止执行
     */
    private boolean isCommandBlocked(String command) {
        if (blockedPatterns == null || blockedPatterns.trim().isEmpty()) {
            return false;
        }

        // 检查命令是否匹配任何阻止的模式
        String[] patterns = blockedPatterns.split("\\|");
        for (String pattern : patterns) {
            if (Pattern.matches(pattern.trim(), command)) {
                return true;
            }
        }

        return false;
    }

    /**
     * 处理命令别名
     */
    private String processCommandAliases(String command) {
        if (command == null || command.trim().isEmpty() || commandAliases.isEmpty()) {
            return command;
        }

        // 简单的别名替换，只替换命令开头的别名
        String[] parts = command.trim().split("\\s+", 2);
        if (parts.length > 0) {
            CommandAlias alias = commandAliases.get(parts[0]);
            if (alias != null) {
                if (parts.length > 1) {
                    return alias.getCommand() + " " + parts[1];
                } else {
                    return alias.getCommand();
                }
            }
        }

        return command;
    }
}