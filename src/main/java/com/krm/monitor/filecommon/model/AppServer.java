package com.krm.monitor.filecommon.model;

import javax.persistence.*;
import java.util.Date;

/**
 * 应用服务器模型类，用于管理远程应用服务器
 */
@Entity
@Table(name = "sermon_app_server")
public class AppServer {

    public enum ServerStatus {
        RUNNING("运行中", "success"),
        STOPPED("已停止", "secondary"),
        STARTING("启动中", "info"),
        STOPPING("停止中", "warning"),
        ERROR("异常", "danger"),
        UNKNOWN("未知", "dark");

        private final String displayName;
        private final String badgeClass;

        ServerStatus(String displayName, String badgeClass) {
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

    public enum ServerType {
        JAVA("Java应用", "fab fa-java"),
        NODE("Node.js应用", "fab fa-node-js"),
        PYTHON("Python应用", "fab fa-python"),
        DOCKER("Docker容器", "fab fa-docker"),
        TOMCAT("Tomcat服务器", "fas fa-server"),
        NGINX("Nginx服务器", "fas fa-globe"),
        MYSQL("MySQL数据库", "fas fa-database"),
        REDIS("Redis缓存", "fas fa-bolt"),
        CUSTOM("自定义应用", "fas fa-cog");

        private final String displayName;
        private final String iconClass;

        ServerType(String displayName, String iconClass) {
            this.displayName = displayName;
            this.iconClass = iconClass;
        }

        public String getDisplayName() {
            return displayName;
        }

        public String getIconClass() {
            return iconClass;
        }
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "name", length = 100, nullable = false)
    private String name;

    @Column(name = "description", length = 500)
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(name = "server_type", length = 50, nullable = false)
    private ServerType serverType;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", length = 50, nullable = false)
    private ServerStatus status;

    @Column(name = "host", length = 255, nullable = false)
    private String host;

    @Column(name = "port")
    private Integer port;

    @Column(name = "deploy_path", length = 500)
    private String deployPath;

    @Column(name = "start_command", length = 2000)
    private String startCommand;

    @Column(name = "stop_command", length = 2000)
    private String stopCommand;

    @Column(name = "restart_command", length = 2000)
    private String restartCommand;

    @Column(name = "status_command", length = 2000)
    private String statusCommand;

    @Column(name = "log_path", length = 500)
    private String logPath;

    @Column(name = "pid", length = 50)
    private String pid;

    @Column(name = "auto_start")
    private Boolean autoStart;

    @Column(name = "auto_restart")
    private Boolean autoRestart;

    @Column(name = "check_interval")
    private Integer checkInterval;

    @Column(name = "max_restart_attempts")
    private Integer maxRestartAttempts;

    @Column(name = "health_check_url", length = 500)
    private String healthCheckUrl;

    @Column(name = "last_start_time")
    private Date lastStartTime;

    @Column(name = "last_stop_time")
    private Date lastStopTime;

    @Column(name = "create_time")
    private Date createTime;

    @Column(name = "update_time")
    private Date updateTime;

    @Column(name = "create_by", length = 100)
    private String createBy;

    @Column(name = "restart_count")
    private Integer restartCount;

    @Column(name = "last_error_message", length = 1000)
    private String lastErrorMessage;

    public AppServer() {
        this.status = ServerStatus.UNKNOWN;
        this.autoStart = false;
        this.autoRestart = true;
        this.checkInterval = 30;
        this.maxRestartAttempts = 3;
        this.restartCount = 0;
    }

    @PrePersist
    protected void onCreate() {
        this.createTime = new Date();
        this.updateTime = new Date();
    }

    @PreUpdate
    protected void onUpdate() {
        this.updateTime = new Date();
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public ServerType getServerType() {
        return serverType;
    }

    public void setServerType(ServerType serverType) {
        this.serverType = serverType;
    }

    public ServerStatus getStatus() {
        return status;
    }

    public void setStatus(ServerStatus status) {
        this.status = status;
    }

    public String getHost() {
        return host;
    }

    public void setHost(String host) {
        this.host = host;
    }

    public Integer getPort() {
        return port;
    }

    public void setPort(Integer port) {
        this.port = port;
    }

    public String getDeployPath() {
        return deployPath;
    }

    public void setDeployPath(String deployPath) {
        this.deployPath = deployPath;
    }

    public String getStartCommand() {
        return startCommand;
    }

    public void setStartCommand(String startCommand) {
        this.startCommand = startCommand;
    }

    public String getStopCommand() {
        return stopCommand;
    }

    public void setStopCommand(String stopCommand) {
        this.stopCommand = stopCommand;
    }

    public String getRestartCommand() {
        return restartCommand;
    }

    public void setRestartCommand(String restartCommand) {
        this.restartCommand = restartCommand;
    }

    public String getStatusCommand() {
        return statusCommand;
    }

    public void setStatusCommand(String statusCommand) {
        this.statusCommand = statusCommand;
    }

    public String getLogPath() {
        return logPath;
    }

    public void setLogPath(String logPath) {
        this.logPath = logPath;
    }

    public String getPid() {
        return pid;
    }

    public void setPid(String pid) {
        this.pid = pid;
    }

    public Boolean getAutoStart() {
        return autoStart;
    }

    public void setAutoStart(Boolean autoStart) {
        this.autoStart = autoStart;
    }

    public Boolean getAutoRestart() {
        return autoRestart;
    }

    public void setAutoRestart(Boolean autoRestart) {
        this.autoRestart = autoRestart;
    }

    public Integer getCheckInterval() {
        return checkInterval;
    }

    public void setCheckInterval(Integer checkInterval) {
        this.checkInterval = checkInterval;
    }

    public Integer getMaxRestartAttempts() {
        return maxRestartAttempts;
    }

    public void setMaxRestartAttempts(Integer maxRestartAttempts) {
        this.maxRestartAttempts = maxRestartAttempts;
    }

    public String getHealthCheckUrl() {
        return healthCheckUrl;
    }

    public void setHealthCheckUrl(String healthCheckUrl) {
        this.healthCheckUrl = healthCheckUrl;
    }

    public Date getLastStartTime() {
        return lastStartTime;
    }

    public void setLastStartTime(Date lastStartTime) {
        this.lastStartTime = lastStartTime;
    }

    public Date getLastStopTime() {
        return lastStopTime;
    }

    public void setLastStopTime(Date lastStopTime) {
        this.lastStopTime = lastStopTime;
    }

    public Date getCreateTime() {
        return createTime;
    }

    public void setCreateTime(Date createTime) {
        this.createTime = createTime;
    }

    public Date getUpdateTime() {
        return updateTime;
    }

    public void setUpdateTime(Date updateTime) {
        this.updateTime = updateTime;
    }

    public String getCreateBy() {
        return createBy;
    }

    public void setCreateBy(String createBy) {
        this.createBy = createBy;
    }

    public Integer getRestartCount() {
        return restartCount;
    }

    public void setRestartCount(Integer restartCount) {
        this.restartCount = restartCount;
    }

    public String getLastErrorMessage() {
        return lastErrorMessage;
    }

    public void setLastErrorMessage(String lastErrorMessage) {
        this.lastErrorMessage = lastErrorMessage;
    }

    public String getStatusDisplayName() {
        return status != null ? status.getDisplayName() : "未知";
    }

    public String getStatusBadgeClass() {
        return status != null ? status.getBadgeClass() : "dark";
    }

    public String getServerTypeDisplayName() {
        return serverType != null ? serverType.getDisplayName() : "未知";
    }

    public String getServerTypeIconClass() {
        return serverType != null ? serverType.getIconClass() : "fas fa-question";
    }

    public void incrementRestartCount() {
        if (this.restartCount == null) {
            this.restartCount = 0;
        }
        this.restartCount++;
    }

    public void resetRestartCount() {
        this.restartCount = 0;
    }

    public boolean isMaxRestartReached() {
        return this.restartCount != null && this.maxRestartAttempts != null
                && this.restartCount >= this.maxRestartAttempts;
    }

    @Override
    public String toString() {
        return "AppServer{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", serverType=" + serverType +
                ", status=" + status +
                ", host='" + host + '\'' +
                ", port=" + port +
                '}';
    }
}