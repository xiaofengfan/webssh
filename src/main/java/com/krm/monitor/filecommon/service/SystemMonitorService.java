package com.krm.monitor.filecommon.service;

import com.krm.monitor.filecommon.model.SystemResource;

import java.util.List;
import java.util.Map;

public interface SystemMonitorService {

    SystemResource getSystemResource();

    List<SystemResource> getSystemResourceHistory(int minutes);

    List<String> getRunningProcesses();

    String getDiskUsage();

    String getMemoryUsage();

    String getCpuUsage();

    String getNetworkConnections();

    String getSystemLoad();

    SystemResourceStatistics getSystemResourceStatistics(int minutes);

    void cleanupOldResourceData(int days);

    Map<String, Object> getCurrentMetrics();

    Map<String, Object> getJvmMetrics();

    class SystemResourceStatistics {
        private double avgCpuUsage;
        private double maxCpuUsage;
        private double minCpuUsage;
        private double avgMemoryUsage;
        private double avgDiskUsage;
        private int recordCount;

        public double getAvgCpuUsage() {
            return avgCpuUsage;
        }

        public void setAvgCpuUsage(double avgCpuUsage) {
            this.avgCpuUsage = avgCpuUsage;
        }

        public double getMaxCpuUsage() {
            return maxCpuUsage;
        }

        public void setMaxCpuUsage(double maxCpuUsage) {
            this.maxCpuUsage = maxCpuUsage;
        }

        public double getMinCpuUsage() {
            return minCpuUsage;
        }

        public void setMinCpuUsage(double minCpuUsage) {
            this.minCpuUsage = minCpuUsage;
        }

        public double getAvgMemoryUsage() {
            return avgMemoryUsage;
        }

        public void setAvgMemoryUsage(double avgMemoryUsage) {
            this.avgMemoryUsage = avgMemoryUsage;
        }

        public double getAvgDiskUsage() {
            return avgDiskUsage;
        }

        public void setAvgDiskUsage(double avgDiskUsage) {
            this.avgDiskUsage = avgDiskUsage;
        }

        public int getRecordCount() {
            return recordCount;
        }

        public void setRecordCount(int recordCount) {
            this.recordCount = recordCount;
        }
    }
}