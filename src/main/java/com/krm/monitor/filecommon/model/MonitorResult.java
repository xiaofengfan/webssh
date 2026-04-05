package com.krm.monitor.filecommon.model;

import javax.persistence.*;
import java.util.Date;

/**
 * 监测结果模型类，用于记录应用的监测结果
 */
@Entity
@Table(name = "sermon_monitor_result")
public class MonitorResult {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "monitor_config_id", nullable = false, referencedColumnName = "id")
    private MonitorConfig monitorConfig;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "service_id", nullable = false, referencedColumnName = "id")
    private AppService service;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "node_id", referencedColumnName = "id")
    private AppNode node;

    @Column(name = "check_time", nullable = false)
    private Date checkTime;

    @Column(name = "status", length = 50, nullable = false)
    private String status;

    @Column(name = "response_time")
    private Integer responseTime;

    @Column(name = "actual_status_code")
    private Integer actualStatusCode;

    @Column(name = "actual_content", columnDefinition = "TEXT")
    private String actualContent;

    @Column(name = "error_message", length = 1000)
    private String errorMessage;

    @Column(name = "execution_time")
    private Integer executionTime;

    public MonitorResult() {
        this.checkTime = new Date();
    }

    @PrePersist
    protected void onCreate() {
        if (this.checkTime == null) {
            this.checkTime = new Date();
        }
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public MonitorConfig getMonitorConfig() {
        return monitorConfig;
    }

    public void setMonitorConfig(MonitorConfig monitorConfig) {
        this.monitorConfig = monitorConfig;
    }

    public AppService getService() {
        return service;
    }

    public void setService(AppService service) {
        this.service = service;
    }

    public AppNode getNode() {
        return node;
    }

    public void setNode(AppNode node) {
        this.node = node;
    }

    public Date getCheckTime() {
        return checkTime;
    }

    public void setCheckTime(Date checkTime) {
        this.checkTime = checkTime;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Integer getResponseTime() {
        return responseTime;
    }

    public void setResponseTime(Integer responseTime) {
        this.responseTime = responseTime;
    }

    public Integer getActualStatusCode() {
        return actualStatusCode;
    }

    public void setActualStatusCode(Integer actualStatusCode) {
        this.actualStatusCode = actualStatusCode;
    }

    public String getActualContent() {
        return actualContent;
    }

    public void setActualContent(String actualContent) {
        this.actualContent = actualContent;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public void setErrorMessage(String errorMessage) {
        this.errorMessage = errorMessage;
    }

    public Integer getExecutionTime() {
        return executionTime;
    }

    public void setExecutionTime(Integer executionTime) {
        this.executionTime = executionTime;
    }

    public String getStatusClass() {
        if ("success".equals(status)) {
            return "success";
        } else if ("failure".equals(status)) {
            return "danger";
        } else if ("timeout".equals(status)) {
            return "warning";
        }
        return "secondary";
    }

    @Override
    public String toString() {
        return "MonitorResult{" +
                "id=" + id +
                ", status='" + status + '\'' +
                ", checkTime=" + checkTime +
                ", responseTime=" + responseTime +
                ", executionTime=" + executionTime +
                '}';
    }
}