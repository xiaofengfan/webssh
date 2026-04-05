package com.krm.monitor.sysmonitor.model;

public class DiskInfo {
    private String path;
    private String totalSpace;
    private String usedSpace;
    private String freeSpace;
    private double usagePercentage;

    // Getters and Setters
    public String getPath() { return path; }
    public void setPath(String path) { this.path = path; }
    public String getTotalSpace() { return totalSpace; }
    public void setTotalSpace(String totalSpace) { this.totalSpace = totalSpace; }
    public String getUsedSpace() { return usedSpace; }
    public void setUsedSpace(String usedSpace) { this.usedSpace = usedSpace; }
    public String getFreeSpace() { return freeSpace; }
    public void setFreeSpace(String freeSpace) { this.freeSpace = freeSpace; }
    public double getUsagePercentage() { return usagePercentage; }
    public void setUsagePercentage(double usagePercentage) { this.usagePercentage = usagePercentage; }
}
