package com.krm.monitor.dbmanager.controller;

import com.krm.monitor.dbmanager.model.DataSource;
import com.krm.monitor.dbmanager.model.QueryHistory;
import com.krm.monitor.dbmanager.service.DataSourceService;
import com.krm.monitor.dbmanager.service.DynamicDbService;
import com.krm.monitor.dbmanager.service.QueryHistoryService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/dbmanager")
public class DbManagerController {

    private static final Logger logger = LoggerFactory.getLogger(DbManagerController.class);

    @Autowired
    private DataSourceService dataSourceService;

    @Autowired
    private QueryHistoryService queryHistoryService;

    @GetMapping("/index")
    public String index(Model model) {
        List<DataSource> dataSources = dataSourceService.getActiveDataSources();
        model.addAttribute("dataSources", dataSources);
        return "dbmanager/index";
    }

    @GetMapping("/datasource/list")
    @ResponseBody
    public List<DataSource> listDataSources() {
        return dataSourceService.getAllDataSources();
    }

    @GetMapping("/datasource/active")
    @ResponseBody
    public List<DataSource> listActiveDataSources() {
        return dataSourceService.getActiveDataSources();
    }

    @GetMapping("/datasource/{id}")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> getDataSource(@PathVariable Long id) {
        Map<String, Object> result = new HashMap<>();
        return dataSourceService.getDataSourceById(id)
                .map(ds -> {
                    result.put("success", true);
                    result.put("data", ds);
                    return ResponseEntity.ok(result);
                })
                .orElseGet(() -> {
                    result.put("success", false);
                    result.put("message", "DataSource not found");
                    return ResponseEntity.status(HttpStatus.NOT_FOUND).body(result);
                });
    }

    @PostMapping("/datasource/save")
    @ResponseBody
    public Map<String, Object> saveDataSource(@RequestBody DataSource dataSource) {
        Map<String, Object> result = new HashMap<>();
        try {
            if (dataSource.getId() == null && dataSourceService.existsByDatasourceCode(dataSource.getDatasourceCode())) {
                result.put("success", false);
                result.put("message", "数据源编码已存在");
                return result;
            }
            DataSource saved = dataSourceService.saveDataSource(dataSource);
            result.put("success", true);
            result.put("data", saved);
            result.put("message", "保存成功");
        } catch (Exception e) {
            logger.error("Failed to save datasource", e);
            result.put("success", false);
            result.put("message", "保存失败: " + e.getMessage());
        }
        return result;
    }

    @PostMapping("/datasource/delete/{id}")
    @ResponseBody
    public Map<String, Object> deleteDataSource(@PathVariable Long id) {
        Map<String, Object> result = new HashMap<>();
        try {
            if (dataSourceService.deleteDataSource(id)) {
                result.put("success", true);
                result.put("message", "删除成功");
            } else {
                result.put("success", false);
                result.put("message", "数据源不存在");
            }
        } catch (Exception e) {
            logger.error("Failed to delete datasource", e);
            result.put("success", false);
            result.put("message", "删除失败: " + e.getMessage());
        }
        return result;
    }

    @PostMapping("/datasource/test")
    @ResponseBody
    public Map<String, Object> testConnection(@RequestBody DataSource dataSource) {
        Map<String, Object> result = new HashMap<>();
        try {
            boolean success = dataSourceService.testDataSourceConnection(dataSource);
            result.put("success", success);
            result.put("message", success ? "连接成功" : "连接失败");
        } catch (Exception e) {
            logger.error("Connection test failed", e);
            result.put("success", false);
            result.put("message", "连接失败: " + e.getMessage());
        }
        return result;
    }

    @GetMapping("/databases")
    @ResponseBody
    public Map<String, Object> getDatabases(@RequestParam Long datasourceId) {
        Map<String, Object> result = new HashMap<>();
        try {
            List<String> databases = dataSourceService.getDatabases(datasourceId);
            result.put("success", true);
            result.put("data", databases);
        } catch (Exception e) {
            logger.error("Failed to get databases", e);
            result.put("success", false);
            result.put("message", "获取数据库列表失败: " + e.getMessage());
        }
        return result;
    }

    @GetMapping("/tables")
    @ResponseBody
    public Map<String, Object> getTables(@RequestParam Long datasourceId, @RequestParam String database) {
        Map<String, Object> result = new HashMap<>();
        try {
            List<String> tables = dataSourceService.getTables(datasourceId, database);
            result.put("success", true);
            result.put("data", tables);
        } catch (Exception e) {
            logger.error("Failed to get tables", e);
            result.put("success", false);
            result.put("message", "获取表列表失败: " + e.getMessage());
        }
        return result;
    }

    @GetMapping("/columns")
    @ResponseBody
    public Map<String, Object> getColumns(@RequestParam Long datasourceId,
                                           @RequestParam String database,
                                           @RequestParam String tableName) {
        Map<String, Object> result = new HashMap<>();
        try {
            List<DynamicDbService.ColumnInfo> columns = dataSourceService.getColumns(datasourceId, database, tableName);
            result.put("success", true);
            result.put("data", columns);
        } catch (Exception e) {
            logger.error("Failed to get columns", e);
            result.put("success", false);
            result.put("message", "获取列信息失败: " + e.getMessage());
        }
        return result;
    }

    @PostMapping("/query")
    @ResponseBody
    public Map<String, Object> executeQuery(@RequestBody Map<String, Object> request,
                                             HttpServletRequest httpRequest,
                                             Authentication authentication) {
        Map<String, Object> result = new HashMap<>();
        Long datasourceId = Long.valueOf(request.get("datasourceId").toString());
        String sql = request.get("sql").toString();
        int page = request.containsKey("page") ? Integer.parseInt(request.get("page").toString()) : 0;
        int pageSize = request.containsKey("pageSize") ? Integer.parseInt(request.get("pageSize").toString()) : 100;

        try {
            DynamicDbService.QueryResult queryResult = dataSourceService.executeQuery(datasourceId, sql, page, pageSize);

            QueryHistory history = new QueryHistory();
            history.setDatasourceId(datasourceId);
            history.setDatasourceName(dataSourceService.getDataSourceById(datasourceId)
                    .map(DataSource::getDatasourceName).orElse("Unknown"));
            history.setSqlQuery(sql);
            history.setQueryType(sql.trim().toLowerCase().startsWith("select") ? "SELECT" : "UPDATE");
            history.setExecutionTimeMs(queryResult.getExecutionTimeMs());
            history.setAffectedRows(queryResult.getAffectedRows());
            history.setResultStatus(queryResult.isSuccess() ? "success" : "error");
            history.setErrorMessage(queryResult.getErrorMessage());
            history.setExecuteUser(authentication != null ? authentication.getName() : "unknown");
            history.setClientIp(getClientIp(httpRequest));
            queryHistoryService.saveQueryHistory(history);

            result.put("success", true);
            result.put("data", queryResult);
        } catch (Exception e) {
            logger.error("Query execution failed", e);
            result.put("success", false);
            result.put("message", "查询执行失败: " + e.getMessage());
        }
        return result;
    }

    @GetMapping("/history")
    @ResponseBody
    public Map<String, Object> getHistory(@RequestParam(required = false) Long datasourceId,
                                           @RequestParam(defaultValue = "0") int page,
                                           @RequestParam(defaultValue = "20") int size) {
        Map<String, Object> result = new HashMap<>();
        try {
            Page<QueryHistory> historyPage;
            if (datasourceId != null) {
                historyPage = queryHistoryService.getHistoryByDatasource(datasourceId, page, size);
            } else {
                historyPage = queryHistoryService.getAllHistory(page, size);
            }
            result.put("success", true);
            result.put("data", historyPage.getContent());
            result.put("total", historyPage.getTotalElements());
            result.put("pages", historyPage.getTotalPages());
        } catch (Exception e) {
            logger.error("Failed to get history", e);
            result.put("success", false);
            result.put("message", "获取历史记录失败: " + e.getMessage());
        }
        return result;
    }

    private String getClientIp(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("X-Real-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        return ip;
    }
}