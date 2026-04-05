package com.krm.monitor.filecommon.model;

import java.util.Date;

/**
 * 命令执行结果模型类，用于存储命令执行的结果信息
 */
public class CommandResult {
    private String command;        // 执行的命令
    private String output;         // 命令输出
    private int exitCode;          // 退出码
    private boolean success;       // 是否执行成功
    private Date executionTime;    // 执行时间

    // 构造函数
    public CommandResult() {
        this.executionTime = new Date();
    }

    public CommandResult(String command, String output, int exitCode) {
        this.command = command;
        this.output = output;
        this.exitCode = exitCode;
        this.success = (exitCode == 0);
        this.executionTime = new Date();
    }

    // getter和setter方法
    public String getCommand() {
        return command;
    }

    public void setCommand(String command) {
        this.command = command;
    }

    public String getOutput() {
        return output;
    }

    public void setOutput(String output) {
        this.output = output;
    }

    public int getExitCode() {
        return exitCode;
    }

    public void setExitCode(int exitCode) {
        this.exitCode = exitCode;
        this.success = (exitCode == 0);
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

    /**
     * 获取格式化后的执行时间
     * @return 格式化后的时间字符串
     */
    public String getFormattedExecutionTime() {
        if (executionTime == null) {
            return "";
        }
        return java.text.DateFormat.getTimeInstance(java.text.DateFormat.MEDIUM).format(executionTime);
    }

    /**
     * 获取状态类名（用于前端显示）
     * @return 状态类名
     */
    public String getStatusClass() {
        return success ? "text-success" : "text-danger";
    }

    /**
     * 获取状态图标类名（用于前端显示）
     * @return 状态图标类名
     */
    public String getStatusIconClass() {
        return success ? "fas fa-check-circle" : "fas fa-times-circle";
    }

    @Override
    public String toString() {
        return "CommandResult{" +
                "command='" + command + '\'' +
                ", output='" + output + '\'' +
                ", exitCode=" + exitCode +
                ", success=" + success +
                ", executionTime=" + executionTime +
                '}';
    }
}