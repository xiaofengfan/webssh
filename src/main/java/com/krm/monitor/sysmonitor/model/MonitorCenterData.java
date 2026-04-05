package com.krm.monitor.sysmonitor.model;

public class MonitorCenterData {
    // SQL解析监控
    private long todayParseTotal;
    private double parseSuccessRate;
    private int parseFailures;
    private int avgParseTime;

    // 服务监控
    private int totalServices;
    private int runningServices;
    private double serviceHealth;
    private int responseTimeouts;
    private int serviceExceptions;

    // 告警监控
    private int todayAlarms;
    private int unhandledAlarms;
    private int handledAlarms;
    private int criticalAlarms;

    // 基础环境监控
    private int totalServers;
    private double avgCpuUsage;
    private double avgMemoryUsage;
    private double avgDiskUsage;

    // 系统监控数据
    private SystemMonitorData systemMonitorData;

    // Getters and Setters
    // SQL解析监控
    public long getTodayParseTotal() { return todayParseTotal; }
    public void setTodayParseTotal(long todayParseTotal) { this.todayParseTotal = todayParseTotal; }
    public double getParseSuccessRate() { return parseSuccessRate; }
    public void setParseSuccessRate(double parseSuccessRate) { this.parseSuccessRate = parseSuccessRate; }
    public int getParseFailures() { return parseFailures; }
    public void setParseFailures(int parseFailures) { this.parseFailures = parseFailures; }
    public int getAvgParseTime() { return avgParseTime; }
    public void setAvgParseTime(int avgParseTime) { this.avgParseTime = avgParseTime; }

    // 服务监控
    public int getTotalServices() { return totalServices; }
    public void setTotalServices(int totalServices) { this.totalServices = totalServices; }
    public int getRunningServices() { return runningServices; }
    public void setRunningServices(int runningServices) { this.runningServices = runningServices; }
    public double getServiceHealth() { return serviceHealth; }
    public void setServiceHealth(double serviceHealth) { this.serviceHealth = serviceHealth; }
    public int getResponseTimeouts() { return responseTimeouts; }
    public void setResponseTimeouts(int responseTimeouts) { this.responseTimeouts = responseTimeouts; }
    public int getServiceExceptions() { return serviceExceptions; }
    public void setServiceExceptions(int serviceExceptions) { this.serviceExceptions = serviceExceptions; }

    // 告警监控
    public int getTodayAlarms() { return todayAlarms; }
    public void setTodayAlarms(int todayAlarms) { this.todayAlarms = todayAlarms; }
    public int getUnhandledAlarms() { return unhandledAlarms; }
    public void setUnhandledAlarms(int unhandledAlarms) { this.unhandledAlarms = unhandledAlarms; }
    public int getHandledAlarms() { return handledAlarms; }
    public void setHandledAlarms(int handledAlarms) { this.handledAlarms = handledAlarms; }
    public int getCriticalAlarms() { return criticalAlarms; }
    public void setCriticalAlarms(int criticalAlarms) { this.criticalAlarms = criticalAlarms; }

    // 基础环境监控
    public int getTotalServers() { return totalServers; }
    public void setTotalServers(int totalServers) { this.totalServers = totalServers; }
    public double getAvgCpuUsage() { return avgCpuUsage; }
    public void setAvgCpuUsage(double avgCpuUsage) { this.avgCpuUsage = avgCpuUsage; }
    public double getAvgMemoryUsage() { return avgMemoryUsage; }
    public void setAvgMemoryUsage(double avgMemoryUsage) { this.avgMemoryUsage = avgMemoryUsage; }
    public double getAvgDiskUsage() { return avgDiskUsage; }
    public void setAvgDiskUsage(double avgDiskUsage) { this.avgDiskUsage = avgDiskUsage; }

    // 系统监控数据
    public SystemMonitorData getSystemMonitorData() { return systemMonitorData; }
    public void setSystemMonitorData(SystemMonitorData systemMonitorData) { this.systemMonitorData = systemMonitorData; }
}
