package com.krm.monitor.sysmonitor.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.lang.management.ManagementFactory;
import java.lang.management.MemoryMXBean;
import java.lang.management.MemoryUsage;
import java.util.HashMap;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 统一内存监测工具类，整合JVM内存监测和物理内存监测功能
 */
public class MemoryMonitorUtil {

    private static final Logger logger = LoggerFactory.getLogger(MemoryMonitorUtil.class);

    /**
     * 获取完整内存信息
     * @return 包含JVM内存和物理内存的完整信息
     */
    public static MemoryMonitorInfo getFullMemoryInfo() {
        MemoryMonitorInfo info = new MemoryMonitorInfo();

        // 获取JVM内存信息
        info.setJvmMemoryInfo(getJvmMemoryInfo());

        // 获取物理内存信息
        info.setPhysicalMemoryInfo(getPhysicalMemoryInfo());

        return info;
    }

    /**
     * 获取JVM内存信息
     * @return JVM内存信息
     */
    public static JvmMemoryInfo getJvmMemoryInfo() {
        JvmMemoryInfo jvmMemoryInfo = new JvmMemoryInfo();
        MemoryMXBean memoryBean = ManagementFactory.getMemoryMXBean();
        Runtime runtime = Runtime.getRuntime();

        // 整体JVM内存
        long totalMemory = runtime.totalMemory();
        long maxMemory = runtime.maxMemory();
        long freeMemory = runtime.freeMemory();
        long usedMemory = totalMemory - freeMemory;
        long availableMemory = maxMemory - usedMemory;

        jvmMemoryInfo.setTotalMemory(totalMemory);
        jvmMemoryInfo.setMaxMemory(maxMemory);
        jvmMemoryInfo.setFreeMemory(freeMemory);
        jvmMemoryInfo.setUsedMemory(usedMemory);
        jvmMemoryInfo.setAvailableMemory(availableMemory);

        // 堆内存
        MemoryUsage heapUsage = memoryBean.getHeapMemoryUsage();
        jvmMemoryInfo.setHeapInit(heapUsage.getInit());
        jvmMemoryInfo.setHeapUsed(heapUsage.getUsed());
        jvmMemoryInfo.setHeapCommitted(heapUsage.getCommitted());
        jvmMemoryInfo.setHeapMax(heapUsage.getMax());

        // 非堆内存
        MemoryUsage nonHeapUsage = memoryBean.getNonHeapMemoryUsage();
        jvmMemoryInfo.setNonHeapInit(nonHeapUsage.getInit());
        jvmMemoryInfo.setNonHeapUsed(nonHeapUsage.getUsed());
        jvmMemoryInfo.setNonHeapCommitted(nonHeapUsage.getCommitted());
        jvmMemoryInfo.setNonHeapMax(nonHeapUsage.getMax());

        return jvmMemoryInfo;
    }

    /**
     * 获取物理内存信息
     * @return 物理内存信息
     */
    public static PhysicalMemoryInfo getPhysicalMemoryInfo() {
        PhysicalMemoryInfo physicalMemoryInfo = new PhysicalMemoryInfo();

        // 尝试使用JMX API获取（仅部分JVM实现支持）
        try {
            Class<?> sunOsBeanClass = Class.forName("com.sun.management.OperatingSystemMXBean");
            Object osBean = ManagementFactory.getOperatingSystemMXBean();

            if (sunOsBeanClass.isInstance(osBean)) {
                // 使用反射调用方法，避免直接依赖sun包
                java.lang.reflect.Method getTotalPhysicalMemorySize = sunOsBeanClass.getMethod("getTotalPhysicalMemorySize");
                java.lang.reflect.Method getFreePhysicalMemorySize = sunOsBeanClass.getMethod("getFreePhysicalMemorySize");

                long total = (Long) getTotalPhysicalMemorySize.invoke(osBean);
                long free = (Long) getFreePhysicalMemorySize.invoke(osBean);
                long used = total - free;

                physicalMemoryInfo.setTotalMemory(total);
                physicalMemoryInfo.setFreeMemory(free);
                physicalMemoryInfo.setUsedMemory(used);
                physicalMemoryInfo.setMemoryUsage(calculatePercentage(used, total));

                return physicalMemoryInfo;
            }
        } catch (Exception e) {
            logger.debug("Failed to get physical memory via JMX API, trying command line method", e);
        }

        // 如果JMX API不可用，使用命令行方式获取
        try {
            Map<String, Long> memoryInfo = getPhysicalMemoryInfoViaCommand();
            long total = memoryInfo.getOrDefault("total", 0L);
            long used = memoryInfo.getOrDefault("used", 0L);
            long free = total - used;

            physicalMemoryInfo.setTotalMemory(total);
            physicalMemoryInfo.setFreeMemory(free);
            physicalMemoryInfo.setUsedMemory(used);
            physicalMemoryInfo.setMemoryUsage(calculatePercentage(used, total));
        } catch (Exception e) {
            logger.error("Failed to get physical memory information", e);
        }

        return physicalMemoryInfo;
    }

    /**
     * 通过命令行获取物理内存信息
     * @return 物理内存信息（字节）
     * @throws IOException 命令执行异常
     * @throws InterruptedException 线程中断异常
     */
    private static Map<String, Long> getPhysicalMemoryInfoViaCommand() throws IOException, InterruptedException {
        Map<String, Long> memoryInfo = new HashMap<>();
        boolean isWindows = System.getProperty("os.name").toLowerCase().contains("win");

        if (isWindows) {
            // Windows系统使用wmic命令
            Process process = Runtime.getRuntime().exec("wmic OS get FreePhysicalMemory,TotalVisibleMemorySize /Value");
            process.waitFor();

            try (BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()))) {
                StringBuilder output = new StringBuilder();
                String line;
                while ((line = reader.readLine()) != null) {
                    output.append(line).append("\n");
                }

                String result = output.toString();
                Pattern totalPattern = Pattern.compile("TotalVisibleMemorySize=(\\d+)");
                Pattern freePattern = Pattern.compile("FreePhysicalMemory=(\\d+)");

                Matcher totalMatcher = totalPattern.matcher(result);
                if (totalMatcher.find()) {
                    long total = Long.parseLong(totalMatcher.group(1)) * 1024; // 转换为字节
                    memoryInfo.put("total", total);
                }

                Matcher freeMatcher = freePattern.matcher(result);
                if (freeMatcher.find()) {
                    long free = Long.parseLong(freeMatcher.group(1)) * 1024; // 转换为字节
                    long total = memoryInfo.getOrDefault("total", 0L);
                    memoryInfo.put("used", total - free);
                }
            }
        } else {
            // Linux/Unix系统使用free命令
            Process process = Runtime.getRuntime().exec(new String[]{"sh", "-c", "free -b | grep Mem:"});
            process.waitFor();

            try (BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()))) {
                String line = reader.readLine();
                if (line != null) {
                    String[] parts = line.trim().split("\\s+");
                    if (parts.length >= 3) {
                        long total = Long.parseLong(parts[1]);
                        long used = Long.parseLong(parts[2]);
                        memoryInfo.put("total", total);
                        memoryInfo.put("used", used);
                    }
                }
            }
        }

        return memoryInfo;
    }

    /**
     * 计算百分比
     * @param value 数值
     * @param total 总数
     * @return 百分比（保留两位小数）
     */
    private static double calculatePercentage(long value, long total) {
        if (total <= 0) {
            return 0.0;
        }
        return Math.round((double) value / total * 10000) / 100.0;
    }

    /**
     * 格式化字节数
     * @param bytes 字节数
     * @return 格式化后的字符串
     */
    public static String formatBytes(long bytes) {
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

    // 内部类定义
    public static class MemoryMonitorInfo {
        private JvmMemoryInfo jvmMemoryInfo;
        private PhysicalMemoryInfo physicalMemoryInfo;

        public JvmMemoryInfo getJvmMemoryInfo() {
            return jvmMemoryInfo;
        }

        public void setJvmMemoryInfo(JvmMemoryInfo jvmMemoryInfo) {
            this.jvmMemoryInfo = jvmMemoryInfo;
        }

        public PhysicalMemoryInfo getPhysicalMemoryInfo() {
            return physicalMemoryInfo;
        }

        public void setPhysicalMemoryInfo(PhysicalMemoryInfo physicalMemoryInfo) {
            this.physicalMemoryInfo = physicalMemoryInfo;
        }

        @Override
        public String toString() {
            return "MemoryMonitorInfo{" +
                    "jvmMemoryInfo=" + jvmMemoryInfo +
                    ", physicalMemoryInfo=" + physicalMemoryInfo +
                    '}';
        }
    }

    public static class JvmMemoryInfo {
        // 整体JVM内存
        private long totalMemory;
        private long maxMemory;
        private long freeMemory;
        private long usedMemory;
        private long availableMemory;

        // 堆内存
        private long heapInit;
        private long heapUsed;
        private long heapCommitted;
        private long heapMax;

        // 非堆内存
        private long nonHeapInit;
        private long nonHeapUsed;
        private long nonHeapCommitted;
        private long nonHeapMax;

        // Getters and Setters
        // ... 省略具体getter/setter方法，实际使用时需要添加

        @Override
        public String toString() {
            return "JvmMemoryInfo{" +
                    "totalMemory=" + formatBytes(totalMemory) +
                    ", maxMemory=" + formatBytes(maxMemory) +
                    ", freeMemory=" + formatBytes(freeMemory) +
                    ", usedMemory=" + formatBytes(usedMemory) +
                    ", availableMemory=" + formatBytes(availableMemory) +
                    ", heapUsed=" + formatBytes(heapUsed) +
                    ", heapMax=" + formatBytes(heapMax) +
                    ", nonHeapUsed=" + formatBytes(nonHeapUsed) +
                    '}';
        }


        public long getTotalMemory() {
            return totalMemory;
        }

        public void setTotalMemory(long totalMemory) {
            this.totalMemory = totalMemory;
        }

        public long getMaxMemory() {
            return maxMemory;
        }

        public void setMaxMemory(long maxMemory) {
            this.maxMemory = maxMemory;
        }

        public long getFreeMemory() {
            return freeMemory;
        }

        public void setFreeMemory(long freeMemory) {
            this.freeMemory = freeMemory;
        }

        public long getUsedMemory() {
            return usedMemory;
        }

        public void setUsedMemory(long usedMemory) {
            this.usedMemory = usedMemory;
        }

        public long getAvailableMemory() {
            return availableMemory;
        }

        public void setAvailableMemory(long availableMemory) {
            this.availableMemory = availableMemory;
        }

        public long getHeapInit() {
            return heapInit;
        }

        public void setHeapInit(long heapInit) {
            this.heapInit = heapInit;
        }

        public long getHeapUsed() {
            return heapUsed;
        }

        public void setHeapUsed(long heapUsed) {
            this.heapUsed = heapUsed;
        }

        public long getHeapCommitted() {
            return heapCommitted;
        }

        public void setHeapCommitted(long heapCommitted) {
            this.heapCommitted = heapCommitted;
        }

        public long getHeapMax() {
            return heapMax;
        }

        public void setHeapMax(long heapMax) {
            this.heapMax = heapMax;
        }

        public long getNonHeapInit() {
            return nonHeapInit;
        }

        public void setNonHeapInit(long nonHeapInit) {
            this.nonHeapInit = nonHeapInit;
        }

        public long getNonHeapUsed() {
            return nonHeapUsed;
        }

        public void setNonHeapUsed(long nonHeapUsed) {
            this.nonHeapUsed = nonHeapUsed;
        }

        public long getNonHeapCommitted() {
            return nonHeapCommitted;
        }

        public void setNonHeapCommitted(long nonHeapCommitted) {
            this.nonHeapCommitted = nonHeapCommitted;
        }

        public long getNonHeapMax() {
            return nonHeapMax;
        }

        public void setNonHeapMax(long nonHeapMax) {
            this.nonHeapMax = nonHeapMax;
        }
    }

    public static class PhysicalMemoryInfo {
        private long totalMemory;
        private long freeMemory;
        private long usedMemory;
        private double memoryUsage;

        // Getters and Setters
        // ... 省略具体getter/setter方法，实际使用时需要添加

        @Override
        public String toString() {
            return "PhysicalMemoryInfo{" +
                    "totalMemory=" + formatBytes(totalMemory) +
                    ", freeMemory=" + formatBytes(freeMemory) +
                    ", usedMemory=" + formatBytes(usedMemory) +
                    ", memoryUsage=" + memoryUsage + "%" +
                    '}';
        }

        public long getTotalMemory() {
            return totalMemory;
        }

        public void setTotalMemory(long totalMemory) {
            this.totalMemory = totalMemory;
        }

        public long getFreeMemory() {
            return freeMemory;
        }

        public void setFreeMemory(long freeMemory) {
            this.freeMemory = freeMemory;
        }

        public long getUsedMemory() {
            return usedMemory;
        }

        public void setUsedMemory(long usedMemory) {
            this.usedMemory = usedMemory;
        }

        public double getMemoryUsage() {
            return memoryUsage;
        }

        public void setMemoryUsage(double memoryUsage) {
            this.memoryUsage = memoryUsage;
        }
    }


    /**
     * 主方法，用于测试和演示内存监测功能
     * @param args 命令行参数
     */
    public static void main(String[] args) {
        System.out.println("=== 内存监测工具测试 ===");
        System.out.println();

        // 获取完整内存信息
        MemoryMonitorInfo memoryInfo = MemoryMonitorUtil.getFullMemoryInfo();

        // 输出JVM内存信息
        System.out.println("--- JVM内存信息 ---");
        JvmMemoryInfo jvmInfo = memoryInfo.getJvmMemoryInfo();
        System.out.println("总内存: " + formatBytes(jvmInfo.getTotalMemory()));
        System.out.println("最大内存: " + formatBytes(jvmInfo.getMaxMemory()));
        System.out.println("已用内存: " + formatBytes(jvmInfo.getUsedMemory()));
        System.out.println("空闲内存: " + formatBytes(jvmInfo.getFreeMemory()));
        System.out.println("可用内存: " + formatBytes(jvmInfo.getAvailableMemory()));
        System.out.println("堆内存已用: " + formatBytes(jvmInfo.getHeapUsed()));
        System.out.println("堆内存最大: " + formatBytes(jvmInfo.getHeapMax()));
        System.out.println("非堆内存已用: " + formatBytes(jvmInfo.getNonHeapUsed()));
        System.out.println();

        // 输出物理内存信息
        System.out.println("--- 物理内存信息 ---");
        PhysicalMemoryInfo physicalInfo = memoryInfo.getPhysicalMemoryInfo();
        System.out.println("总物理内存: " + formatBytes(physicalInfo.getTotalMemory()));
        System.out.println("已用物理内存: " + formatBytes(physicalInfo.getUsedMemory()));
        System.out.println("空闲物理内存: " + formatBytes(physicalInfo.getFreeMemory()));
        System.out.println("物理内存使用率: " + physicalInfo.getMemoryUsage() + "%");
        System.out.println();

        // 输出完整内存信息
        System.out.println("--- 完整内存信息 ---");
        System.out.println(memoryInfo);

        System.out.println();
        System.out.println("=== 测试完成 ===");
    }

}
