package com.krm.monitor.filecommon.model;

import javax.persistence.*;
import java.util.Date;

@Entity
@Table(name = "sermon_resource_config")
public class ResourceMonitorConfig {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "name", length = 100, nullable = false)
    private String name;

    @Column(name = "description", length = 500)
    private String description;

    @Column(name = "monitor_type", length = 50, nullable = false)
    private String monitorType;

    @Column(name = "enabled")
    private Boolean enabled;

    @Column(name = "check_interval")
    private Integer checkInterval;

    @Column(name = "api_url", length = 500)
    private String apiUrl;

    @Column(name = "api_method", length = 20)
    private String apiMethod;

    @Column(name = "api_headers", length = 1000)
    private String apiHeaders;

    @Column(name = "api_body", length = 2000)
    private String apiBody;

    @Column(name = "expected_content", length = 500)
    private String expectedContent;

    @Column(name = "expected_status_code")
    private Integer expectedStatusCode;

    @Column(name = "timeout")
    private Integer timeout;

    @Column(name = "command", length = 1000)
    private String command;

    @Column(name = "expected_output", length = 500)
    private String expectedOutput;

    @Column(name = "expected_return_code")
    private Integer expectedReturnCode;

    @Column(name = "consecutive_failures_threshold")
    private Integer consecutiveFailuresThreshold;

    @Column(name = "log_retention_days")
    private Integer logRetentionDays;

    @Column(name = "alert_enabled")
    private Boolean alertEnabled;

    @Column(name = "alert_email", length = 200)
    private String alertEmail;

    @Column(name = "alert_webhook", length = 500)
    private String alertWebhook;

    @Column(name = "create_time")
    private Date createTime;

    @Column(name = "update_time")
    private Date updateTime;

    @Column(name = "create_by", length = 100)
    private String createBy;

    @Column(name = "last_check_time")
    private Date lastCheckTime;

    @Column(name = "last_status", length = 50)
    private String lastStatus;

    public ResourceMonitorConfig() {
        this.enabled = true;
        this.checkInterval = 60;
        this.timeout = 30;
        this.consecutiveFailuresThreshold = 3;
        this.logRetentionDays = 30;
        this.alertEnabled = true;
        this.monitorType = "API";
        this.apiMethod = "GET";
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

    public String getMonitorType() {
        return monitorType;
    }

    public void setMonitorType(String monitorType) {
        this.monitorType = monitorType;
    }

    public Boolean getEnabled() {
        return enabled;
    }

    public void setEnabled(Boolean enabled) {
        this.enabled = enabled;
    }

    public Integer getCheckInterval() {
        return checkInterval;
    }

    public void setCheckInterval(Integer checkInterval) {
        this.checkInterval = checkInterval;
    }

    public String getApiUrl() {
        return apiUrl;
    }

    public void setApiUrl(String apiUrl) {
        this.apiUrl = apiUrl;
    }

    public String getApiMethod() {
        return apiMethod;
    }

    public void setApiMethod(String apiMethod) {
        this.apiMethod = apiMethod;
    }

    public String getApiHeaders() {
        return apiHeaders;
    }

    public void setApiHeaders(String apiHeaders) {
        this.apiHeaders = apiHeaders;
    }

    public String getApiBody() {
        return apiBody;
    }

    public void setApiBody(String apiBody) {
        this.apiBody = apiBody;
    }

    public String getExpectedContent() {
        return expectedContent;
    }

    public void setExpectedContent(String expectedContent) {
        this.expectedContent = expectedContent;
    }

    public Integer getExpectedStatusCode() {
        return expectedStatusCode;
    }

    public void setExpectedStatusCode(Integer expectedStatusCode) {
        this.expectedStatusCode = expectedStatusCode;
    }

    public Integer getTimeout() {
        return timeout;
    }

    public void setTimeout(Integer timeout) {
        this.timeout = timeout;
    }

    public String getCommand() {
        return command;
    }

    public void setCommand(String command) {
        this.command = command;
    }

    public String getExpectedOutput() {
        return expectedOutput;
    }

    public void setExpectedOutput(String expectedOutput) {
        this.expectedOutput = expectedOutput;
    }

    public Integer getExpectedReturnCode() {
        return expectedReturnCode;
    }

    public void setExpectedReturnCode(Integer expectedReturnCode) {
        this.expectedReturnCode = expectedReturnCode;
    }

    public Integer getConsecutiveFailuresThreshold() {
        return consecutiveFailuresThreshold;
    }

    public void setConsecutiveFailuresThreshold(Integer consecutiveFailuresThreshold) {
        this.consecutiveFailuresThreshold = consecutiveFailuresThreshold;
    }

    public Integer getLogRetentionDays() {
        return logRetentionDays;
    }

    public void setLogRetentionDays(Integer logRetentionDays) {
        this.logRetentionDays = logRetentionDays;
    }

    public Boolean getAlertEnabled() {
        return alertEnabled;
    }

    public void setAlertEnabled(Boolean alertEnabled) {
        this.alertEnabled = alertEnabled;
    }

    public String getAlertEmail() {
        return alertEmail;
    }

    public void setAlertEmail(String alertEmail) {
        this.alertEmail = alertEmail;
    }

    public String getAlertWebhook() {
        return alertWebhook;
    }

    public void setAlertWebhook(String alertWebhook) {
        this.alertWebhook = alertWebhook;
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

    public Date getLastCheckTime() {
        return lastCheckTime;
    }

    public void setLastCheckTime(Date lastCheckTime) {
        this.lastCheckTime = lastCheckTime;
    }

    public String getLastStatus() {
        return lastStatus;
    }

    public void setLastStatus(String lastStatus) {
        this.lastStatus = lastStatus;
    }

    public String getMonitorTypeDisplayName() {
        if ("API".equals(monitorType)) return "API监测";
        if ("COMMAND".equals(monitorType)) return "命令监测";
        if ("PORT".equals(monitorType)) return "端口监测";
        if ("PROCESS".equals(monitorType)) return "进程监测";
        return monitorType;
    }
}