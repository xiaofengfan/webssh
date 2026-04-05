package com.krm.monitor.sysmonitor.model;

public class MemoryInfo {
    // JVM内存
    private String totalMemory;
    private String maxMemory;
    private String freeMemory;
    private String usedMemory;
    private String availableMemory;

    // 堆内存
    private String heapInit;
    private String heapUsed;
    private String heapCommitted;
    private String heapMax;

    // 非堆内存
    private String nonHeapInit;
    private String nonHeapUsed;
    private String nonHeapCommitted;
    private String nonHeapMax;

    // 物理内存 (字符串表示，用于显示)
    private String physicalMemory;
    private String freePhysicalMemory;
    private String usedPhysicalMemory;

    // 物理内存 (原始数值，用于计算)
    private long physicalMemoryBytes;
    private long freePhysicalMemoryBytes;
    private long usedPhysicalMemoryBytes;

    // Getters and Setters (全部)
    public String getTotalMemory() { return totalMemory; }
    public void setTotalMemory(String totalMemory) { this.totalMemory = totalMemory; }
    public String getMaxMemory() { return maxMemory; }
    public void setMaxMemory(String maxMemory) { this.maxMemory = maxMemory; }
    public String getFreeMemory() { return freeMemory; }
    public void setFreeMemory(String freeMemory) { this.freeMemory = freeMemory; }
    public String getUsedMemory() { return usedMemory; }
    public void setUsedMemory(String usedMemory) { this.usedMemory = usedMemory; }
    public String getAvailableMemory() { return availableMemory; }
    public void setAvailableMemory(String availableMemory) { this.availableMemory = availableMemory; }
    public String getHeapInit() { return heapInit; }
    public void setHeapInit(String heapInit) { this.heapInit = heapInit; }
    public String getHeapUsed() { return heapUsed; }
    public void setHeapUsed(String heapUsed) { this.heapUsed = heapUsed; }
    public String getHeapCommitted() { return heapCommitted; }
    public void setHeapCommitted(String heapCommitted) { this.heapCommitted = heapCommitted; }
    public String getHeapMax() { return heapMax; }
    public void setHeapMax(String heapMax) { this.heapMax = heapMax; }
    public String getNonHeapInit() { return nonHeapInit; }
    public void setNonHeapInit(String nonHeapInit) { this.nonHeapInit = nonHeapInit; }
    public String getNonHeapUsed() { return nonHeapUsed; }
    public void setNonHeapUsed(String nonHeapUsed) { this.nonHeapUsed = nonHeapUsed; }
    public String getNonHeapCommitted() { return nonHeapCommitted; }
    public void setNonHeapCommitted(String nonHeapCommitted) { this.nonHeapCommitted = nonHeapCommitted; }
    public String getNonHeapMax() { return nonHeapMax; }
    public void setNonHeapMax(String nonHeapMax) { this.nonHeapMax = nonHeapMax; }
    public String getPhysicalMemory() { return physicalMemory; }
    public void setPhysicalMemory(String physicalMemory) { this.physicalMemory = physicalMemory; }
    public String getFreePhysicalMemory() { return freePhysicalMemory; }
    public void setFreePhysicalMemory(String freePhysicalMemory) { this.freePhysicalMemory = freePhysicalMemory; }
    public String getUsedPhysicalMemory() { return usedPhysicalMemory; }
    public void setUsedPhysicalMemory(String usedPhysicalMemory) { this.usedPhysicalMemory = usedPhysicalMemory; }

    // 新增原始数值字段的getter和setter
    public long getPhysicalMemoryBytes() { return physicalMemoryBytes; }
    public void setPhysicalMemoryBytes(long physicalMemoryBytes) { this.physicalMemoryBytes = physicalMemoryBytes; }
    public long getFreePhysicalMemoryBytes() { return freePhysicalMemoryBytes; }
    public void setFreePhysicalMemoryBytes(long freePhysicalMemoryBytes) { this.freePhysicalMemoryBytes = freePhysicalMemoryBytes; }
    public long getUsedPhysicalMemoryBytes() { return usedPhysicalMemoryBytes; }
    public void setUsedPhysicalMemoryBytes(long usedPhysicalMemoryBytes) { this.usedPhysicalMemoryBytes = usedPhysicalMemoryBytes; }
}