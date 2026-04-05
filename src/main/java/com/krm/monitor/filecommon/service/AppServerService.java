package com.krm.monitor.filecommon.service;

import com.krm.monitor.filecommon.model.AppServer;
import com.krm.monitor.filecommon.model.ServerMonitorLog;
import com.krm.monitor.filecommon.model.ServerRuntimeInfo;

import java.util.List;

/**
 * 应用服务器管理服务接口
 */
public interface AppServerService {

    /**
     * 获取所有应用服务器列表
     */
    List<AppServer> getAllServers();

    /**
     * 根据ID获取应用服务器
     */
    AppServer getServerById(Long id);

    /**
     * 保存应用服务器
     */
    AppServer saveServer(AppServer server);

    /**
     * 更新应用服务器
     */
    AppServer updateServer(AppServer server);

    /**
     * 删除应用服务器
     */
    boolean deleteServer(Long id);

    /**
     * 启动服务器
     */
    boolean startServer(Long id);

    /**
     * 停止服务器
     */
    boolean stopServer(Long id);

    /**
     * 重启服务器
     */
    boolean restartServer(Long id);

    /**
     * 获取服务器状态
     */
    AppServer.ServerStatus getServerStatus(Long id);

    /**
     * 检查服务器是否运行中
     */
    boolean isServerRunning(Long id);

    /**
     * 获取服务器运行时信息
     */
    ServerRuntimeInfo getRuntimeInfo(Long id);

    /**
     * 获取服务器日志
     */
    List<String> getServerLogs(Long id, int lines);

    /**
     * 获取实时监控日志
     */
    List<ServerMonitorLog> getMonitorLogs(Long serverId, int limit);

    /**
     * 批量启动服务器
     */
    List<String> batchStartServers(List<Long> ids);

    /**
     * 批量停止服务器
     */
    List<String> batchStopServers(List<Long> ids);

    /**
     * 获取服务器统计信息
     */
    ServerStatistics getServerStatistics();

    /**
     * 执行健康检查
     */
    boolean healthCheck(Long id);

    /**
     * 获取服务器类型列表
     */
    List<AppServer.ServerType> getServerTypes();

    /**
     * 服务器统计信息内部类
     */
    class ServerStatistics {
        private int totalCount;
        private int runningCount;
        private int stoppedCount;
        private int errorCount;
        private int startingCount;
        private int stoppingCount;

        public int getTotalCount() {
            return totalCount;
        }

        public void setTotalCount(int totalCount) {
            this.totalCount = totalCount;
        }

        public int getRunningCount() {
            return runningCount;
        }

        public void setRunningCount(int runningCount) {
            this.runningCount = runningCount;
        }

        public int getStoppedCount() {
            return stoppedCount;
        }

        public void setStoppedCount(int stoppedCount) {
            this.stoppedCount = stoppedCount;
        }

        public int getErrorCount() {
            return errorCount;
        }

        public void setErrorCount(int errorCount) {
            this.errorCount = errorCount;
        }

        public int getStartingCount() {
            return startingCount;
        }

        public void setStartingCount(int startingCount) {
            this.startingCount = startingCount;
        }

        public int getStoppingCount() {
            return stoppingCount;
        }

        public void setStoppingCount(int stoppingCount) {
            this.stoppingCount = stoppingCount;
        }
    }
}
