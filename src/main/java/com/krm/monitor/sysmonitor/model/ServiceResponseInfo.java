package com.krm.monitor.sysmonitor.model;

public class ServiceResponseInfo {
    private long singleResponseTime;
    private long[] testResponseTimes;
    private long averageResponseTime;

    // Getters and Setters
    public long getSingleResponseTime() { return singleResponseTime; }
    public void setSingleResponseTime(long singleResponseTime) { this.singleResponseTime = singleResponseTime; }
    public long[] getTestResponseTimes() { return testResponseTimes; }
    public void setTestResponseTimes(long[] testResponseTimes) { this.testResponseTimes = testResponseTimes; }
    public long getAverageResponseTime() { return averageResponseTime; }
    public void setAverageResponseTime(long averageResponseTime) { this.averageResponseTime = averageResponseTime; }
}
