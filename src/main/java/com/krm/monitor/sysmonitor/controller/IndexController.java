package com.krm.monitor.sysmonitor.controller;

import com.krm.monitor.filecommon.model.AppService;
import com.krm.monitor.filecommon.service.MonitorDashboardService;
import com.krm.monitor.sysmonitor.model.SystemMonitorData;
import com.krm.monitor.sysmonitor.service.SystemMonitorService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.List;

@Controller
public class IndexController {

    @Autowired
    private SystemMonitorService systemMonitorService;

    @Autowired
    private MonitorDashboardService dashboardService;

    @GetMapping("/index74")
    public String showMonitorCenter(Model model) {
        SystemMonitorData monitorData = systemMonitorService.getFullSystemInfo();
        model.addAttribute("monitorData", monitorData);

        addMonitorCenterData(model);

        List<AppService> alertServices = dashboardService.getAlertServices();
        model.addAttribute("alertServices", alertServices);
        model.addAttribute("alertServiceCount", alertServices.size());

        return "index74";
    }

    private void addMonitorCenterData(Model model) {
        model.addAttribute("todayParseTotal", 12589);
        model.addAttribute("parseSuccessRate", 99.7);
        model.addAttribute("parseFailures", 38);
        model.addAttribute("avgParseTime", 28);

        model.addAttribute("totalServices", 32);
        model.addAttribute("runningServices", 29);
        model.addAttribute("serviceHealth", 90.6);
        model.addAttribute("responseTimeouts", 128);
        model.addAttribute("serviceExceptions", 3);

        model.addAttribute("todayAlarms", 127);
        model.addAttribute("unhandledAlarms", 15);
        model.addAttribute("handledAlarms", 112);
        model.addAttribute("criticalAlarms", 7);

        model.addAttribute("totalServers", 24);
        model.addAttribute("avgCpuUsage", 42);
        model.addAttribute("avgMemoryUsage", 68);
        model.addAttribute("avgDiskUsage", 53);
    }
}
