package com.krm.monitor.filecommon.model;

import javax.persistence.*;
import java.util.Date;

/**
 * 监测配置模型类，用于管理应用的监测参数和规则
 */
@Entity
@Table(name = "sermon_monitor_config")
public class MonitorConfig {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "service_id", nullable = false, referencedColumnName = "id")
    private AppService service;

    @Column(name = "monitor_type", length = 50, nullable = false)
    private String monitorType;

    @Column(name = "name", length = 100, nullable = false)
    private String name;

    @Column(name = "description", length = 500)
    private String description;

    @Column(name = "enabled", nullable = false)
    private boolean enabled = true;

    @Column(name = "check_interval", nullable = false)
    private Integer checkInterval;

    @Column(name = "timeout")
    private Integer timeout;

    @Column(name = "api_url", length = 1000)
    private String apiUrl;

    @Column(name = "api_method", length = 10)
    private String apiMethod;

    @Column(name = "api_headers", columnDefinition = "TEXT")
    private String apiHeaders;

    @Column(name = "api_body", columnDefinition = "TEXT")
    private String apiBody;

    @Column(name = "expected_status_code", length = 100)
    private String expectedStatusCode;

    @Column(name = "expected_content", columnDefinition = "TEXT")
    private String expectedContent;

    @Column(name = "check_command", columnDefinition = "TEXT")
    private String checkCommand;

    @Column(name = "execution_user", length = 100)
    private String executionUser;

    @Column(name = "expected_output", columnDefinition = "TEXT")
    private String expectedOutput;

    @Column(name = "expected_return_code", length = 100)
    private String expectedReturnCode;

    @Column(name = "consecutive_failures_threshold")
    private Integer consecutiveFailuresThreshold;

    @Column(name = "created_at")
    private Date createdAt;

    @Column(name = "updated_at")
    private Date updatedAt;

    public MonitorConfig() {
        this.enabled = true;
        this.checkInterval = 60;
        this.timeout = 30000;
        this.consecutiveFailuresThreshold = 3;
    }

    @PrePersist
    protected void onCreate() {
        this.createdAt = new Date();
        this.updatedAt = new Date();
    }

    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = new Date();
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public AppService getService() {
        return service;
    }

    public void setService(AppService service) {
        this.service = service;
    }

    public String getMonitorType() {
        return monitorType;
    }

    public void setMonitorType(String monitorType) {
        this.monitorType = monitorType;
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

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public Integer getCheckInterval() {
        return checkInterval;
    }

    public void setCheckInterval(Integer checkInterval) {
        this.checkInterval = checkInterval;
    }

    public Integer getTimeout() {
        return timeout;
    }

    public void setTimeout(Integer timeout) {
        this.timeout = timeout;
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

    public String getExpectedStatusCode() {
        return expectedStatusCode;
    }

    public void setExpectedStatusCode(String expectedStatusCode) {
        this.expectedStatusCode = expectedStatusCode;
    }

    public String getExpectedContent() {
        return expectedContent;
    }

    public void setExpectedContent(String expectedContent) {
        this.expectedContent = expectedContent;
    }

    public String getCheckCommand() {
        return checkCommand;
    }

    public void setCheckCommand(String checkCommand) {
        this.checkCommand = checkCommand;
    }

    public String getExecutionUser() {
        return executionUser;
    }

    public void setExecutionUser(String executionUser) {
        this.executionUser = executionUser;
    }

    public String getExpectedOutput() {
        return expectedOutput;
    }

    public void setExpectedOutput(String expectedOutput) {
        this.expectedOutput = expectedOutput;
    }

    public String getExpectedReturnCode() {
        return expectedReturnCode;
    }

    public void setExpectedReturnCode(String expectedReturnCode) {
        this.expectedReturnCode = expectedReturnCode;
    }

    public Integer getConsecutiveFailuresThreshold() {
        return consecutiveFailuresThreshold;
    }

    public void setConsecutiveFailuresThreshold(Integer consecutiveFailuresThreshold) {
        this.consecutiveFailuresThreshold = consecutiveFailuresThreshold;
    }

    public Date getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Date createdAt) {
        this.createdAt = createdAt;
    }

    public Date getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(Date updatedAt) {
        this.updatedAt = updatedAt;
    }

    @Override
    public String toString() {
        return "MonitorConfig{" +
                "id=" + id +
                ", monitorType='" + monitorType + '\'' +
                ", name='" + name + '\'' +
                ", enabled=" + enabled +
                ", createdAt=" + createdAt +
                ", updatedAt=" + updatedAt +
                '}';
    }
}