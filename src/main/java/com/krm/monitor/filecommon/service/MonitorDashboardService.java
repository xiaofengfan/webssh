package com.krm.monitor.filecommon.service;

import com.krm.monitor.filecommon.model.AppService;
import com.krm.monitor.filecommon.model.Server;

import java.util.List;
import java.util.Map;

public interface MonitorDashboardService {

    DashboardData getDashboardData();

    List<Server> getAllServers();

    List<AppService> getAllServices();

    List<AppService> getServicesByServerId(Long serverId);

    Map<String, Object> getStatistics();

    List<AppService> getAlertServices();

    Map<String, Object> getAlertStatistics();

    class DashboardData {
        private List<Server> servers;
        private List<AppService> services;
        private Map<String, Object> statistics;

        public DashboardData() {}

        public DashboardData(List<Server> servers, List<AppService> services, Map<String, Object> statistics) {
            this.servers = servers;
            this.services = services;
            this.statistics = statistics;
        }

        public List<Server> getServers() {
            return servers;
        }

        public void setServers(List<Server> servers) {
            this.servers = servers;
        }

        public List<AppService> getServices() {
            return services;
        }

        public void setServices(List<AppService> services) {
            this.services = services;
        }

        public Map<String, Object> getStatistics() {
            return statistics;
        }

        public void setStatistics(Map<String, Object> statistics) {
            this.statistics = statistics;
        }
    }
}
