package com.krm.monitor.sysmonitor.model;

public class NetworkInfo {
    private String name;
    private String displayName;
    private String macAddress;
    private String ipAddress;
    private int mtu;

    // Getters and Setters
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getDisplayName() { return displayName; }
    public void setDisplayName(String displayName) { this.displayName = displayName; }
    public String getMacAddress() { return macAddress; }
    public void setMacAddress(String macAddress) { this.macAddress = macAddress; }
    public String getIpAddress() { return ipAddress; }
    public void setIpAddress(String ipAddress) { this.ipAddress = ipAddress; }
    public int getMtu() { return mtu; }
    public void setMtu(int mtu) { this.mtu = mtu; }
}
