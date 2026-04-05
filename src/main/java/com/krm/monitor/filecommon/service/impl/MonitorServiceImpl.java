package com.krm.monitor.filecommon.service.impl;

import com.krm.monitor.filecommon.model.MonitorConfig;
import com.krm.monitor.filecommon.model.MonitorResult;
import com.krm.monitor.filecommon.model.AppService;
import com.krm.monitor.filecommon.model.AppNode;
import com.krm.monitor.filecommon.repository.MonitorConfigRepository;
import com.krm.monitor.filecommon.repository.MonitorResultRepository;
import com.krm.monitor.filecommon.service.MonitorService;
import com.krm.monitor.filecommon.service.AppServiceService;
import com.krm.monitor.filecommon.service.AppNodeService;
import com.krm.monitor.filecommon.service.DaemonLogService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;

@Service
public class MonitorServiceImpl implements MonitorService {

    private static final Logger logger = LoggerFactory.getLogger(MonitorServiceImpl.class);

    @Autowired
    private MonitorConfigRepository monitorConfigRepository;

    @Autowired
    private MonitorResultRepository monitorResultRepository;

    @Autowired
    private AppServiceService appServiceService;

    @Autowired
    private AppNodeService appNodeService;

    @Autowired
    private DaemonLogService daemonLogService;

    private ExecutorService executorService = Executors.newFixedThreadPool(10);

    @Override
    @Transactional
    public MonitorResult executeMonitor(MonitorConfig config) {
        return executeMonitor(config, null);
    }

    @Override
    @Transactional
    public MonitorResult executeMonitor(MonitorConfig config, AppNode node) {
        MonitorResult result = new MonitorResult();
        result.setMonitorConfig(config);
        result.setService(config.getService());
        result.setNode(node);

        long startTime = System.currentTimeMillis();

        try {
            if ("api".equals(config.getMonitorType())) {
                checkApiMonitor(config, result);
            } else if ("command".equals(config.getMonitorType())) {
                checkCommandMonitor(config, result);
            } else {
                result.setStatus("failure");
                result.setErrorMessage("Unsupported monitor type: " + config.getMonitorType());
            }
        } catch (Exception e) {
            result.setStatus("failure");
            result.setErrorMessage(e.getMessage());
            logger.error("Error executing monitor: {}", config.getName(), e);
        } finally {
            long endTime = System.currentTimeMillis();
            result.setExecutionTime((int) (endTime - startTime));
            monitorResultRepository.save(result);

            if (node != null) {
                appNodeService.updateLastCheckTime(node.getId());
            }

            String serviceName = config.getService() != null ? config.getService().getServiceName() : "Unknown";
            Long serviceId = config.getService() != null ? config.getService().getId() : null;

            String logMessage = String.format("Monitor [%s] %s check: %s, status=%s, responseTime=%dms, executionTime=%dms",
                    serviceName,
                    config.getMonitorType(),
                    config.getName(),
                    result.getStatus(),
                    result.getResponseTime() != null ? result.getResponseTime() : 0,
                    result.getExecutionTime());
            String logResult = result.getStatus();
            if (result.getErrorMessage() != null && !result.getErrorMessage().isEmpty()) {
                logResult += " - " + result.getErrorMessage();
            }

            daemonLogService.logMonitor(serviceId, serviceName, logMessage, logResult);

            if ("failure".equals(result.getStatus()) || "timeout".equals(result.getStatus())) {
                logger.warn("Monitor check failed for service: {} ({}), error: {}",
                        serviceName, config.getName(), result.getErrorMessage());
            }
        }

        return result;
    }

    @Override
    @Transactional
    public List<MonitorResult> executeAllMonitors() {
        List<MonitorResult> results = new ArrayList<>();
        List<MonitorConfig> configs = monitorConfigRepository.findByEnabled(true);

        List<Future<MonitorResult>> futures = new ArrayList<>();
        for (MonitorConfig config : configs) {
            futures.add(executorService.submit(() -> executeMonitor(config)));
        }

        for (Future<MonitorResult> future : futures) {
            try {
                results.add(future.get());
            } catch (Exception e) {
                logger.error("Error getting monitor result", e);
            }
        }

        return results;
    }

    @Override
    @Transactional
    public List<MonitorResult> executeMonitorsByService(AppService service) {
        List<MonitorResult> results = new ArrayList<>();
        List<MonitorConfig> configs = monitorConfigRepository.findByServiceIdAndEnabled(service.getId(), true);

        for (MonitorConfig config : configs) {
            results.add(executeMonitor(config));
        }

        updateServiceStatusBasedOnResults(service);
        return results;
    }

    @Override
    @Transactional
    public List<MonitorResult> executeMonitorsByServiceId(Long serviceId) {
        AppService service = appServiceService.getServiceById(serviceId);
        if (service != null) {
            return executeMonitorsByService(service);
        }
        return new ArrayList<>();
    }

    @Override
    public List<MonitorResult> getMonitorResultsByServiceId(Long serviceId, int limit) {
        return monitorResultRepository.findByServiceIdOrderByCheckTimeDesc(serviceId, PageRequest.of(0, limit));
    }

    @Override
    public List<MonitorResult> getMonitorResultsByConfigId(Long configId, int limit) {
        return monitorResultRepository.findByMonitorConfigIdOrderByCheckTimeDesc(configId, PageRequest.of(0, limit));
    }

    @Override
    @Transactional
    public MonitorResult executeMonitorById(Long configId) {
        MonitorConfig config = monitorConfigRepository.findById(configId).orElse(null);
        if (config == null) {
            throw new IllegalArgumentException("Monitor config not found: " + configId);
        }
        return executeMonitor(config);
    }

    @Override
    public boolean checkApiMonitor(MonitorConfig config, MonitorResult result) {
        try {
            URL url = new URL(config.getApiUrl());
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod(config.getApiMethod() != null ? config.getApiMethod() : "GET");
            conn.setConnectTimeout(config.getTimeout());
            conn.setReadTimeout(config.getTimeout());

            long startTime = System.currentTimeMillis();
            int responseCode = conn.getResponseCode();
            long endTime = System.currentTimeMillis();

            result.setResponseTime((int) (endTime - startTime));
            result.setActualStatusCode(responseCode);

            BufferedReader in = new BufferedReader(new InputStreamReader(conn.getInputStream()));
            String inputLine;
            StringBuilder content = new StringBuilder();
            while ((inputLine = in.readLine()) != null) {
                content.append(inputLine);
            }
            in.close();
            conn.disconnect();

            result.setActualContent(content.toString());

            if (config.getExpectedStatusCode() != null) {
                String[] expectedCodes = config.getExpectedStatusCode().split(",");
                boolean statusCodeMatch = false;
                for (String code : expectedCodes) {
                    if (String.valueOf(responseCode).equals(code.trim())) {
                        statusCodeMatch = true;
                        break;
                    }
                }
                if (!statusCodeMatch) {
                    result.setStatus("failure");
                    result.setErrorMessage("Status code mismatch: expected " + config.getExpectedStatusCode() + ", got " + responseCode);
                    return false;
                }
            }

            if (config.getExpectedContent() != null && !config.getExpectedContent().isEmpty()) {
                if (!result.getActualContent().contains(config.getExpectedContent())) {
                    result.setStatus("failure");
                    result.setErrorMessage("Content mismatch: expected to contain " + config.getExpectedContent());
                    return false;
                }
            }

            result.setStatus("success");
            return true;
        } catch (Exception e) {
            result.setStatus("timeout");
            result.setErrorMessage(e.getMessage());
            return false;
        }
    }

    @Override
    public boolean checkCommandMonitor(MonitorConfig config, MonitorResult result) {
        try {
            ProcessBuilder pb = new ProcessBuilder(config.getCheckCommand().split(" "));
            pb.redirectErrorStream(true);
            Process process = pb.start();

            long startTime = System.currentTimeMillis();
            boolean finished = process.waitFor(config.getTimeout(), TimeUnit.MILLISECONDS);
            long endTime = System.currentTimeMillis();

            result.setExecutionTime((int) (endTime - startTime));

            if (!finished) {
                process.destroy();
                result.setStatus("timeout");
                result.setErrorMessage("Command execution timed out");
                return false;
            }

            int exitCode = process.exitValue();
            result.setActualStatusCode(exitCode);

            BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()));
            String line;
            StringBuilder output = new StringBuilder();
            while ((line = reader.readLine()) != null) {
                output.append(line).append("\n");
            }
            reader.close();

            result.setActualContent(output.toString());

            if (config.getExpectedReturnCode() != null) {
                String[] expectedCodes = config.getExpectedReturnCode().split(",");
                boolean returnCodeMatch = false;
                for (String code : expectedCodes) {
                    if (String.valueOf(exitCode).equals(code.trim())) {
                        returnCodeMatch = true;
                        break;
                    }
                }
                if (!returnCodeMatch) {
                    result.setStatus("failure");
                    result.setErrorMessage("Return code mismatch: expected " + config.getExpectedReturnCode() + ", got " + exitCode);
                    return false;
                }
            }

            if (config.getExpectedOutput() != null && !config.getExpectedOutput().isEmpty()) {
                if (!result.getActualContent().contains(config.getExpectedOutput())) {
                    result.setStatus("failure");
                    result.setErrorMessage("Output mismatch: expected to contain " + config.getExpectedOutput());
                    return false;
                }
            }

            result.setStatus("success");
            return true;
        } catch (Exception e) {
            result.setStatus("failure");
            result.setErrorMessage(e.getMessage());
            return false;
        }
    }

    @Override
    @Transactional
    public void updateServiceStatusBasedOnResults(AppService service) {
        List<MonitorResult> results = monitorResultRepository.findByServiceIdOrderByCheckTimeDesc(service.getId(), PageRequest.of(0, 5));
        int failureCount = 0;

        for (MonitorResult result : results) {
            if ("failure".equals(result.getStatus()) || "timeout".equals(result.getStatus())) {
                failureCount++;
            }
        }

        if (failureCount >= 3) {
            service.setStatus("error");
        } else {
            service.setStatus("running");
        }

        appServiceService.saveService(service);
    }
}
