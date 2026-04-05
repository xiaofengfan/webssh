package com.krm.monitor.filecommon.service.impl;

import com.krm.monitor.filecommon.model.AppService;
import com.krm.monitor.filecommon.model.Server;
import com.krm.monitor.filecommon.model.MonitorResult;
import com.krm.monitor.filecommon.service.AppServiceService;
import com.krm.monitor.filecommon.service.MonitorDashboardService;
import com.krm.monitor.filecommon.service.ServerService;
import com.krm.monitor.filecommon.repository.MonitorResultRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class MonitorDashboardServiceImpl implements MonitorDashboardService {

    private static final Logger logger = LoggerFactory.getLogger(MonitorDashboardServiceImpl.class);

    @Autowired
    private ServerService serverService;

    @Autowired
    private AppServiceService appServiceService;

    @Autowired
    private MonitorResultRepository monitorResultRepository;

    @Override
    public DashboardData getDashboardData() {
        List<Server> servers = getAllServers();
        List<AppService> services = getAllServices();
        Map<String, Object> statistics = getStatistics();

        return new DashboardData(servers, services, statistics);
    }

    @Override
    public List<Server> getAllServers() {
        return serverService.getAllServers();
    }

    @Override
    public List<AppService> getAllServices() {
        return appServiceService.getAllServices();
    }

    @Override
    public List<AppService> getServicesByServerId(Long serverId) {
        return appServiceService.getServicesByServerId(serverId);
    }

    @Override
    public Map<String, Object> getStatistics() {
        Map<String, Object> stats = new HashMap<>();

        List<Server> servers = getAllServers();
        List<AppService> services = getAllServices();

        long totalServers = servers.size();
        long onlineServers = servers.stream().filter(s -> "online".equals(s.getStatus())).count();
        long offlineServers = servers.stream().filter(s -> "offline".equals(s.getStatus())).count();
        long maintenanceServers = servers.stream().filter(s -> "maintenance".equals(s.getStatus())).count();

        long totalServices = services.size();
        long runningServices = services.stream().filter(s -> "running".equals(s.getStatus())).count();
        long stoppedServices = services.stream().filter(s -> "stopped".equals(s.getStatus())).count();
        long errorServices = services.stream().filter(s -> "error".equals(s.getStatus())).count();

        stats.put("totalServers", totalServers);
        stats.put("onlineServers", onlineServers);
        stats.put("offlineServers", offlineServers);
        stats.put("maintenanceServers", maintenanceServers);

        stats.put("totalServices", totalServices);
        stats.put("runningServices", runningServices);
        stats.put("stoppedServices", stoppedServices);
        stats.put("errorServices", errorServices);

        Calendar calendar = Calendar.getInstance();
        calendar.add(Calendar.MINUTE, -30);
        Date thirtyMinutesAgo = calendar.getTime();

        List<MonitorResult> failedResults = monitorResultRepository.findByCheckTimeAfter(thirtyMinutesAgo);
        long failedChecks = failedResults.stream()
                .filter(r -> "failure".equals(r.getStatus()) || "timeout".equals(r.getStatus()))
                .count();
        long totalChecks = failedResults.size();

        stats.put("totalMonitorChecks", totalChecks);
        stats.put("failedMonitorChecks", failedChecks);
        stats.put("alertServices", errorServices);

        List<AppService> alertServices = services.stream()
                .filter(s -> "error".equals(s.getStatus()))
                .collect(Collectors.toList());
        stats.put("alertServicesList", alertServices);

        logger.info("Dashboard statistics: servers={}/{}, services={}/{}, failedChecks={}/{}, alertServices={}",
                onlineServers, totalServers, runningServices, totalServices, failedChecks, totalChecks, errorServices);

        return stats;
    }

    public List<AppService> getAlertServices() {
        List<AppService> services = getAllServices();
        return services.stream()
                .filter(s -> "error".equals(s.getStatus()))
                .collect(Collectors.toList());
    }

    public Map<String, Object> getAlertStatistics() {
        Map<String, Object> stats = new HashMap<>();

        Calendar calendar = Calendar.getInstance();
        calendar.add(Calendar.MINUTE, -30);
        Date thirtyMinutesAgo = calendar.getTime();

        List<MonitorResult> recentResults = monitorResultRepository.findByCheckTimeAfter(thirtyMinutesAgo);

        long failureCount = recentResults.stream()
                .filter(r -> "failure".equals(r.getStatus()))
                .count();
        long timeoutCount = recentResults.stream()
                .filter(r -> "timeout".equals(r.getStatus()))
                .count();
        long successCount = recentResults.stream()
                .filter(r -> "success".equals(r.getStatus()))
                .count();

        stats.put("failureCount", failureCount);
        stats.put("timeoutCount", timeoutCount);
        stats.put("successCount", successCount);
        stats.put("totalChecks", recentResults.size());

        List<AppService> alertServices = getAlertServices();
        stats.put("alertServiceCount", alertServices.size());
        stats.put("alertServices", alertServices);

        return stats;
    }
}
