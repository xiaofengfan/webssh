package com.krm.monitor.sysmonitor.model;

import java.util.List;

public class SystemMonitorData {
    private CpuInfo cpuInfo;
    private MemoryInfo memoryInfo;
    private List<DiskInfo> diskInfos;
    private List<NetworkInfo> networkInfos;
    private ServiceResponseInfo serviceResponseInfo;

    // Getters and Setters
    public CpuInfo getCpuInfo() { return cpuInfo; }
    public void setCpuInfo(CpuInfo cpuInfo) { this.cpuInfo = cpuInfo; }
    public MemoryInfo getMemoryInfo() { return memoryInfo; }
    public void setMemoryInfo(MemoryInfo memoryInfo) { this.memoryInfo = memoryInfo; }
    public List<DiskInfo> getDiskInfos() { return diskInfos; }
    public void setDiskInfos(List<DiskInfo> diskInfos) { this.diskInfos = diskInfos; }
    public List<NetworkInfo> getNetworkInfos() { return networkInfos; }
    public void setNetworkInfos(List<NetworkInfo> networkInfos) { this.networkInfos = networkInfos; }
    public ServiceResponseInfo getServiceResponseInfo() { return serviceResponseInfo; }
    public void setServiceResponseInfo(ServiceResponseInfo serviceResponseInfo) { this.serviceResponseInfo = serviceResponseInfo; }
}
