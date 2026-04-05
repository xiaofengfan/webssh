package com.krm.monitor.filecommon.model;

import javax.persistence.*;
import java.util.Date;

/**
 * 服务器监控日志模型类
 */
@Entity
@Table(name = "sermon_monitor_log")
public class ServerMonitorLog {

    public enum LogLevel {
        DEBUG("调试", "secondary"),
        INFO("信息", "info"),
        WARNING("警告", "warning"),
        ERROR("错误", "danger"),
        CRITICAL("严重", "dark");

        private final String displayName;
        private final String badgeClass;

        LogLevel(String displayName, String badgeClass) {
            this.displayName = displayName;
            this.badgeClass = badgeClass;
        }

        public String getDisplayName() {
            return displayName;
        }

        public String getBadgeClass() {
            return badgeClass;
        }
    }

    public enum LogType {
        STATUS_CHANGE("状态变更"),
        START("启动"),
        STOP("停止"),
        RESTART("重启"),
        HEALTH_CHECK("健康检查"),
        AUTO_RESTART("自动重启"),
        ERROR("错误"),
        WARNING("警告"),
        INFO("信息");

        private final String displayName;

        LogType(String displayName) {
            this.displayName = displayName;
        }

        public String getDisplayName() {
            return displayName;
        }
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "server_id", nullable = false)
    private Long serverId;

    @Column(name = "server_name", length = 100)
    private String serverName;

    @Enumerated(EnumType.STRING)
    @Column(name = "log_type", length = 50, nullable = false)
    private LogType logType;

    @Enumerated(EnumType.STRING)
    @Column(name = "log_level", length = 50, nullable = false)
    private LogLevel logLevel;

    @Column(name = "message", length = 1000, nullable = false)
    private String message;

    @Column(name = "details", length = 5000)
    private String details;

    @Column(name = "old_status", length = 50)
    private String oldStatus;

    @Column(name = "new_status", length = 50)
    private String newStatus;

    @Column(name = "create_time")
    private Date createTime;

    public ServerMonitorLog() {
        this.createTime = new Date();
    }

    public ServerMonitorLog(Long serverId, String serverName, LogType logType, LogLevel logLevel, String message) {
        this();
        this.serverId = serverId;
        this.serverName = serverName;
        this.logType = logType;
        this.logLevel = logLevel;
        this.message = message;
    }

    @PrePersist
    protected void onCreate() {
        if (this.createTime == null) {
            this.createTime = new Date();
        }
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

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

    public LogType getLogType() {
        return logType;
    }

    public void setLogType(LogType logType) {
        this.logType = logType;
    }

    public LogLevel getLogLevel() {
        return logLevel;
    }

    public void setLogLevel(LogLevel logLevel) {
        this.logLevel = logLevel;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public String getDetails() {
        return details;
    }

    public void setDetails(String details) {
        this.details = details;
    }

    public String getOldStatus() {
        return oldStatus;
    }

    public void setOldStatus(String oldStatus) {
        this.oldStatus = oldStatus;
    }

    public String getNewStatus() {
        return newStatus;
    }

    public void setNewStatus(String newStatus) {
        this.newStatus = newStatus;
    }

    public Date getCreateTime() {
        return createTime;
    }

    public void setCreateTime(Date createTime) {
        this.createTime = createTime;
    }

    public String getLogTypeDisplayName() {
        return logType != null ? logType.getDisplayName() : "未知";
    }

    public String getLogLevelDisplayName() {
        return logLevel != null ? logLevel.getDisplayName() : "未知";
    }

    public String getLogLevelBadgeClass() {
        return logLevel != null ? logLevel.getBadgeClass() : "secondary";
    }

    @Override
    public String toString() {
        return "ServerMonitorLog{" +
                "id=" + id +
                ", serverId=" + serverId +
                ", serverName='" + serverName + '\'' +
                ", logType=" + logType +
                ", logLevel=" + logLevel +
                ", message='" + message + '\'' +
                ", createTime=" + createTime +
                '}';
    }
}