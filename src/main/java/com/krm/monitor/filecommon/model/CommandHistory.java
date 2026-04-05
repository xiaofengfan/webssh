package com.krm.monitor.filecommon.model;

import javax.persistence.*;
import java.util.Date;

/**
 * 命令历史记录模型类，用于存储用户执行过的命令历史
 */
@Entity
@Table(name = "sermon_command_history")
public class CommandHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "command", length = 2000, nullable = false)
    private String command;

    @Column(name = "result", length = 10000)
    private String result;

    @Column(name = "success", nullable = false)
    private boolean success;

    @Column(name = "execution_time", nullable = false)
    private Date executionTime;

    @Column(name = "username", length = 100)
    private String username;

    public CommandHistory() {
        this.executionTime = new Date();
    }

    public CommandHistory(String command, String result, boolean success) {
        this.command = command;
        this.result = result;
        this.success = success;
        this.executionTime = new Date();
    }

    @PrePersist
    protected void onCreate() {
        if (this.executionTime == null) {
            this.executionTime = new Date();
        }
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getCommand() {
        return command;
    }

    public void setCommand(String command) {
        this.command = command;
    }

    public String getResult() {
        return result;
    }

    public void setResult(String result) {
        this.result = result;
    }

    public boolean isSuccess() {
        return success;
    }

    public void setSuccess(boolean success) {
        this.success = success;
    }

    public Date getExecutionTime() {
        return executionTime;
    }

    public void setExecutionTime(Date executionTime) {
        this.executionTime = executionTime;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getFormattedExecutionTime() {
        if (executionTime == null) {
            return "";
        }
        return java.text.DateFormat.getDateTimeInstance(java.text.DateFormat.MEDIUM, java.text.DateFormat.MEDIUM)
                .format(executionTime);
    }

    public String getStatusClass() {
        return success ? "text-success" : "text-danger";
    }

    public String getStatusIconClass() {
        return success ? "fas fa-check-circle" : "fas fa-times-circle";
    }

    @Override
    public String toString() {
        return "CommandHistory{" +
                "id=" + id +
                ", command='" + command + '\'' +
                ", success=" + success +
                ", executionTime=" + executionTime +
                ", username='" + username + '\'' +
                '}';
    }
}