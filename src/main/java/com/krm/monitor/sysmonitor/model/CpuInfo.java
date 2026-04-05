package com.krm.monitor.sysmonitor.model;

public class CpuInfo {
    private int processors;
    private double systemLoadAverage;

    // Getters and Setters
    public int getProcessors() {
        return processors;
    }

    public void setProcessors(int processors) {
        this.processors = processors;
    }

    public double getSystemLoadAverage() {
        return systemLoadAverage;
    }

    public void setSystemLoadAverage(double systemLoadAverage) {
        this.systemLoadAverage = systemLoadAverage;
    }
}
