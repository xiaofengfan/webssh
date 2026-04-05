package com.krm.monitor.util;

import com.krm.monitor.filecommon.model.Server;
import com.krm.monitor.filecommon.service.ServerService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Component
public class ServerDataChecker {
    
    private static final Logger logger = LoggerFactory.getLogger(ServerDataChecker.class);
    
    @Autowired
    private ServerService serverService;
    
    @PostConstruct
    public void checkServerData() {
        logger.info("Checking server data...");
        try {
            java.util.List<Server> servers = serverService.getAllServers();
            logger.info("Found {} servers in database", servers.size());
            for (Server server : servers) {
                logger.info("Server: {} (ID: {})", server.getServerName(), server.getId());
            }
        } catch (Exception e) {
            logger.error("Error checking server data", e);
        }
    }
}