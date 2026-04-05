package com.krm.monitor.dbmanager.model;

import javax.persistence.*;
import java.util.Date;

@Entity
@Table(name = "db_query_history")
public class QueryHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "datasource_id")
    private Long datasourceId;

    @Column(name = "datasource_name", length = 100)
    private String datasourceName;

    @Column(name = "sql_query", length = 5000)
    private String sqlQuery;

    @Column(name = "query_type", length = 20)
    private String queryType;

    @Column(name = "execution_time_ms")
    private Long executionTimeMs;

    @Column(name = "affected_rows")
    private Integer affectedRows;

    @Column(name = "result_status", length = 20)
    private String resultStatus;

    @Column(name = "error_message", length = 1000)
    private String errorMessage;

    @Column(name = "execute_user", length = 100)
    private String executeUser;

    @Column(name = "execute_time")
    private Date executeTime;

    @Column(name = "client_ip", length = 50)
    private String clientIp;

    public QueryHistory() {
        this.executeTime = new Date();
        this.resultStatus = "success";
    }

    @PrePersist
    protected void onCreate() {
        if (this.executeTime == null) {
            this.executeTime = new Date();
        }
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getDatasourceId() {
        return datasourceId;
    }

    public void setDatasourceId(Long datasourceId) {
        this.datasourceId = datasourceId;
    }

    public String getDatasourceName() {
        return datasourceName;
    }

    public void setDatasourceName(String datasourceName) {
        this.datasourceName = datasourceName;
    }

    public String getSqlQuery() {
        return sqlQuery;
    }

    public void setSqlQuery(String sqlQuery) {
        this.sqlQuery = sqlQuery;
    }

    public String getQueryType() {
        return queryType;
    }

    public void setQueryType(String queryType) {
        this.queryType = queryType;
    }

    public Long getExecutionTimeMs() {
        return executionTimeMs;
    }

    public void setExecutionTimeMs(Long executionTimeMs) {
        this.executionTimeMs = executionTimeMs;
    }

    public Integer getAffectedRows() {
        return affectedRows;
    }

    public void setAffectedRows(Integer affectedRows) {
        this.affectedRows = affectedRows;
    }

    public String getResultStatus() {
        return resultStatus;
    }

    public void setResultStatus(String resultStatus) {
        this.resultStatus = resultStatus;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public void setErrorMessage(String errorMessage) {
        this.errorMessage = errorMessage;
    }

    public String getExecuteUser() {
        return executeUser;
    }

    public void setExecuteUser(String executeUser) {
        this.executeUser = executeUser;
    }

    public Date getExecuteTime() {
        return executeTime;
    }

    public void setExecuteTime(Date executeTime) {
        this.executeTime = executeTime;
    }

    public String getClientIp() {
        return clientIp;
    }

    public void setClientIp(String clientIp) {
        this.clientIp = clientIp;
    }
}