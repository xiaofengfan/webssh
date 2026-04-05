package com.krm.monitor.filecommon.model;

import javax.persistence.*;
import java.util.Date;

/**
 * 应用服务配置实体类，包含基本信息、监测信息和启停命令
 */
@Entity
@Table(name = "sermon_app_service")
public class AppService {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // ==================== 基本信息 ====================
    private String serviceName;         // 服务名称
    private String serviceCode;         // 服务编码
    private String type;               // 服务类型
    private String version;             // 版本号
    private String deployPath;          // 部署路径
    private String workDir;             // 工作目录
    private String owner;               // 负责人
    private String contactInfo;         // 联系方式
    private String description;         // 服务描述

    // ==================== 服务监测信息 ====================
    private Double cpuThreshold;        // CPU使用率阈值（百分比）
    private Double memoryThreshold;     // 内存使用率阈值（百分比）
    private Double diskThreshold;       // 磁盘使用率阈值（百分比）
    private Integer healthCheckInterval;// 健康检查频率（秒）
    private String healthCheckUrl;      // 健康检查URL
    private Integer healthCheckTimeout; // 健康检查超时时间（毫秒）
    private Boolean enableAlert;        // 是否启用告警
    private String alertLevel;          // 告警级别（low/medium/high/critical）
    private String alertRecipients;     // 告警接收人（逗号分隔）
    private Boolean enableLogCollection;// 是否启用日志采集
    private String logPaths;            // 日志文件路径（逗号分隔）
    private String logPatterns;         // 日志异常模式（JSON格式）

    // ==================== 启停命令 ====================
    private String commandType;         // 命令类型（standard/template/remote）
    private String startCommand;        // 启动命令
    private String stopCommand;         // 停止命令
    private String restartCommand;      // 重启命令
    private String checkCommand;        // 状态检查命令
    private String commandTemplate;     // 命令模板（支持参数替换）
    private String commandDescription;  // 命令说明文档
    private Integer startupTimeout;     // 启动超时时间（秒）
    private Integer stopTimeout;        // 停止超时时间（秒）
    private Integer maxRetries;         // 最大重试次数
    private Integer retryInterval;      // 重试间隔（秒）
    private Boolean autoRestart;        // 崩溃时是否自动重启

    // ==================== 关联信息 ====================
    private Long serverId;              // 所属服务器ID
    private String serverName;          // 服务器名称（冗余字段，避免关联查询）
    private String category;            // 服务分类
    private String status;              // 服务状态（stopped/running/error/maintenance）
    private Integer sortOrder;          // 排序序号

    // ==================== 元数据 ====================
    @Temporal(TemporalType.TIMESTAMP)
    private Date createTime;            // 创建时间
    @Temporal(TemporalType.TIMESTAMP)
    private Date updateTime;            // 更新时间
    @Temporal(TemporalType.TIMESTAMP)
    private Date lastRunTime;           // 最后运行时间
    @Temporal(TemporalType.TIMESTAMP)
    private Date lastCheckTime;         // 最后检查时间
    private String lastRunStatus;       // 最后运行状态
    private String lastError;           // 最后错误信息
    private Integer lockVersion;         // 版本号（用于乐观锁和版本控制）
    private String configVersion;       // 配置版本号

    // 构造函数
    public AppService() {
        this.createTime = new Date();
        this.updateTime = new Date();
        this.lockVersion = 1;
        this.status = "stopped";
        this.enableAlert = false;
        this.enableLogCollection = false;
        this.autoRestart = false;
        this.healthCheckInterval = 60;
        this.healthCheckTimeout = 5000;
        this.startupTimeout = 120;
        this.stopTimeout = 60;
        this.maxRetries = 3;
        this.retryInterval = 30;
        this.sortOrder = 0;
    }

    // getter和setter方法
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getServiceName() {
        return serviceName;
    }

    public String getName() {
        return serviceName;
    }

    public void setServiceName(String serviceName) {
        this.serviceName = serviceName;
    }

    public String getServiceCode() {
        return serviceCode;
    }

    public void setServiceCode(String serviceCode) {
        this.serviceCode = serviceCode;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getVersion() {
        return version;
    }

    public void setVersion(String version) {
        this.version = version;
    }

    public String getDeployPath() {
        return deployPath;
    }

    public void setDeployPath(String deployPath) {
        this.deployPath = deployPath;
    }

    public String getWorkDir() {
        return workDir;
    }

    public void setWorkDir(String workDir) {
        this.workDir = workDir;
    }

    public String getOwner() {
        return owner;
    }

    public void setOwner(String owner) {
        this.owner = owner;
    }

    public String getContactInfo() {
        return contactInfo;
    }

    public void setContactInfo(String contactInfo) {
        this.contactInfo = contactInfo;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Double getCpuThreshold() {
        return cpuThreshold;
    }

    public void setCpuThreshold(Double cpuThreshold) {
        this.cpuThreshold = cpuThreshold;
    }

    public Double getMemoryThreshold() {
        return memoryThreshold;
    }

    public void setMemoryThreshold(Double memoryThreshold) {
        this.memoryThreshold = memoryThreshold;
    }

    public Double getDiskThreshold() {
        return diskThreshold;
    }

    public void setDiskThreshold(Double diskThreshold) {
        this.diskThreshold = diskThreshold;
    }

    public Integer getHealthCheckInterval() {
        return healthCheckInterval;
    }

    public void setHealthCheckInterval(Integer healthCheckInterval) {
        this.healthCheckInterval = healthCheckInterval;
    }

    public String getHealthCheckUrl() {
        return healthCheckUrl;
    }

    public void setHealthCheckUrl(String healthCheckUrl) {
        this.healthCheckUrl = healthCheckUrl;
    }

    public Integer getHealthCheckTimeout() {
        return healthCheckTimeout;
    }

    public void setHealthCheckTimeout(Integer healthCheckTimeout) {
        this.healthCheckTimeout = healthCheckTimeout;
    }

    public Boolean getEnableAlert() {
        return enableAlert;
    }

    public void setEnableAlert(Boolean enableAlert) {
        this.enableAlert = enableAlert;
    }

    public String getAlertLevel() {
        return alertLevel;
    }

    public void setAlertLevel(String alertLevel) {
        this.alertLevel = alertLevel;
    }

    public String getAlertRecipients() {
        return alertRecipients;
    }

    public void setAlertRecipients(String alertRecipients) {
        this.alertRecipients = alertRecipients;
    }

    public Boolean getEnableLogCollection() {
        return enableLogCollection;
    }

    public void setEnableLogCollection(Boolean enableLogCollection) {
        this.enableLogCollection = enableLogCollection;
    }

    public String getLogPaths() {
        return logPaths;
    }

    public void setLogPaths(String logPaths) {
        this.logPaths = logPaths;
    }

    public String getLogPatterns() {
        return logPatterns;
    }

    public void setLogPatterns(String logPatterns) {
        this.logPatterns = logPatterns;
    }

    public String getCommandType() {
        return commandType;
    }

    public void setCommandType(String commandType) {
        this.commandType = commandType;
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

    public String getCheckCommand() {
        return checkCommand;
    }

    public void setCheckCommand(String checkCommand) {
        this.checkCommand = checkCommand;
    }

    public String getCommandTemplate() {
        return commandTemplate;
    }

    public void setCommandTemplate(String commandTemplate) {
        this.commandTemplate = commandTemplate;
    }

    public String getCommandDescription() {
        return commandDescription;
    }

    public void setCommandDescription(String commandDescription) {
        this.commandDescription = commandDescription;
    }

    public Integer getStartupTimeout() {
        return startupTimeout;
    }

    public void setStartupTimeout(Integer startupTimeout) {
        this.startupTimeout = startupTimeout;
    }

    public Integer getStopTimeout() {
        return stopTimeout;
    }

    public void setStopTimeout(Integer stopTimeout) {
        this.stopTimeout = stopTimeout;
    }

    public Integer getMaxRetries() {
        return maxRetries;
    }

    public void setMaxRetries(Integer maxRetries) {
        this.maxRetries = maxRetries;
    }

    public Integer getRetryInterval() {
        return retryInterval;
    }

    public void setRetryInterval(Integer retryInterval) {
        this.retryInterval = retryInterval;
    }

    public Boolean getAutoRestart() {
        return autoRestart;
    }

    public void setAutoRestart(Boolean autoRestart) {
        this.autoRestart = autoRestart;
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

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Integer getSortOrder() {
        return sortOrder;
    }

    public void setSortOrder(Integer sortOrder) {
        this.sortOrder = sortOrder;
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

    public Date getLastRunTime() {
        return lastRunTime;
    }

    public void setLastRunTime(Date lastRunTime) {
        this.lastRunTime = lastRunTime;
    }

    public Date getLastCheckTime() {
        return lastCheckTime;
    }

    public void setLastCheckTime(Date lastCheckTime) {
        this.lastCheckTime = lastCheckTime;
    }

    public String getLastRunStatus() {
        return lastRunStatus;
    }

    public void setLastRunStatus(String lastRunStatus) {
        this.lastRunStatus = lastRunStatus;
    }

    public String getLastError() {
        return lastError;
    }

    public void setLastError(String lastError) {
        this.lastError = lastError;
    }

    public Integer getLockVersion() {
        return lockVersion;
    }

    public void setLockVersion(Integer lockVersion) {
        this.lockVersion = lockVersion;
    }

    public String getConfigVersion() {
        return configVersion;
    }

    public void setConfigVersion(String configVersion) {
        this.configVersion = configVersion;
    }

    /**
     * 获取状态显示文本
     */
    public String getStatusText() {
        if ("stopped".equals(status)) {
            return "已停止";
        } else if ("running".equals(status)) {
            return "运行中";
        } else if ("error".equals(status)) {
            return "异常";
        } else if ("maintenance".equals(status)) {
            return "维护中";
        }
        return "未知";
    }

    /**
     * 获取状态类名（用于前端显示）
     */
    public String getStatusClass() {
        if ("stopped".equals(status)) {
            return "secondary";
        } else if ("running".equals(status)) {
            return "success";
        } else if ("error".equals(status)) {
            return "danger";
        } else if ("maintenance".equals(status)) {
            return "warning";
        }
        return "secondary";
    }

    @Override
    public String toString() {
        return "AppService{" +
                "id=" + id +
                ", serviceName='" + serviceName + '\'' +
                ", serviceCode='" + serviceCode + '\'' +
                ", status='" + status + '\'' +
                ", serverId=" + serverId +
                '}';
    }
}
