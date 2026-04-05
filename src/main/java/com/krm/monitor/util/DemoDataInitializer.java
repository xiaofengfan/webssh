package com.krm.monitor.util;

import com.krm.monitor.filecommon.model.AppService;
import com.krm.monitor.filecommon.model.MonitorConfig;
import com.krm.monitor.filecommon.model.Server;
import com.krm.monitor.filecommon.repository.AppServiceRepository;
import com.krm.monitor.filecommon.repository.MonitorConfigRepository;
import com.krm.monitor.filecommon.repository.ServerRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.Date;

@Component
public class DemoDataInitializer implements CommandLineRunner {

    private static final Logger logger = LoggerFactory.getLogger(DemoDataInitializer.class);

    @Autowired
    private ServerRepository serverRepository;

    @Autowired
    private AppServiceRepository appServiceRepository;

    @Autowired
    private MonitorConfigRepository monitorConfigRepository;

    @Override
    public void run(String... args) throws Exception {
        logger.info("开始初始化数据...");

        if (appServiceRepository.count() == 0) {
            createServicesForExistingServers();
        }

        if (monitorConfigRepository.count() == 0) {
            initializeMonitorConfigs();
        }

        logger.info("数据初始化完成！");
    }

    private void createServicesForExistingServers() {
        logger.info("为现有服务器创建服务配置...");

        for (Server server : serverRepository.findAll()) {
            if (appServiceRepository.findByServerId(server.getId()).isEmpty()) {
                createDefaultServiceForServer(server);
            }
        }

        logger.info("服务配置数据创建完成，共创建 {} 个服务配置", appServiceRepository.count());
    }

    private void createDefaultServiceForServer(Server server) {
        AppService service = new AppService();
        service.setServiceName(server.getServerName() + " - 默认服务");
        service.setServiceCode("SRV-" + server.getServerCode() + "-001");
        service.setVersion("1.0.0");
        service.setDeployPath("/opt/" + server.getServerCode().toLowerCase());
        service.setWorkDir("/opt/" + server.getServerCode().toLowerCase());
        service.setOwner(server.getOwner() != null ? server.getOwner() : "系统管理员");
        service.setContactInfo(server.getContactInfo() != null ? server.getContactInfo() : "admin@company.com");
        service.setDescription("由 " + server.getServerName() + " 托管的默认服务");
        service.setServerId(server.getId());
        service.setCategory(server.getCategory());
        service.setStatus("stopped");
        service.setCpuThreshold(85.0);
        service.setMemoryThreshold(80.0);
        service.setDiskThreshold(90.0);
        service.setHealthCheckInterval(60);
        service.setHealthCheckUrl("");
        service.setHealthCheckTimeout(5000);
        service.setEnableAlert(true);
        service.setAlertLevel("medium");
        service.setAlertRecipients("admin@company.com");
        service.setEnableLogCollection(true);
        service.setLogPaths("/var/log/" + server.getServerCode().toLowerCase() + "/app.log");
        service.setAutoRestart(false);
        service.setCommandType("standard");
        service.setStartCommand("systemctl start " + server.getServerCode().toLowerCase());
        service.setStopCommand("systemctl stop " + server.getServerCode().toLowerCase());
        service.setRestartCommand("systemctl restart " + server.getServerCode().toLowerCase());
        service.setCheckCommand("systemctl status " + server.getServerCode().toLowerCase());
        service.setStartupTimeout(120);
        service.setStopTimeout(60);
        service.setMaxRetries(3);
        service.setRetryInterval(30);
        service.setCommandDescription("服务启停管理命令");
        service.setSortOrder(1);
        service.setCreateTime(new Date());
        service.setUpdateTime(new Date());
        service.setLockVersion(1);
        service.setConfigVersion("v1");
        appServiceRepository.save(service);

        logger.info("为服务器 {} 创建了默认服务配置", server.getServerName());
    }

    private void initializeMonitorConfigs() {
        logger.info("初始化监测配置...");

        for (AppService service : appServiceRepository.findAll()) {
            createMonitorConfigsForService(service);
        }

        logger.info("监测配置初始化完成，共创建 {} 个监测配置", monitorConfigRepository.count());
    }

    private void createMonitorConfigsForService(AppService service) {
        // 先获取持久化状态的服务对象
        AppService persistentService = appServiceRepository.findById(service.getId()).orElse(service);
        
        MonitorConfig apiConfig = new MonitorConfig();
        apiConfig.setService(persistentService);
        apiConfig.setMonitorType("api");
        apiConfig.setName(persistentService.getServiceName() + " - API监测");
        apiConfig.setDescription("API健康检查监测");
        apiConfig.setEnabled(true);
        apiConfig.setCheckInterval(60);
        apiConfig.setTimeout(30000);
        apiConfig.setApiUrl(persistentService.getHealthCheckUrl() != null && !persistentService.getHealthCheckUrl().isEmpty()
                ? persistentService.getHealthCheckUrl() : "http://localhost:8080/actuator/health");
        apiConfig.setApiMethod("GET");
        apiConfig.setExpectedStatusCode("200");
        apiConfig.setConsecutiveFailuresThreshold(3);
        apiConfig.setCreatedAt(new Date());
        apiConfig.setUpdatedAt(new Date());
        monitorConfigRepository.save(apiConfig);

        MonitorConfig commandConfig = new MonitorConfig();
        commandConfig.setService(persistentService);
        commandConfig.setMonitorType("command");
        commandConfig.setName(persistentService.getServiceName() + " - 命令监测");
        commandConfig.setDescription("服务状态命令监测");
        commandConfig.setEnabled(true);
        commandConfig.setCheckInterval(120);
        commandConfig.setTimeout(30000);
        commandConfig.setCheckCommand(persistentService.getCheckCommand() != null && !persistentService.getCheckCommand().isEmpty()
                ? persistentService.getCheckCommand() : "echo 'OK'");
        commandConfig.setExpectedReturnCode("0");
        commandConfig.setConsecutiveFailuresThreshold(3);
        commandConfig.setCreatedAt(new Date());
        commandConfig.setUpdatedAt(new Date());
        monitorConfigRepository.save(commandConfig);

        logger.info("为服务 {} 创建了监测配置", persistentService.getServiceName());
    }
}
