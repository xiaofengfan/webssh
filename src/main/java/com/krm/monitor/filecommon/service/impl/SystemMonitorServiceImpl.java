package com.krm.monitor.filecommon.service.impl;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import com.krm.monitor.filecommon.model.SystemResource;
import com.krm.monitor.filecommon.repository.SystemResourceRepository;
import com.krm.monitor.filecommon.service.CommandService;
import com.krm.monitor.filecommon.service.SystemMonitorService;

import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
public class SystemMonitorServiceImpl implements SystemMonitorService {

    private static final Logger logger = LoggerFactory.getLogger(SystemMonitorServiceImpl.class);

    @Autowired
    private CommandService commandService;

    @Autowired
    private SystemResourceRepository systemResourceRepository;

    @Value("${filemanager.system.monitor.retention.days:7}")
    private int maxHistoryDays;

    @Override
    public SystemResource getSystemResource() {
        SystemResource resource = new SystemResource();

        try {
            double cpuUsage = getCpuUsagePercentage();
            resource.setCpuUsage(cpuUsage);

            Map<String, Long> memoryInfo = getMemoryInfo();
            resource.setTotalMemory(memoryInfo.get("total"));
            resource.setUsedMemory(memoryInfo.get("used"));
            resource.setMemoryUsage(calculatePercentage(memoryInfo.get("used"), memoryInfo.get("total")));

            Map<String, Long> diskInfo = getDiskInfo();
            resource.setTotalDisk(diskInfo.get("total"));
            resource.setUsedDisk(diskInfo.get("used"));
            resource.setDiskUsage(calculatePercentage(diskInfo.get("used"), diskInfo.get("total")));

            int activeProcesses = getActiveProcessesCount();
            resource.setActiveProcesses(activeProcesses);

            resource.setTimestamp(new Date());

        } catch (Exception e) {
            logger.error("Error getting system resource information", e);
        }

        return resource;
    }

    @Override
    public Map<String, Object> getCurrentMetrics() {
        Map<String, Object> metrics = new HashMap<>();
        SystemResource resource = getSystemResource();

        metrics.put("cpuUsage", resource.getCpuUsage());
        metrics.put("memoryUsage", resource.getMemoryUsage());
        metrics.put("diskUsage", resource.getDiskUsage());
        metrics.put("totalMemory", formatBytes(resource.getTotalMemory()));
        metrics.put("usedMemory", formatBytes(resource.getUsedMemory()));
        metrics.put("totalDisk", formatBytes(resource.getTotalDisk()));
        metrics.put("usedDisk", formatBytes(resource.getUsedDisk()));
        metrics.put("activeProcesses", resource.getActiveProcesses());

        Runtime runtime = Runtime.getRuntime();
        metrics.put("jvmTotalMemory", formatBytes(runtime.totalMemory()));
        metrics.put("jvmFreeMemory", formatBytes(runtime.freeMemory()));
        metrics.put("jvmUsedMemory", formatBytes(runtime.totalMemory() - runtime.freeMemory()));
        metrics.put("jvmMaxMemory", formatBytes(runtime.maxMemory()));
        metrics.put("availableProcessors", runtime.availableProcessors());

        metrics.put("timestamp", new Date());

        return metrics;
    }

    @Override
    public Map<String, Object> getJvmMetrics() {
        Map<String, Object> jvmMetrics = new HashMap<>();

        Runtime runtime = Runtime.getRuntime();

        long totalMemory = runtime.totalMemory();
        long freeMemory = runtime.freeMemory();
        long usedMemory = totalMemory - freeMemory;
        long maxMemory = runtime.maxMemory();

        jvmMetrics.put("heapMemory", Map.of(
            "total", formatBytes(totalMemory),
            "used", formatBytes(usedMemory),
            "free", formatBytes(freeMemory),
            "max", formatBytes(maxMemory),
            "usagePercent", Math.round((double) usedMemory / maxMemory * 10000) / 100.0
        ));

        jvmMetrics.put("nonHeapMemory", Map.of(
            "total", formatBytes(totalMemory),
            "used", formatBytes(usedMemory),
            "max", formatBytes(maxMemory)
        ));

        jvmMetrics.put("memoryPools", getMemoryPoolInfo());

        jvmMetrics.put("gcInfo", getGcInfo());

        jvmMetrics.put("runtime", Map.of(
            "availableProcessors", runtime.availableProcessors(),
            "uptime", formatUptime(java.lang.management.ManagementFactory.getRuntimeMXBean().getUptime()),
            "vmName", java.lang.management.ManagementFactory.getRuntimeMXBean().getVmName(),
            "vmVersion", java.lang.management.ManagementFactory.getRuntimeMXBean().getVmVersion(),
            "javaVersion", System.getProperty("java.version")
        ));

        jvmMetrics.put("threads", getThreadInfo());

        return jvmMetrics;
    }

    private Map<String, Object> getMemoryPoolInfo() {
        Map<String, Object> poolInfo = new HashMap<>();
        try {
            java.lang.management.MemoryPoolMXBean poolBean = java.lang.management.ManagementFactory.getMemoryPoolMXBeans().stream()
                .filter(p -> "Metaspace".equals(p.getName()))
                .findFirst()
                .orElse(null);

            if (poolBean != null) {
                poolInfo.put("metaspace", Map.of(
                    "used", formatBytes(poolBean.getUsage().getUsed()),
                    "max", formatBytes(poolBean.getUsage().getMax()),
                    "committed", formatBytes(poolBean.getUsage().getCommitted())
                ));
            }
        } catch (Exception e) {
            logger.error("Error getting memory pool info", e);
        }
        return poolInfo;
    }

    private Map<String, Object> getGcInfo() {
        Map<String, Object> gcInfo = new HashMap<>();
        try {
            long totalGcCount = 0;
            long totalGcTime = 0;

            for (java.lang.management.GarbageCollectorMXBean gcBean : java.lang.management.ManagementFactory.getGarbageCollectorMXBeans()) {
                totalGcCount += gcBean.getCollectionCount();
                totalGcTime += gcBean.getCollectionTime();
                gcInfo.put(gcBean.getName(), Map.of(
                    "collectionCount", gcBean.getCollectionCount(),
                    "collectionTime", gcBean.getCollectionTime() + "ms"
                ));
            }

            gcInfo.put("total", Map.of(
                "collectionCount", totalGcCount,
                "collectionTime", totalGcTime + "ms"
            ));
        } catch (Exception e) {
            logger.error("Error getting GC info", e);
        }
        return gcInfo;
    }

    private Map<String, Object> getThreadInfo() {
        Map<String, Object> threadInfo = new HashMap<>();
        try {
            java.lang.management.ThreadMXBean threadBean = java.lang.management.ManagementFactory.getThreadMXBean();
            threadInfo.put("currentThreadCount", threadBean.getThreadCount());
            threadInfo.put("peakThreadCount", threadBean.getPeakThreadCount());
            threadInfo.put("daemonThreadCount", threadBean.getDaemonThreadCount());
            threadInfo.put("totalStartedThreadCount", threadBean.getTotalStartedThreadCount());
        } catch (Exception e) {
            logger.error("Error getting thread info", e);
        }
        return threadInfo;
    }

    private String formatBytes(long bytes) {
        if (bytes < 0) {
            return "N/A";
        }
        double kb = bytes / 1024.0;
        if (kb < 1024) {
            return String.format("%.2f KB", kb);
        }
        double mb = kb / 1024.0;
        if (mb < 1024) {
            return String.format("%.2f MB", mb);
        }
        double gb = mb / 1024.0;
        return String.format("%.2f GB", gb);
    }

    private String formatUptime(long uptime) {
        long seconds = uptime / 1000;
        long minutes = seconds / 60;
        long hours = minutes / 60;
        long days = hours / 24;

        if (days > 0) {
            return String.format("%dd %dh %dm %ds", days, hours % 24, minutes % 60, seconds % 60);
        } else if (hours > 0) {
            return String.format("%dh %dm %ds", hours, minutes % 60, seconds % 60);
        } else if (minutes > 0) {
            return String.format("%dm %ds", minutes, seconds % 60);
        } else {
            return String.format("%ds", seconds);
        }
    }

    @Override
    public List<SystemResource> getSystemResourceHistory(int minutes) {
        if (minutes <= 0) {
            return new ArrayList<>();
        }

        Calendar calendar = Calendar.getInstance();
        calendar.add(Calendar.MINUTE, -minutes);
        return systemResourceRepository.findLastMinutes(calendar.getTime());
    }

    @Override
    public List<String> getRunningProcesses() {
        List<String> processes = new ArrayList<>();

        try {
            String command = System.getProperty("os.name").toLowerCase().contains("win")
                    ? "tasklist /fo CSV /nh"
                    : "ps aux";

            String result = commandService.executeCommand(command).getOutput();
            if (result != null && !result.isEmpty()) {
                String[] lines = result.split("\n");
                for (String line : lines) {
                    if (!line.trim().isEmpty()) {
                        processes.add(line.trim());
                    }
                }
            }
        } catch (Exception e) {
            logger.error("Error getting running processes", e);
        }

        return processes;
    }

    @Override
    public String getDiskUsage() {
        try {
            String command = System.getProperty("os.name").toLowerCase().contains("win")
                    ? "wmic logicaldisk get size,freespace,caption"
                    : "df -h";

            return commandService.executeCommand(command).getOutput();
        } catch (Exception e) {
            logger.error("Error getting disk usage", e);
            return "Error: " + e.getMessage();
        }
    }

    @Override
    public String getMemoryUsage() {
        try {
            String command = System.getProperty("os.name").toLowerCase().contains("win")
                    ? "wmic OS get FreePhysicalMemory,TotalVisibleMemorySize /Value"
                    : "free -h";

            return commandService.executeCommand(command).getOutput();
        } catch (Exception e) {
            logger.error("Error getting memory usage", e);
            return "Error: " + e.getMessage();
        }
    }

    @Override
    public String getCpuUsage() {
        try {
            String command = System.getProperty("os.name").toLowerCase().contains("win")
                    ? "wmic cpu get loadpercentage /Value"
                    : "top -bn1 | head -n 5";

            return commandService.executeCommand(command).getOutput();
        } catch (Exception e) {
            logger.error("Error getting CPU usage", e);
            return "Error: " + e.getMessage();
        }
    }

    @Override
    public String getNetworkConnections() {
        try {
            String command = System.getProperty("os.name").toLowerCase().contains("win")
                    ? "netstat -ano"
                    : "netstat -tuln";

            return commandService.executeCommand(command).getOutput();
        } catch (Exception e) {
            logger.error("Error getting network connections", e);
            return "Error: " + e.getMessage();
        }
    }

    @Override
    public String getSystemLoad() {
        try {
            String command = System.getProperty("os.name").toLowerCase().contains("win")
                    ? "wmic os get SystemUpTime,NumberOfProcesses /Value"
                    : "uptime && who";

            return commandService.executeCommand(command).getOutput();
        } catch (Exception e) {
            logger.error("Error getting system load", e);
            return "Error: " + e.getMessage();
        }
    }

    @Scheduled(fixedRateString = "${filemanager.system.monitor.interval:600000}")
    private void collectSystemResource() {
        SystemResource resource = getSystemResource();

        systemResourceRepository.save(resource);

        Calendar calendar = Calendar.getInstance();
        calendar.add(Calendar.DAY_OF_MONTH, -maxHistoryDays);
        systemResourceRepository.deleteByTimestampBefore(calendar.getTime());

        logger.debug("System resource collected and saved to database: CPU={}%, Memory={}%, Disk={}%",
                resource.getCpuUsage(), resource.getMemoryUsage(), resource.getDiskUsage());
    }

    private double getCpuUsagePercentage() {
        try {
            if (System.getProperty("os.name").toLowerCase().contains("win")) {
                String result = commandService.executeCommand("wmic cpu get loadpercentage /Value").getOutput();
                Pattern pattern = Pattern.compile("LoadPercentage=(\\d+)");
                Matcher matcher = pattern.matcher(result);
                if (matcher.find()) {
                    return Double.parseDouble(matcher.group(1));
                }
            } else {
                String result = commandService.executeCommand("top -bn1 | grep 'Cpu(s)'").getOutput();
                Pattern pattern = Pattern.compile("Cpu\\(s\\):\\s+([\\d.]+)%\\s+us");
                Matcher matcher = pattern.matcher(result);
                if (matcher.find()) {
                    return Double.parseDouble(matcher.group(1));
                }
            }
        } catch (Exception e) {
            logger.error("Error getting CPU usage percentage", e);
        }
        return 0.0;
    }

    private Map<String, Long> getMemoryInfo() {
        Map<String, Long> memoryInfo = new HashMap<>();
        memoryInfo.put("total", 0L);
        memoryInfo.put("used", 0L);

        try {
            if (System.getProperty("os.name").toLowerCase().contains("win")) {
                String result = commandService.executeCommand("wmic OS get FreePhysicalMemory,TotalVisibleMemorySize /Value").getOutput();
                Pattern totalPattern = Pattern.compile("TotalVisibleMemorySize=(\\d+)");
                Pattern freePattern = Pattern.compile("FreePhysicalMemory=(\\d+)");

                Matcher totalMatcher = totalPattern.matcher(result);
                if (totalMatcher.find()) {
                    long total = Long.parseLong(totalMatcher.group(1)) * 1024;
                    memoryInfo.put("total", total);
                }

                Matcher freeMatcher = freePattern.matcher(result);
                if (freeMatcher.find()) {
                    long free = Long.parseLong(freeMatcher.group(1)) * 1024;
                    memoryInfo.put("used", memoryInfo.get("total") - free);
                }
            } else {
                String result = commandService.executeCommand("free -b").getOutput();
                Pattern pattern = Pattern.compile("Mem:\\s+(\\d+)\\s+(\\d+)\\s+");
                Matcher matcher = pattern.matcher(result);
                if (matcher.find()) {
                    long total = Long.parseLong(matcher.group(1));
                    long used = Long.parseLong(matcher.group(2));
                    memoryInfo.put("total", total);
                    memoryInfo.put("used", used);
                }
            }
        } catch (Exception e) {
            logger.error("Error getting memory information", e);
        }

        return memoryInfo;
    }

    private Map<String, Long> getDiskInfo() {
        Map<String, Long> diskInfo = new HashMap<>();
        diskInfo.put("total", 0L);
        diskInfo.put("used", 0L);

        try {
            if (System.getProperty("os.name").toLowerCase().contains("win")) {
                String result = commandService.executeCommand("wmic logicaldisk where DriveType=3 get Size,FreeSpace /Value").getOutput();
                Pattern sizePattern = Pattern.compile("Size=(\\d+)");
                Pattern freePattern = Pattern.compile("FreeSpace=(\\d+)");

                Matcher sizeMatcher = sizePattern.matcher(result);
                Matcher freeMatcher = freePattern.matcher(result);

                long totalSize = 0;
                long freeSpace = 0;

                while (sizeMatcher.find() && freeMatcher.find()) {
                    totalSize += Long.parseLong(sizeMatcher.group(1));
                    freeSpace += Long.parseLong(freeMatcher.group(1));
                }

                diskInfo.put("total", totalSize);
                diskInfo.put("used", totalSize - freeSpace);
            } else {
                String result = commandService.executeCommand("df -B1 /").getOutput();
                Pattern pattern = Pattern.compile("/dev/\\w+\\s+(\\d+)\\s+(\\d+)\\s+");
                Matcher matcher = pattern.matcher(result);
                if (matcher.find()) {
                    long total = Long.parseLong(matcher.group(1));
                    long used = Long.parseLong(matcher.group(2));
                    diskInfo.put("total", total);
                    diskInfo.put("used", used);
                }
            }
        } catch (Exception e) {
            logger.error("Error getting disk information", e);
        }

        return diskInfo;
    }

    private int getActiveProcessesCount() {
        try {
            if (System.getProperty("os.name").toLowerCase().contains("win")) {
                String result = commandService.executeCommand("tasklist /fo CSV /nh").getOutput();
                if (result != null && !result.isEmpty() && !result.startsWith("Command not allowed:")) {
                    int count = 0;
                    for (String line : result.split("\\R")) {
                        if (!line.trim().isEmpty()) {
                            count++;
                        }
                    }
                    return count;
                }
            } else {
                String result = commandService.executeCommand("ps aux").getOutput();
                if (result != null && !result.isEmpty() && !result.startsWith("Command not allowed:")) {
                    int count = 0;
                    for (String line : result.split("\\R")) {
                        if (!line.trim().isEmpty()) {
                            count++;
                        }
                    }
                    return Math.max(0, count - 1);
                }
            }
        } catch (Exception e) {
            logger.error("Error getting active processes count", e);
        }
        return 0;
    }

    private double calculatePercentage(long value, long total) {
        if (total <= 0) {
            return 0.0;
        }
        return Math.round((double) value / total * 10000) / 100.0;
    }

    @Override
    public void cleanupOldResourceData(int days) {
        Calendar calendar = Calendar.getInstance();
        calendar.add(Calendar.DAY_OF_MONTH, -days);
        systemResourceRepository.deleteByTimestampBefore(calendar.getTime());
        logger.info("Cleaned up system resource data older than {} days", days);
    }

    @Override
    public SystemResourceStatistics getSystemResourceStatistics(int minutes) {
        SystemResourceStatistics statistics = new SystemResourceStatistics();

        Calendar calendar = Calendar.getInstance();
        Date endTime = calendar.getTime();
        calendar.add(Calendar.MINUTE, -minutes);
        Date startTime = calendar.getTime();

        Double avgCpu = systemResourceRepository.findAverageCpuUsage(startTime, endTime);
        Double maxCpu = systemResourceRepository.findMaxCpuUsage(startTime, endTime);
        Double minCpu = systemResourceRepository.findMinCpuUsage(startTime, endTime);
        Double avgMemory = systemResourceRepository.findAverageMemoryUsage(startTime, endTime);
        Double avgDisk = systemResourceRepository.findAverageDiskUsage(startTime, endTime);

        statistics.setAvgCpuUsage(avgCpu != null ? avgCpu : 0);
        statistics.setMaxCpuUsage(maxCpu != null ? maxCpu : 0);
        statistics.setMinCpuUsage(minCpu != null ? minCpu : 0);
        statistics.setAvgMemoryUsage(avgMemory != null ? avgMemory : 0);
        statistics.setAvgDiskUsage(avgDisk != null ? avgDisk : 0);

        List<SystemResource> records = systemResourceRepository.findByTimestampBetween(startTime, endTime);
        statistics.setRecordCount(records.size());

        return statistics;
    }
}