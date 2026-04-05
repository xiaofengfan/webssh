package com.krm.monitor.sysmonitor.service;

import com.krm.monitor.sysmonitor.model.*;
import org.springframework.stereotype.Service;

import java.io.File;
import java.lang.management.ManagementFactory;
import java.lang.management.MemoryMXBean;
import java.lang.management.MemoryUsage;
import java.lang.management.OperatingSystemMXBean;
import java.net.InetAddress;
import java.net.NetworkInterface;
import java.net.SocketException;
import java.util.ArrayList;
import java.util.Enumeration;
import java.util.List;
import java.util.concurrent.TimeUnit;

@Service
public class SystemMonitorService {

    public SystemMonitorData getFullSystemInfo() {
        SystemMonitorData monitorData = new SystemMonitorData();

        // 获取各类监控信息
        monitorData.setCpuInfo(monitorCPU());
        monitorData.setMemoryInfo(monitorMemory());
        monitorData.setDiskInfos(monitorDisk());
        monitorData.setNetworkInfos(monitorNetwork());
        monitorData.setServiceResponseInfo(testServiceResponseTime());

        return monitorData;
    }

    /**
     * 监控CPU信息
     */
    private CpuInfo monitorCPU() {
        CpuInfo cpuInfo = new CpuInfo();
        OperatingSystemMXBean osBean = ManagementFactory.getOperatingSystemMXBean();

        // 获取处理器核心数
        int processors = osBean.getAvailableProcessors();
        cpuInfo.setProcessors(processors);

        // 获取系统负载平均值（仅Unix系统可用）
        if (osBean instanceof com.sun.management.OperatingSystemMXBean) {
            com.sun.management.OperatingSystemMXBean sunOsBean =
                    (com.sun.management.OperatingSystemMXBean) osBean;
            double systemLoadAverage = sunOsBean.getSystemLoadAverage();
            cpuInfo.setSystemLoadAverage(systemLoadAverage);
        } else {
            cpuInfo.setSystemLoadAverage(-1); // 表示不可用
        }

        return cpuInfo;
    }

    /**
     * 监控内存信息
     */
    private MemoryInfo monitorMemory() {
        MemoryInfo memoryInfo = new MemoryInfo();
        Runtime runtime = Runtime.getRuntime();
        MemoryMXBean memoryBean = ManagementFactory.getMemoryMXBean();

        // JVM内存配置
        long totalMemory = runtime.totalMemory();
        long maxMemory = runtime.maxMemory();
        long freeMemory = runtime.freeMemory();
        long usedMemory = totalMemory - freeMemory;
        long availableMemory = maxMemory - usedMemory;

        memoryInfo.setTotalMemory(formatBytes(totalMemory));
        memoryInfo.setMaxMemory(formatBytes(maxMemory));
        memoryInfo.setFreeMemory(formatBytes(freeMemory));
        memoryInfo.setUsedMemory(formatBytes(usedMemory));
        memoryInfo.setAvailableMemory(formatBytes(availableMemory));

        // 堆内存使用情况
        MemoryUsage heapUsage = memoryBean.getHeapMemoryUsage();
        memoryInfo.setHeapInit(formatBytes(heapUsage.getInit()));
        memoryInfo.setHeapUsed(formatBytes(heapUsage.getUsed()));
        memoryInfo.setHeapCommitted(formatBytes(heapUsage.getCommitted()));
        memoryInfo.setHeapMax(formatBytes(heapUsage.getMax()));

        // 非堆内存使用情况
        MemoryUsage nonHeapUsage = memoryBean.getNonHeapMemoryUsage();
        memoryInfo.setNonHeapInit(formatBytes(nonHeapUsage.getInit()));
        memoryInfo.setNonHeapUsed(formatBytes(nonHeapUsage.getUsed()));
        memoryInfo.setNonHeapCommitted(formatBytes(nonHeapUsage.getCommitted()));
        memoryInfo.setNonHeapMax(nonHeapUsage.getMax() == -1 ? "无限制" : formatBytes(nonHeapUsage.getMax()));

        // 获取物理内存信息（仅部分JVM实现）
        if (ManagementFactory.getOperatingSystemMXBean() instanceof com.sun.management.OperatingSystemMXBean) {
            com.sun.management.OperatingSystemMXBean sunOsBean =
                    (com.sun.management.OperatingSystemMXBean) ManagementFactory.getOperatingSystemMXBean();
            long physicalMemory = sunOsBean.getTotalPhysicalMemorySize();
            long freePhysicalMemory = sunOsBean.getFreePhysicalMemorySize();
            long usedPhysicalMemory = physicalMemory - freePhysicalMemory;

            memoryInfo.setPhysicalMemory(formatBytes(physicalMemory));
            memoryInfo.setFreePhysicalMemory(formatBytes(freePhysicalMemory));
            memoryInfo.setUsedPhysicalMemory(formatBytes(usedPhysicalMemory));

            // 设置原始数值字段，用于计算
            memoryInfo.setPhysicalMemoryBytes(physicalMemory);
            memoryInfo.setFreePhysicalMemoryBytes(freePhysicalMemory);
            memoryInfo.setUsedPhysicalMemoryBytes(usedPhysicalMemory);
        }

        return memoryInfo;
    }

    /**
     * 监控磁盘信息
     */
    private List<DiskInfo> monitorDisk() {
        List<DiskInfo> diskInfos = new ArrayList<>();

        File[] roots = File.listRoots();
        for (File root : roots) {
            DiskInfo diskInfo = new DiskInfo();
            diskInfo.setPath(root.getPath());
            diskInfo.setTotalSpace(formatBytes(root.getTotalSpace()));
            diskInfo.setUsedSpace(formatBytes(root.getTotalSpace() - root.getFreeSpace()));
            diskInfo.setFreeSpace(formatBytes(root.getFreeSpace()));
            diskInfo.setUsagePercentage(
                    (1 - (double) root.getFreeSpace() / root.getTotalSpace()) * 100
            );
            diskInfos.add(diskInfo);
        }

        return diskInfos;
    }

    /**
     * 监控网络信息
     */
    private List<NetworkInfo> monitorNetwork() {
        List<NetworkInfo> networkInfos = new ArrayList<>();

        try {
            Enumeration<NetworkInterface> networkInterfaces = NetworkInterface.getNetworkInterfaces();
            while (networkInterfaces.hasMoreElements()) {
                NetworkInterface networkInterface = networkInterfaces.nextElement();

                // 跳过虚拟接口和未启用的接口
                if (networkInterface.isVirtual() || !networkInterface.isUp()) {
                    continue;
                }

                NetworkInfo networkInfo = new NetworkInfo();
                networkInfo.setName(networkInterface.getName());
                networkInfo.setDisplayName(networkInterface.getDisplayName());
                networkInfo.setMtu(networkInterface.getMTU());

                // 获取MAC地址
                byte[] mac = networkInterface.getHardwareAddress();
                if (mac != null) {
                    StringBuilder macAddress = new StringBuilder();
                    for (int i = 0; i < mac.length; i++) {
                        macAddress.append(String.format("%02X%s", mac[i], (i < mac.length - 1) ? ":" : ""));
                    }
                    networkInfo.setMacAddress(macAddress.toString());
                }

                // 获取IP地址
                Enumeration<InetAddress> inetAddresses = networkInterface.getInetAddresses();
                while (inetAddresses.hasMoreElements()) {
                    InetAddress inetAddress = inetAddresses.nextElement();
                    if (!inetAddress.isLoopbackAddress()) {
                        networkInfo.setIpAddress(inetAddress.getHostAddress());
                        break; // 只取第一个非回环IP
                    }
                }

                networkInfos.add(networkInfo);
            }
        } catch (SocketException e) {
            e.printStackTrace();
        }

        return networkInfos;
    }

    /**
     * 测试服务响应耗时
     */
    private ServiceResponseInfo testServiceResponseTime() {
        ServiceResponseInfo responseInfo = new ServiceResponseInfo();

        // 模拟服务请求
        long startTime = System.nanoTime();

        try {
            // 模拟服务处理时间（随机100-500毫秒）
            TimeUnit.MILLISECONDS.sleep((long) (Math.random() * 400 + 100));
        } catch (InterruptedException e) {
            e.printStackTrace();
        }

        long endTime = System.nanoTime();
        long responseTime = TimeUnit.NANOSECONDS.toMillis(endTime - startTime);
        responseInfo.setSingleResponseTime(responseTime);

        // 测试多次请求的平均响应时间
        int testCount = 5;
        long totalResponseTime = 0;
        long[] testResponseTimes = new long[testCount];

        for (int i = 0; i < testCount; i++) {
            startTime = System.nanoTime();
            try {
                TimeUnit.MILLISECONDS.sleep((long) (Math.random() * 400 + 100));
                long singleResponseTime = TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - startTime);
                totalResponseTime += singleResponseTime;
                testResponseTimes[i] = singleResponseTime;
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }

        responseInfo.setTestResponseTimes(testResponseTimes);
        responseInfo.setAverageResponseTime(totalResponseTime / testCount);

        return responseInfo;
    }

    /**
     * 将字节数格式化为易读的单位（B, KB, MB, GB, TB）
     * @param bytes 字节数
     * @return 格式化后的字符串
     */
    private String formatBytes(long bytes) {
        if (bytes < 1024) {
            return bytes + " B";
        } else if (bytes < 1024 * 1024) {
            return String.format("%.2f KB", bytes / 1024.0);
        } else if (bytes < 1024 * 1024 * 1024) {
            return String.format("%.2f MB", bytes / (1024.0 * 1024.0));
        } else if (bytes < 1024L * 1024 * 1024 * 1024) {
            return String.format("%.2f GB", bytes / (1024.0 * 1024.0 * 1024.0));
        } else {
            return String.format("%.2f TB", bytes / (1024.0 * 1024.0 * 1024.0 * 1024.0));
        }
    }
}