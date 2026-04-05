package com.krm.monitor.filecommon.model;

import javax.persistence.*;
import java.util.Date;

/**
 * 系统资源模型类，用于存储系统资源使用情况
 */
@Entity
@Table(name = "sermon_system_resource")
public class SystemResource {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private double cpuUsage;
    private double memoryUsage;
    private double diskUsage;
    private long totalMemory;
    private long usedMemory;
    private long totalDisk;
    private long usedDisk;
    private int activeProcesses;
    @Temporal(TemporalType.TIMESTAMP)
    private Date timestamp;

    public SystemResource() {
        this.timestamp = new Date();
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public double getCpuUsage() {
        return cpuUsage;
    }

    public void setCpuUsage(double cpuUsage) {
        this.cpuUsage = cpuUsage;
    }

    public double getMemoryUsage() {
        return memoryUsage;
    }

    public void setMemoryUsage(double memoryUsage) {
        this.memoryUsage = memoryUsage;
    }

    public double getDiskUsage() {
        return diskUsage;
    }

    public void setDiskUsage(double diskUsage) {
        this.diskUsage = diskUsage;
    }

    public long getTotalMemory() {
        return totalMemory;
    }

    public void setTotalMemory(long totalMemory) {
        this.totalMemory = totalMemory;
    }

    public long getUsedMemory() {
        return usedMemory;
    }

    public void setUsedMemory(long usedMemory) {
        this.usedMemory = usedMemory;
    }

    public long getTotalDisk() {
        return totalDisk;
    }

    public void setTotalDisk(long totalDisk) {
        this.totalDisk = totalDisk;
    }

    public long getUsedDisk() {
        return usedDisk;
    }

    public void setUsedDisk(long usedDisk) {
        this.usedDisk = usedDisk;
    }

    public int getActiveProcesses() {
        return activeProcesses;
    }

    public void setActiveProcesses(int activeProcesses) {
        this.activeProcesses = activeProcesses;
    }

    public Date getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(Date timestamp) {
        this.timestamp = timestamp;
    }

    public String getFormattedTotalMemory() {
        return formatSize(totalMemory);
    }

    public String getFormattedUsedMemory() {
        return formatSize(usedMemory);
    }

    public String getFormattedTotalDisk() {
        return formatSize(totalDisk);
    }

    public String getFormattedUsedDisk() {
        return formatSize(usedDisk);
    }

    public String getFormattedTimestamp() {
        if (timestamp == null) {
            return "";
        }
        return java.text.DateFormat.getTimeInstance(java.text.DateFormat.MEDIUM).format(timestamp);
    }

    public String getCpuUsageStatusClass() {
        if (cpuUsage < 50) {
            return "bg-success";
        } else if (cpuUsage < 80) {
            return "bg-warning";
        } else {
            return "bg-danger";
        }
    }

    public String getMemoryUsageStatusClass() {
        if (memoryUsage < 50) {
            return "bg-success";
        } else if (memoryUsage < 80) {
            return "bg-warning";
        } else {
            return "bg-danger";
        }
    }

    public String getDiskUsageStatusClass() {
        if (diskUsage < 50) {
            return "bg-success";
        } else if (diskUsage < 80) {
            return "bg-warning";
        } else {
            return "bg-danger";
        }
    }

    private String formatSize(long size) {
        if (size < 1024) {
            return size + " B";
        } else if (size < 1024 * 1024) {
            return String.format("%.2f KB", size / 1024.0);
        } else if (size < 1024 * 1024 * 1024) {
            return String.format("%.2f MB", size / (1024.0 * 1024.0));
        } else {
            return String.format("%.2f GB", size / (1024.0 * 1024.0 * 1024.0));
        }
    }

    @Override
    public String toString() {
        return "SystemResource{" +
                "cpuUsage=" + cpuUsage +
                ", memoryUsage=" + memoryUsage +
                ", diskUsage=" + diskUsage +
                ", totalMemory=" + totalMemory +
                ", usedMemory=" + usedMemory +
                ", totalDisk=" + totalDisk +
                ", usedDisk=" + usedDisk +
                ", activeProcesses=" + activeProcesses +
                ", timestamp=" + timestamp +
                '}';
    }
}
