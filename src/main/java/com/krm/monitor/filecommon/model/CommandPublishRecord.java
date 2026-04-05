package com.krm.monitor.filecommon.model;

import javax.persistence.*;
import java.util.Date;

@Entity
@Table(name = "sermon_command_publish_record")
public class CommandPublishRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "command_id", nullable = false, referencedColumnName = "id")
    private ManagedCommand command;

    @Column(name = "server_name", length = 100, nullable = false)
    private String serverName;

    @Column(name = "server_ip", length = 100, nullable = false)
    private String serverIp;

    @Column(name = "deploy_path", length = 500)
    private String deployPath;

    @Column(name = "publish_time", nullable = false)
    private Date publishTime;

    @Column(name = "published_by", length = 100)
    private String publishedBy;

    @Column(name = "publish_result", length = 1000)
    private String publishResult;

    @Column(name = "status", length = 50, nullable = false)
    private String status;

    @Column(name = "execute_log", length = 2000)
    private String executeLog;

    @PrePersist
    protected void onCreate() {
        if (this.publishTime == null) {
            this.publishTime = new Date();
        }
        if (this.status == null) {
            this.status = "success";
        }
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public ManagedCommand getCommand() {
        return command;
    }

    public void setCommand(ManagedCommand command) {
        this.command = command;
    }

    public String getServerName() {
        return serverName;
    }

    public void setServerName(String serverName) {
        this.serverName = serverName;
    }

    public String getServerIp() {
        return serverIp;
    }

    public void setServerIp(String serverIp) {
        this.serverIp = serverIp;
    }

    public String getDeployPath() {
        return deployPath;
    }

    public void setDeployPath(String deployPath) {
        this.deployPath = deployPath;
    }

    public Date getPublishTime() {
        return publishTime;
    }

    public void setPublishTime(Date publishTime) {
        this.publishTime = publishTime;
    }

    public String getPublishedBy() {
        return publishedBy;
    }

    public void setPublishedBy(String publishedBy) {
        this.publishedBy = publishedBy;
    }

    public String getPublishResult() {
        return publishResult;
    }

    public void setPublishResult(String publishResult) {
        this.publishResult = publishResult;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getExecuteLog() {
        return executeLog;
    }

    public void setExecuteLog(String executeLog) {
        this.executeLog = executeLog;
    }

    public String getFormattedPublishTime() {
        if (publishTime == null) {
            return "";
        }
        return java.text.DateFormat.getDateTimeInstance(java.text.DateFormat.MEDIUM, java.text.DateFormat.MEDIUM)
                .format(publishTime);
    }

    @Override
    public String toString() {
        return "CommandPublishRecord{" +
                "id=" + id +
                ", serverName='" + serverName + '\'' +
                ", serverIp='" + serverIp + '\'' +
                ", publishTime=" + publishTime +
                ", status='" + status + '\'' +
                '}';
    }
}