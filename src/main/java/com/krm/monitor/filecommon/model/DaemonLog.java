package com.krm.monitor.filecommon.model;

import javax.persistence.*;
import java.util.Date;

@Entity
@Table(name = "sermon_daemon_log")
public class DaemonLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "service_id")
    private Long serviceId;

    @Column(name = "service_name")
    private String serviceName;

    @Column(name = "log_type", nullable = false)
    private String logType;

    @Column(name = "log_level", nullable = false)
    private String logLevel;

    @Column(name = "log_content", columnDefinition = "TEXT")
    private String logContent;

    @Column(name = "log_time", nullable = false)
    private Date logTime;

    @Column(name = "operator")
    private String operator;

    @Column(name = "result")
    private String result;

    @Column(name = "error_message", columnDefinition = "TEXT")
    private String errorMessage;

    @Column(name = "duration")
    private Long duration;

    @Column(name = "ip_address")
    private String ipAddress;

    @Column(name = "additional_info", columnDefinition = "TEXT")
    private String additionalInfo;

    public DaemonLog() {
        this.logTime = new Date();
        this.logLevel = "INFO";
        this.logType = "MONITOR";
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getServiceId() {
        return serviceId;
    }

    public void setServiceId(Long serviceId) {
        this.serviceId = serviceId;
    }

    public String getServiceName() {
        return serviceName;
    }

    public void setServiceName(String serviceName) {
        this.serviceName = serviceName;
    }

    public String getLogType() {
        return logType;
    }

    public void setLogType(String logType) {
        this.logType = logType;
    }

    public String getLogLevel() {
        return logLevel;
    }

    public void setLogLevel(String logLevel) {
        this.logLevel = logLevel;
    }

    public String getLogContent() {
        return logContent;
    }

    public void setLogContent(String logContent) {
        this.logContent = logContent;
    }

    public Date getLogTime() {
        return logTime;
    }

    public void setLogTime(Date logTime) {
        this.logTime = logTime;
    }

    public String getOperator() {
        return operator;
    }

    public void setOperator(String operator) {
        this.operator = operator;
    }

    public String getResult() {
        return result;
    }

    public void setResult(String result) {
        this.result = result;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public void setErrorMessage(String errorMessage) {
        this.errorMessage = errorMessage;
    }

    public Long getDuration() {
        return duration;
    }

    public void setDuration(Long duration) {
        this.duration = duration;
    }

    public String getIpAddress() {
        return ipAddress;
    }

    public void setIpAddress(String ipAddress) {
        this.ipAddress = ipAddress;
    }

    public String getAdditionalInfo() {
        return additionalInfo;
    }

    public void setAdditionalInfo(String additionalInfo) {
        this.additionalInfo = additionalInfo;
    }

    public static final String LOG_TYPE_MONITOR = "MONITOR";
    public static final String LOG_TYPE_HANDLING = "HANDLING";
    public static final String LOG_TYPE_NOTIFICATION = "NOTIFICATION";
    public static final String LOG_TYPE_RESTART = "RESTART";
    public static final String LOG_TYPE_STATUS_CHANGE = "STATUS_CHANGE";

    public static final String LOG_LEVEL_DEBUG = "DEBUG";
    public static final String LOG_LEVEL_INFO = "INFO";
    public static final String LOG_LEVEL_WARN = "WARN";
    public static final String LOG_LEVEL_ERROR = "ERROR";

    public static final String RESULT_SUCCESS = "SUCCESS";
    public static final String RESULT_FAILURE = "FAILURE";
    public static final String RESULT_PARTIAL = "PARTIAL";
}