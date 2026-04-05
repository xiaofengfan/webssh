package com.krm.monitor.filecommon.service.impl;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import com.krm.monitor.filecommon.model.AppServer;
import com.krm.monitor.filecommon.model.AppServer.ServerStatus;
import com.krm.monitor.filecommon.model.AppServer.ServerType;
import com.krm.monitor.filecommon.model.CommandResult;
import com.krm.monitor.filecommon.model.ServerMonitorLog;
import com.krm.monitor.filecommon.model.ServerMonitorLog.LogLevel;
import com.krm.monitor.filecommon.model.ServerMonitorLog.LogType;
import com.krm.monitor.filecommon.model.ServerRuntimeInfo;
import com.krm.monitor.filecommon.service.AppServerService;
import com.krm.monitor.filecommon.service.CommandService;

import javax.annotation.PostConstruct;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 应用服务器管理服务实现类
 */
@Service
public class AppServerServiceImpl implements AppServerService {

    private static final Logger logger = LoggerFactory.getLogger(AppServerServiceImpl.class);

    @Autowired
    private CommandService commandService;

    // 内存存储服务器列表
    private final Map<Long, AppServer> serverMap = new ConcurrentHashMap<>();
    private final Map<Long, ServerRuntimeInfo> runtimeInfoMap = new ConcurrentHashMap<>();
    private final List<ServerMonitorLog> monitorLogs = new CopyOnWriteArrayList<>();

    private static final int MAX_LOG_ENTRIES = 1000;
    private static final long HEALTH_CHECK_TIMEOUT = 5000;

    @PostConstruct
    public void init() {
        // 初始化一些示例服务器
        initSampleServers();
        logger.info("AppServerService initialized with {} servers", serverMap.size());
    }

    /**
     * 初始化示例服务器
     */
    private void initSampleServers() {
        // 添加一个示例Java应用
        AppServer javaApp = new AppServer();
        javaApp.setId(1L);
        javaApp.setName("示例Java应用");
        javaApp.setDescription("这是一个示例Java应用程序");
        javaApp.setServerType(ServerType.JAVA);
        javaApp.setHost("localhost");
        javaApp.setPort(8080);
        javaApp.setDeployPath("/opt/apps/demo");
        javaApp.setStartCommand("java -jar demo.jar");
        javaApp.setStopCommand("kill -15 {pid}");
        javaApp.setStatusCommand("ps -ef | grep demo.jar");
        javaApp.setLogPath("/opt/apps/demo/logs/app.log");
        javaApp.setAutoStart(false);
        javaApp.setAutoRestart(true);
        javaApp.setCheckInterval(30);
        javaApp.setHealthCheckUrl("http://localhost:8080/health");
        serverMap.put(javaApp.getId(), javaApp);

        // 添加一个示例Nginx服务器
        AppServer nginxServer = new AppServer();
        nginxServer.setId(2L);
        nginxServer.setName("Nginx服务器");
        nginxServer.setDescription("Nginx反向代理服务器");
        nginxServer.setServerType(ServerType.NGINX);
        nginxServer.setHost("localhost");
        nginxServer.setPort(80);
        nginxServer.setDeployPath("/usr/local/nginx");
        nginxServer.setStartCommand(System.getProperty("os.name").toLowerCase().contains("win") 
            ? "nginx.exe" : "nginx");
        nginxServer.setStopCommand(System.getProperty("os.name").toLowerCase().contains("win")
            ? "nginx.exe -s stop" : "nginx -s stop");
        nginxServer.setStatusCommand(System.getProperty("os.name").toLowerCase().contains("win")
            ? "tasklist | findstr nginx" : "ps -ef | grep nginx");
        nginxServer.setLogPath("/usr/local/nginx/logs/error.log");
        nginxServer.setAutoStart(true);
        nginxServer.setAutoRestart(true);
        nginxServer.setCheckInterval(60);
        nginxServer.setHealthCheckUrl("http://localhost");
        serverMap.put(nginxServer.getId(), nginxServer);

        // 添加一个示例MySQL服务器
        AppServer mysqlServer = new AppServer();
        mysqlServer.setId(3L);
        mysqlServer.setName("MySQL数据库");
        mysqlServer.setDescription("MySQL数据库服务器");
        mysqlServer.setServerType(ServerType.MYSQL);
        mysqlServer.setHost("localhost");
        mysqlServer.setPort(3306);
        mysqlServer.setDeployPath("/usr/local/mysql");
        mysqlServer.setStartCommand(System.getProperty("os.name").toLowerCase().contains("win")
            ? "net start MySQL" : "service mysql start");
        mysqlServer.setStopCommand(System.getProperty("os.name").toLowerCase().contains("win")
            ? "net stop MySQL" : "service mysql stop");
        mysqlServer.setStatusCommand(System.getProperty("os.name").toLowerCase().contains("win")
            ? "sc query MySQL" : "service mysql status");
        mysqlServer.setLogPath("/var/log/mysql/error.log");
        mysqlServer.setAutoStart(true);
        mysqlServer.setAutoRestart(true);
        mysqlServer.setCheckInterval(60);
        serverMap.put(mysqlServer.getId(), mysqlServer);
    }

    @Override
    public List<AppServer> getAllServers() {
        return new ArrayList<>(serverMap.values());
    }

    @Override
    public AppServer getServerById(Long id) {
        return serverMap.get(id);
    }

    @Override
    public AppServer saveServer(AppServer server) {
        if (server.getId() == null) {
            server.setId(generateId());
        }
        server.setCreateTime(new Date());
        server.setUpdateTime(new Date());
        serverMap.put(server.getId(), server);
        
        addMonitorLog(server.getId(), server.getName(), LogType.INFO, LogLevel.INFO, 
            "服务器配置已保存");
        logger.info("Server saved: {}", server.getName());
        return server;
    }

    @Override
    public AppServer updateServer(AppServer server) {
        if (server.getId() == null || !serverMap.containsKey(server.getId())) {
            return null;
        }
        server.setUpdateTime(new Date());
        serverMap.put(server.getId(), server);
        
        addMonitorLog(server.getId(), server.getName(), LogType.INFO, LogLevel.INFO, 
            "服务器配置已更新");
        logger.info("Server updated: {}", server.getName());
        return server;
    }

    @Override
    public boolean deleteServer(Long id) {
        AppServer server = serverMap.remove(id);
        if (server != null) {
            addMonitorLog(id, server.getName(), LogType.INFO, LogLevel.INFO, 
                "服务器配置已删除");
            logger.info("Server deleted: {}", server.getName());
            return true;
        }
        return false;
    }

    @Override
    public boolean startServer(Long id) {
        AppServer server = serverMap.get(id);
        if (server == null) {
            logger.error("Server not found: {}", id);
            return false;
        }

        ServerStatus oldStatus = server.getStatus();
        server.setStatus(ServerStatus.STARTING);
        server.setLastStartTime(new Date());
        
        addMonitorLog(id, server.getName(), LogType.START, LogLevel.INFO, 
            "正在启动服务器...", oldStatus.name(), ServerStatus.STARTING.name());

        try {
            String command = server.getStartCommand();
            if (command == null || command.isEmpty()) {
                throw new IllegalStateException("启动命令未配置");
            }

            // 执行启动命令
            CommandResult result = commandService.executeCommand(command);
            
            if (result.isSuccess()) {
                // 等待几秒后检查状态
                Thread.sleep(3000);
                
                if (isServerRunning(id)) {
                    server.setStatus(ServerStatus.RUNNING);
                    server.setPid(getProcessId(server));
                    server.resetRestartCount();
                    
                    addMonitorLog(id, server.getName(), LogType.START, LogLevel.INFO, 
                        "服务器启动成功", ServerStatus.STARTING.name(), ServerStatus.RUNNING.name());
                    logger.info("Server started successfully: {}", server.getName());
                    return true;
                } else {
                    server.setStatus(ServerStatus.ERROR);
                    server.setLastErrorMessage("启动后状态检查失败");
                    
                    addMonitorLog(id, server.getName(), LogType.ERROR, LogLevel.ERROR, 
                        "服务器启动失败：状态检查失败", ServerStatus.STARTING.name(), ServerStatus.ERROR.name());
                    logger.error("Server started but status check failed: {}", server.getName());
                    return false;
                }
            } else {
                server.setStatus(ServerStatus.ERROR);
                String errorMsg = result.getOutput() != null ? result.getOutput() : "命令执行失败，退出码: " + result.getExitCode();
                server.setLastErrorMessage(errorMsg);
                
                addMonitorLog(id, server.getName(), LogType.ERROR, LogLevel.ERROR, 
                    "服务器启动失败：" + errorMsg, ServerStatus.STARTING.name(), ServerStatus.ERROR.name());
                logger.error("Failed to start server {}: {}", server.getName(), errorMsg);
                return false;
            }
        } catch (Exception e) {
            server.setStatus(ServerStatus.ERROR);
            server.setLastErrorMessage(e.getMessage());
            
            addMonitorLog(id, server.getName(), LogType.ERROR, LogLevel.ERROR, 
                "服务器启动异常：" + e.getMessage(), ServerStatus.STARTING.name(), ServerStatus.ERROR.name());
            logger.error("Exception starting server {}", server.getName(), e);
            return false;
        }
    }

    @Override
    public boolean stopServer(Long id) {
        AppServer server = serverMap.get(id);
        if (server == null) {
            logger.error("Server not found: {}", id);
            return false;
        }

        ServerStatus oldStatus = server.getStatus();
        server.setStatus(ServerStatus.STOPPING);
        server.setLastStopTime(new Date());
        
        addMonitorLog(id, server.getName(), LogType.STOP, LogLevel.INFO, 
            "正在停止服务器...", oldStatus.name(), ServerStatus.STOPPING.name());

        try {
            String command = server.getStopCommand();
            if (command == null || command.isEmpty()) {
                // 如果没有配置停止命令，尝试使用PID停止
                if (server.getPid() != null && !server.getPid().isEmpty()) {
                    command = "kill -15 " + server.getPid();
                } else {
                    throw new IllegalStateException("停止命令未配置且无法获取PID");
                }
            }

            // 替换{pid}占位符
            if (server.getPid() != null) {
                command = command.replace("{pid}", server.getPid());
            }

            CommandResult result = commandService.executeCommand(command);
            
            // 等待几秒后检查状态
            Thread.sleep(2000);
            
            if (!isServerRunning(id)) {
                server.setStatus(ServerStatus.STOPPED);
                server.setPid(null);
                server.resetRestartCount();
                
                addMonitorLog(id, server.getName(), LogType.STOP, LogLevel.INFO, 
                    "服务器已停止", ServerStatus.STOPPING.name(), ServerStatus.STOPPED.name());
                logger.info("Server stopped successfully: {}", server.getName());
                return true;
            } else {
                // 如果优雅停止失败，尝试强制停止
                if (server.getPid() != null) {
                    commandService.executeCommand("kill -9 " + server.getPid());
                    Thread.sleep(1000);
                    
                    if (!isServerRunning(id)) {
                        server.setStatus(ServerStatus.STOPPED);
                        server.setPid(null);
                        
                        addMonitorLog(id, server.getName(), LogType.STOP, LogLevel.WARNING, 
                            "服务器已强制停止", ServerStatus.STOPPING.name(), ServerStatus.STOPPED.name());
                        logger.warn("Server force stopped: {}", server.getName());
                        return true;
                    }
                }
                
                server.setStatus(ServerStatus.ERROR);
                server.setLastErrorMessage("停止服务器失败");
                
                addMonitorLog(id, server.getName(), LogType.ERROR, LogLevel.ERROR, 
                    "停止服务器失败", ServerStatus.STOPPING.name(), ServerStatus.ERROR.name());
                logger.error("Failed to stop server: {}", server.getName());
                return false;
            }
        } catch (Exception e) {
            server.setStatus(ServerStatus.ERROR);
            server.setLastErrorMessage(e.getMessage());
            
            addMonitorLog(id, server.getName(), LogType.ERROR, LogLevel.ERROR, 
                "停止服务器异常：" + e.getMessage(), ServerStatus.STOPPING.name(), ServerStatus.ERROR.name());
            logger.error("Exception stopping server {}", server.getName(), e);
            return false;
        }
    }

    @Override
    public boolean restartServer(Long id) {
        AppServer server = serverMap.get(id);
        if (server == null) {
            return false;
        }

        addMonitorLog(id, server.getName(), LogType.RESTART, LogLevel.INFO, 
            "正在重启服务器...");
        logger.info("Restarting server: {}", server.getName());

        // 先停止
        if (server.getStatus() == ServerStatus.RUNNING) {
            if (!stopServer(id)) {
                logger.warn("Failed to stop server during restart: {}", server.getName());
            }
        }

        // 等待一下
        try {
            Thread.sleep(2000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        // 再启动
        return startServer(id);
    }

    @Override
    public ServerStatus getServerStatus(Long id) {
        AppServer server = serverMap.get(id);
        if (server == null) {
            return null;
        }
        return server.getStatus();
    }

    @Override
    public boolean isServerRunning(Long id) {
        AppServer server = serverMap.get(id);
        if (server == null) {
            return false;
        }

        try {
            String command = server.getStatusCommand();
            if (command == null || command.isEmpty()) {
                // 如果没有状态命令，尝试通过端口检查
                return checkPort(server.getHost(), server.getPort());
            }

            CommandResult result = commandService.executeCommand(command);
            
            if (result.isSuccess() && result.getOutput() != null) {
                String output = result.getOutput().toLowerCase();
                // 根据输出判断进程是否存在
                if (System.getProperty("os.name").toLowerCase().contains("win")) {
                    return output.contains(server.getName().toLowerCase()) || 
                           output.contains("running") ||
                           (server.getServerType() == ServerType.MYSQL && output.contains("running"));
                } else {
                    // Linux/Unix系统
                    String[] lines = output.split("\n");
                    for (String line : lines) {
                        if (!line.trim().isEmpty() && !line.contains("grep")) {
                            return true;
                        }
                    }
                }
            }
            
            // 如果命令检查失败，尝试端口检查
            return checkPort(server.getHost(), server.getPort());
        } catch (Exception e) {
            logger.error("Error checking server status: {}", server.getName(), e);
            return false;
        }
    }

    @Override
    public ServerRuntimeInfo getRuntimeInfo(Long id) {
        AppServer server = serverMap.get(id);
        if (server == null) {
            return null;
        }

        ServerRuntimeInfo info = runtimeInfoMap.getOrDefault(id, new ServerRuntimeInfo());
        info.setServerId(id);
        info.setServerName(server.getName());
        info.setPid(server.getPid());

        if (server.getStatus() == ServerStatus.RUNNING && server.getPid() != null) {
            try {
                // 获取进程资源使用情况
                updateProcessInfo(info, server.getPid());
            } catch (Exception e) {
                logger.error("Error getting runtime info for server: {}", server.getName(), e);
            }
        }

        runtimeInfoMap.put(id, info);
        return info;
    }

    @Override
    public List<String> getServerLogs(Long id, int lines) {
        AppServer server = serverMap.get(id);
        if (server == null || server.getLogPath() == null) {
            return new ArrayList<>();
        }

        List<String> logs = new ArrayList<>();
        File logFile = new File(server.getLogPath());
        
        if (!logFile.exists()) {
            logs.add("日志文件不存在: " + server.getLogPath());
            return logs;
        }

        try {
            // 使用tail命令获取最后N行
            String command = System.getProperty("os.name").toLowerCase().contains("win")
                ? "powershell -Command \"Get-Content '" + server.getLogPath() + "' -Tail " + lines + "\""
                : "tail -n " + lines + " " + server.getLogPath();
            
            CommandResult result = commandService.executeCommand(command);
            if (result.isSuccess() && result.getOutput() != null) {
                String[] logLines = result.getOutput().split("\n");
                for (String line : logLines) {
                    if (!line.trim().isEmpty()) {
                        logs.add(line);
                    }
                }
            }
        } catch (Exception e) {
            logger.error("Error reading log file: {}", server.getLogPath(), e);
            logs.add("读取日志失败: " + e.getMessage());
        }

        return logs;
    }

    @Override
    public List<ServerMonitorLog> getMonitorLogs(Long serverId, int limit) {
        List<ServerMonitorLog> result = new ArrayList<>();
        
        for (ServerMonitorLog log : monitorLogs) {
            if (serverId == null || serverId.equals(log.getServerId())) {
                result.add(log);
            }
        }
        
        // 按时间倒序排序
        result.sort((a, b) -> b.getCreateTime().compareTo(a.getCreateTime()));
        
        // 限制返回数量
        if (result.size() > limit) {
            result = result.subList(0, limit);
        }
        
        return result;
    }

    @Override
    public List<String> batchStartServers(List<Long> ids) {
        List<String> results = new ArrayList<>();
        for (Long id : ids) {
            AppServer server = serverMap.get(id);
            if (server != null) {
                boolean success = startServer(id);
                results.add(server.getName() + ": " + (success ? "成功" : "失败"));
            }
        }
        return results;
    }

    @Override
    public List<String> batchStopServers(List<Long> ids) {
        List<String> results = new ArrayList<>();
        for (Long id : ids) {
            AppServer server = serverMap.get(id);
            if (server != null) {
                boolean success = stopServer(id);
                results.add(server.getName() + ": " + (success ? "成功" : "失败"));
            }
        }
        return results;
    }

    @Override
    public ServerStatistics getServerStatistics() {
        ServerStatistics stats = new ServerStatistics();
        
        for (AppServer server : serverMap.values()) {
            stats.setTotalCount(stats.getTotalCount() + 1);
            
            switch (server.getStatus()) {
                case RUNNING:
                    stats.setRunningCount(stats.getRunningCount() + 1);
                    break;
                case STOPPED:
                    stats.setStoppedCount(stats.getStoppedCount() + 1);
                    break;
                case ERROR:
                    stats.setErrorCount(stats.getErrorCount() + 1);
                    break;
                case STARTING:
                    stats.setStartingCount(stats.getStartingCount() + 1);
                    break;
                case STOPPING:
                    stats.setStoppingCount(stats.getStoppingCount() + 1);
                    break;
                default:
                    break;
            }
        }
        
        return stats;
    }

    @Override
    public boolean healthCheck(Long id) {
        AppServer server = serverMap.get(id);
        if (server == null) {
            return false;
        }

        ServerRuntimeInfo info = runtimeInfoMap.computeIfAbsent(id, k -> {
            ServerRuntimeInfo newInfo = new ServerRuntimeInfo();
            newInfo.setServerId(id);
            newInfo.setServerName(server.getName());
            return newInfo;
        });

        boolean passed = false;
        String message = "";

        try {
            // 1. 检查进程是否存在
            boolean processRunning = isServerRunning(id);
            
            // 2. 如果有健康检查URL，进行HTTP检查
            if (server.getHealthCheckUrl() != null && !server.getHealthCheckUrl().isEmpty()) {
                passed = checkHttpHealth(server.getHealthCheckUrl());
                message = passed ? "HTTP健康检查通过" : "HTTP健康检查失败";
            } else {
                passed = processRunning;
                message = processRunning ? "进程运行正常" : "进程未运行";
            }

            // 3. 检查端口
            if (passed && server.getPort() != null) {
                boolean portOpen = checkPort(server.getHost(), server.getPort());
                if (!portOpen) {
                    passed = false;
                    message = "端口 " + server.getPort() + " 无法连接";
                }
            }

        } catch (Exception e) {
            passed = false;
            message = "健康检查异常: " + e.getMessage();
            logger.error("Health check error for server: {}", server.getName(), e);
        }

        info.setHealthCheckPassed(passed);
        info.setHealthCheckMessage(message);
        info.setLastHealthCheckTime(new Date());
        info.setUpdateTime(new Date());

        // 记录健康检查日志
        LogLevel level = passed ? LogLevel.INFO : LogLevel.WARNING;
        addMonitorLog(id, server.getName(), LogType.HEALTH_CHECK, level, message);

        return passed;
    }

    @Override
    public List<ServerType> getServerTypes() {
        return Arrays.asList(ServerType.values());
    }

    /**
     * 定期检查所有服务器状态
     */
    @Scheduled(fixedRate = 30000)
    public void scheduledServerCheck() {
        for (AppServer server : serverMap.values()) {
            try {
                // 检查服务器实际状态
                boolean actuallyRunning = isServerRunning(server.getId());
                ServerStatus currentStatus = server.getStatus();
                
                // 状态不一致时更新
                if (actuallyRunning && currentStatus != ServerStatus.RUNNING && 
                    currentStatus != ServerStatus.STARTING) {
                    server.setStatus(ServerStatus.RUNNING);
                    server.setPid(getProcessId(server));
                    addMonitorLog(server.getId(), server.getName(), LogType.STATUS_CHANGE, 
                        LogLevel.INFO, "检测到服务器已运行", currentStatus.name(), ServerStatus.RUNNING.name());
                } else if (!actuallyRunning && currentStatus == ServerStatus.RUNNING) {
                    server.setStatus(ServerStatus.STOPPED);
                    addMonitorLog(server.getId(), server.getName(), LogType.STATUS_CHANGE, 
                        LogLevel.WARNING, "检测到服务器已停止", currentStatus.name(), ServerStatus.STOPPED.name());
                    
                    // 自动重启检查
                    if (server.getAutoRestart() && !server.isMaxRestartReached()) {
                        addMonitorLog(server.getId(), server.getName(), LogType.AUTO_RESTART, 
                            LogLevel.WARNING, "触发自动重启机制");
                        server.incrementRestartCount();
                        startServer(server.getId());
                    }
                }
                
                // 执行健康检查
                if (server.getStatus() == ServerStatus.RUNNING) {
                    healthCheck(server.getId());
                }
                
            } catch (Exception e) {
                logger.error("Error in scheduled check for server: {}", server.getName(), e);
            }
        }
    }

    /**
     * 生成唯一ID
     */
    private Long generateId() {
        return System.currentTimeMillis();
    }

    /**
     * 获取进程ID
     */
    private String getProcessId(AppServer server) {
        try {
            String command = server.getStatusCommand();
            if (command == null || command.isEmpty()) {
                return null;
            }

            CommandResult result = commandService.executeCommand(command);
            if (result.isSuccess() && result.getOutput() != null) {
                String output = result.getOutput();
                // 解析PID
                Pattern pattern = Pattern.compile("\\s+(\\d+)\\s+");
                Matcher matcher = pattern.matcher(output);
                if (matcher.find()) {
                    return matcher.group(1).trim();
                }
            }
        } catch (Exception e) {
            logger.error("Error getting process ID for server: {}", server.getName(), e);
        }
        return null;
    }

    /**
     * 检查端口是否开放
     */
    private boolean checkPort(String host, Integer port) {
        if (port == null) {
            return false;
        }
        
        try {
            String command = System.getProperty("os.name").toLowerCase().contains("win")
                ? "netstat -an | findstr \":" + port + "\""
                : "netstat -tuln | grep ':" + port + "'";
            
            CommandResult result = commandService.executeCommand(command);
            return result.isSuccess() && result.getOutput() != null && 
                   result.getOutput().contains(port.toString());
        } catch (Exception e) {
            logger.error("Error checking port {}:{}", host, port, e);
            return false;
        }
    }

    /**
     * HTTP健康检查
     */
    private boolean checkHttpHealth(String urlString) {
        HttpURLConnection connection = null;
        try {
            URL url = new URL(urlString);
            connection = (HttpURLConnection) url.openConnection();
            connection.setRequestMethod("GET");
            connection.setConnectTimeout((int) HEALTH_CHECK_TIMEOUT);
            connection.setReadTimeout((int) HEALTH_CHECK_TIMEOUT);
            connection.setInstanceFollowRedirects(true);
            
            int responseCode = connection.getResponseCode();
            return responseCode >= 200 && responseCode < 400;
        } catch (Exception e) {
            logger.debug("HTTP health check failed for URL: {}", urlString);
            return false;
        } finally {
            if (connection != null) {
                connection.disconnect();
            }
        }
    }

    /**
     * 更新进程信息
     */
    private void updateProcessInfo(ServerRuntimeInfo info, String pid) {
        try {
            String command = System.getProperty("os.name").toLowerCase().contains("win")
                ? "wmic process where ProcessId=" + pid + " get WorkingSetSize,UserModeTime,KernelModeTime"
                : "ps -p " + pid + " -o %cpu,%mem,rss,etime";
            
            CommandResult result = commandService.executeCommand(command);
            if (result.isSuccess() && result.getOutput() != null) {
                String output = result.getOutput();
                // 解析CPU和内存使用
                if (!System.getProperty("os.name").toLowerCase().contains("win")) {
                    String[] lines = output.split("\n");
                    if (lines.length > 1) {
                        String[] parts = lines[1].trim().split("\\s+");
                        if (parts.length >= 3) {
                            try {
                                info.setCpuUsage(Double.parseDouble(parts[0]));
                                info.setMemoryUsageBytes(Long.parseLong(parts[2]) * 1024);
                            } catch (NumberFormatException e) {
                                logger.debug("Error parsing process info");
                            }
                        }
                    }
                }
            }
        } catch (Exception e) {
            logger.error("Error updating process info for PID: {}", pid, e);
        }
    }

    /**
     * 添加监控日志
     */
    private void addMonitorLog(Long serverId, String serverName, LogType type, 
            LogLevel level, String message) {
        addMonitorLog(serverId, serverName, type, level, message, null, null);
    }

    /**
     * 添加监控日志（带状态变更）
     */
    private void addMonitorLog(Long serverId, String serverName, LogType type, 
            LogLevel level, String message, String oldStatus, String newStatus) {
        ServerMonitorLog log = new ServerMonitorLog();
        log.setServerId(serverId);
        log.setServerName(serverName);
        log.setLogType(type);
        log.setLogLevel(level);
        log.setMessage(message);
        log.setOldStatus(oldStatus);
        log.setNewStatus(newStatus);
        log.setCreateTime(new Date());
        
        monitorLogs.add(log);
        
        // 限制日志数量
        if (monitorLogs.size() > MAX_LOG_ENTRIES) {
            monitorLogs.remove(0);
        }
    }
}
