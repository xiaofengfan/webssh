package com.krm.monitor.filecommon.init;

import com.krm.monitor.filecommon.model.ResourceMonitorConfig;
import com.krm.monitor.filecommon.service.ResourceMonitorConfigService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class AppInitializer implements ApplicationRunner {

    private static final Logger logger = LoggerFactory.getLogger(AppInitializer.class);

    @Autowired
    private ResourceMonitorConfigService resourceMonitorConfigService;

    @Value("${filemanager.system.monitor.interval:600000}")
    private long monitorInterval;

    @Override
    public void run(ApplicationArguments args) throws Exception {
        logger.info("Initializing application...");
        
        // 初始化默认的资源监测配置
        initializeDefaultResourceMonitorConfigs();
        
        logger.info("Application initialization completed");
    }

    private void initializeDefaultResourceMonitorConfigs() {
        List<ResourceMonitorConfig> existingConfigs = resourceMonitorConfigService.getAllConfigs();
        
        // 检查是否已存在配置
        if (existingConfigs != null && !existingConfigs.isEmpty()) {
            logger.info("Resource monitor configurations already exist, skipping initialization");
            return;
        }

        logger.info("Initializing default resource monitor configurations");

        // 系统资源监测配置
        ResourceMonitorConfig systemResourceConfig = new ResourceMonitorConfig();
        systemResourceConfig.setName("系统资源监测");
        systemResourceConfig.setDescription("监测系统CPU、内存、磁盘等资源使用情况");
        systemResourceConfig.setMonitorType("SYSTEM");
        systemResourceConfig.setCheckInterval(10); // 默认10分钟
        systemResourceConfig.setTimeout(30);
        systemResourceConfig.setEnabled(true);

        // 服务状态监测配置
        ResourceMonitorConfig serviceStatusConfig = new ResourceMonitorConfig();
        serviceStatusConfig.setName("服务状态监测");
        serviceStatusConfig.setDescription("监测应用服务运行状态");
        serviceStatusConfig.setMonitorType("SERVICE");
        serviceStatusConfig.setCheckInterval(10); // 默认10分钟
        serviceStatusConfig.setTimeout(60);
        serviceStatusConfig.setEnabled(true);

        // 网络连接监测配置
        ResourceMonitorConfig networkConfig = new ResourceMonitorConfig();
        networkConfig.setName("网络连接监测");
        networkConfig.setDescription("监测网络连接状态");
        networkConfig.setMonitorType("NETWORK");
        networkConfig.setCheckInterval(10); // 默认10分钟
        networkConfig.setTimeout(15);
        networkConfig.setEnabled(true);

        // 保存默认配置
        resourceMonitorConfigService.saveConfig(systemResourceConfig);
        resourceMonitorConfigService.saveConfig(serviceStatusConfig);
        resourceMonitorConfigService.saveConfig(networkConfig);

        logger.info("Default resource monitor configurations initialized successfully");
    }
}
