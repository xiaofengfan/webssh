package com.krm.monitor.filecommon.model;

import java.util.Date;

/**
 * 服务器运行时信息模型类
 */
public class ServerRuntimeInfo {

    private Long serverId;
    private String serverName;
    private String pid;
    private Long uptime;
    private Double cpuUsage;
    private Long memoryUsage;
    private Long memoryUsageBytes;
    private Integer threadCount;
    private Integer connectionCount;
    private Date lastHealthCheckTime;
    private Boolean healthCheckPassed;
    private String healthCheckMessage;
    private Date updateTime;

    public ServerRuntimeInfo() {
        this.updateTime = new Date();
        this.cpuUsage = 0.0;
        this.memoryUsage = 0L;
        this.threadCount = 0;
        this.connectionCount = 0;
        this.healthCheckPassed = false;
    }

    // Getters and Setters
    public Long getServerId() {
        return serverId;
    }

    public void setServerId(Long serverId) {
        this.serverId = serverId;
    }

    public String getServerName() {
        return serverName;
    }

    public void setServerName(String serverName) {
        this.serverName = serverName;
    }

    public String getPid() {
        return pid;
    }

    public void setPid(String pid) {
        this.pid = pid;
    }

    public Long getUptime() {
        return uptime;
    }

    public void setUptime(Long uptime) {
        this.uptime = uptime;
    }

    public Double getCpuUsage() {
        return cpuUsage;
    }

    public void setCpuUsage(Double cpuUsage) {
        this.cpuUsage = cpuUsage;
    }

    public Long getMemoryUsage() {
        return memoryUsage;
    }

    public void setMemoryUsage(Long memoryUsage) {
        this.memoryUsage = memoryUsage;
    }

    public Long getMemoryUsageBytes() {
        return memoryUsageBytes;
    }

    public void setMemoryUsageBytes(Long memoryUsageBytes) {
        this.memoryUsageBytes = memoryUsageBytes;
    }

    public Integer getThreadCount() {
        return threadCount;
    }

    public void setThreadCount(Integer threadCount) {
        this.threadCount = threadCount;
    }

    public Integer getConnectionCount() {
        return connectionCount;
    }

    public void setConnectionCount(Integer connectionCount) {
        this.connectionCount = connectionCount;
    }

    public Date getLastHealthCheckTime() {
        return lastHealthCheckTime;
    }

    public void setLastHealthCheckTime(Date lastHealthCheckTime) {
        this.lastHealthCheckTime = lastHealthCheckTime;
    }

    public Boolean getHealthCheckPassed() {
        return healthCheckPassed;
    }

    public void setHealthCheckPassed(Boolean healthCheckPassed) {
        this.healthCheckPassed = healthCheckPassed;
    }

    public String getHealthCheckMessage() {
        return healthCheckMessage;
    }

    public void setHealthCheckMessage(String healthCheckMessage) {
        this.healthCheckMessage = healthCheckMessage;
    }

    public Date getUpdateTime() {
        return updateTime;
    }

    public void setUpdateTime(Date updateTime) {
        this.updateTime = updateTime;
    }

    /**
     * 获取格式化的运行时间
     */
    public String getFormattedUptime() {
        if (uptime == null || uptime <= 0) {
            return "-";
        }

        long seconds = uptime / 1000;
        long minutes = seconds / 60;
        long hours = minutes / 60;
        long days = hours / 24;

        if (days > 0) {
            return String.format("%d天 %02d:%02d:%02d", days, hours % 24, minutes % 60, seconds % 60);
        } else {
            return String.format("%02d:%02d:%02d", hours, minutes % 60, seconds % 60);
        }
    }

    /**
     * 获取格式化的内存使用
     */
    public String getFormattedMemoryUsage() {
        if (memoryUsageBytes == null || memoryUsageBytes <= 0) {
            return "-";
        }

        if (memoryUsageBytes < 1024 * 1024) {
            return String.format("%.2f KB", memoryUsageBytes / 1024.0);
        } else if (memoryUsageBytes < 1024 * 1024 * 1024) {
            return String.format("%.2f MB", memoryUsageBytes / (1024.0 * 1024.0));
        } else {
            return String.format("%.2f GB", memoryUsageBytes / (1024.0 * 1024.0 * 1024.0));
        }
    }

    /**
     * 获取CPU使用率百分比字符串
     */
    public String getCpuUsagePercent() {
        if (cpuUsage == null) {
            return "0.0%";
        }
        return String.format("%.1f%%", cpuUsage);
    }

    /**
     * 获取健康检查状态类名
     */
    public String getHealthCheckStatusClass() {
        if (healthCheckPassed == null) {
            return "secondary";
        }
        return healthCheckPassed ? "success" : "danger";
    }

    /**
     * 获取健康检查状态文本
     */
    public String getHealthCheckStatusText() {
        if (healthCheckPassed == null) {
            return "未检查";
        }
        return healthCheckPassed ? "正常" : "异常";
    }

    @Override
    public String toString() {
        return "ServerRuntimeInfo{" +
                "serverId=" + serverId +
                ", serverName='" + serverName + '\'' +
                ", pid='" + pid + '\'' +
                ", cpuUsage=" + cpuUsage +
                ", memoryUsageBytes=" + memoryUsageBytes +
                ", healthCheckPassed=" + healthCheckPassed +
                ", updateTime=" + updateTime +
                '}';
    }
}
