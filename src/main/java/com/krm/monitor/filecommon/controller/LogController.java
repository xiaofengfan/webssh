package com.krm.monitor.filecommon.controller;

import com.krm.monitor.filecommon.model.MonitorResult;
import com.krm.monitor.filecommon.model.HandlingRecord;
import com.krm.monitor.filecommon.model.NotificationRecord;
import com.krm.monitor.filecommon.service.MonitorService;
import com.krm.monitor.filecommon.service.DisposalService;
import com.krm.monitor.filecommon.repository.MonitorResultRepository;
import com.krm.monitor.filecommon.repository.HandlingRecordRepository;
import com.krm.monitor.filecommon.repository.NotificationRecordRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.Date;
import java.util.List;

@Controller
@RequestMapping("/logs")
public class LogController {
    
    @Autowired
    private MonitorResultRepository monitorResultRepository;
    
    @Autowired
    private HandlingRecordRepository handlingRecordRepository;
    
    @Autowired
    private NotificationRecordRepository notificationRecordRepository;
    
    @Autowired
    private MonitorService monitorService;
    
    @Autowired
    private DisposalService disposalService;
    
    @GetMapping("/index")
    public String index(Model model) {
        // 默认展示最近24小时的日志
        Date yesterday = new Date(System.currentTimeMillis() - 24 * 60 * 60 * 1000);
        
        List<MonitorResult> monitorResults = monitorResultRepository.findAll();
        List<HandlingRecord> handlingRecords = handlingRecordRepository.findAll();
        List<NotificationRecord> notificationRecords = notificationRecordRepository.findAll();
        
        model.addAttribute("monitorResults", monitorResults);
        model.addAttribute("handlingRecords", handlingRecords);
        model.addAttribute("notificationRecords", notificationRecords);
        
        return "logs/index";
    }
    
    @PostMapping("/search")
    public String search(
            @RequestParam(required = false) String serviceName,
            @RequestParam(required = false) String serverName,
            @RequestParam(required = false) String logType,
            @RequestParam(required = false) Date startTime,
            @RequestParam(required = false) Date endTime,
            Model model) {
        
        // 根据搜索条件查询日志
        // 这里简化实现，实际应该根据条件构建查询
        List<MonitorResult> monitorResults = monitorResultRepository.findAll();
        List<HandlingRecord> handlingRecords = handlingRecordRepository.findAll();
        List<NotificationRecord> notificationRecords = notificationRecordRepository.findAll();
        
        model.addAttribute("monitorResults", monitorResults);
        model.addAttribute("handlingRecords", handlingRecords);
        model.addAttribute("notificationRecords", notificationRecords);
        model.addAttribute("serviceName", serviceName);
        model.addAttribute("serverName", serverName);
        model.addAttribute("logType", logType);
        model.addAttribute("startTime", startTime);
        model.addAttribute("endTime", endTime);
        
        return "logs/index";
    }
    
    @GetMapping("/monitor")
    public String monitorLogs(Model model) {
        List<MonitorResult> results = monitorResultRepository.findAll();
        model.addAttribute("results", results);
        return "logs/monitor";
    }
    
    @GetMapping("/handling")
    public String handlingLogs(Model model) {
        List<HandlingRecord> records = handlingRecordRepository.findAll();
        model.addAttribute("records", records);
        return "logs/handling";
    }
    
    @GetMapping("/notification")
    public String notificationLogs(Model model) {
        List<NotificationRecord> records = notificationRecordRepository.findAll();
        model.addAttribute("records", records);
        return "logs/notification";
    }
}