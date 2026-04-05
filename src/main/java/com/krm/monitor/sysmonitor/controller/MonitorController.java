package com.krm.monitor.sysmonitor.controller;

import com.krm.monitor.sysmonitor.model.SystemMonitorData;
import com.krm.monitor.sysmonitor.service.SystemMonitorService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class MonitorController {

    @Autowired
    private SystemMonitorService systemMonitorService;

    @GetMapping("/monitor")
    public String showMonitorPage(Model model) {
        // 获取完整的监控数据
        SystemMonitorData monitorData = systemMonitorService.getFullSystemInfo();
        model.addAttribute("monitorData", monitorData);
        return "monitor";
    }
}