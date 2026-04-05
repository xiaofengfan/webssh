package com.krm.monitor.filecommon.model;

import javax.persistence.*;
import java.util.Date;

/**
 * 处理记录模型类，用于记录应用的异常处理记录
 */
@Entity
@Table(name = "sermon_handling_record")
public class HandlingRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, cascade = CascadeType.ALL)
    @JoinColumn(name = "service_id", nullable = false, referencedColumnName = "id")
    private AppService service;

    @ManyToOne(fetch = FetchType.LAZY, cascade = CascadeType.ALL)
    @JoinColumn(name = "node_id", referencedColumnName = "id")
    private AppNode node;

    @ManyToOne(fetch = FetchType.LAZY, cascade = CascadeType.ALL)
    @JoinColumn(name = "strategy_id", nullable = false, referencedColumnName = "id")
    private DisposalStrategy strategy;

    @Column(name = "handling_time", nullable = false)
    private Date handlingTime;

    @Column(name = "action_type", length = 50, nullable = false)
    private String actionType;

    @Column(name = "action_details", columnDefinition = "TEXT")
    private String actionDetails;

    @Column(name = "status", length = 50, nullable = false)
    private String status;

    @Column(name = "execution_time")
    private Integer executionTime;

    @Column(name = "error_message", length = 1000)
    private String errorMessage;

    @Column(name = "operator", length = 100)
    private String operator;

    public HandlingRecord() {
        this.handlingTime = new Date();
    }

    @PrePersist
    protected void onCreate() {
        if (this.handlingTime == null) {
            this.handlingTime = new Date();
        }
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public AppService getService() {
        return service;
    }

    public void setService(AppService service) {
        this.service = service;
    }

    public AppNode getNode() {
        return node;
    }

    public void setNode(AppNode node) {
        this.node = node;
    }

    public DisposalStrategy getStrategy() {
        return strategy;
    }

    public void setStrategy(DisposalStrategy strategy) {
        this.strategy = strategy;
    }

    public Date getHandlingTime() {
        return handlingTime;
    }

    public void setHandlingTime(Date handlingTime) {
        this.handlingTime = handlingTime;
    }

    public String getActionType() {
        return actionType;
    }

    public void setActionType(String actionType) {
        this.actionType = actionType;
    }

    public String getActionDetails() {
        return actionDetails;
    }

    public void setActionDetails(String actionDetails) {
        this.actionDetails = actionDetails;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Integer getExecutionTime() {
        return executionTime;
    }

    public void setExecutionTime(Integer executionTime) {
        this.executionTime = executionTime;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public void setErrorMessage(String errorMessage) {
        this.errorMessage = errorMessage;
    }

    public String getOperator() {
        return operator;
    }

    public void setOperator(String operator) {
        this.operator = operator;
    }

    @Override
    public String toString() {
        return "HandlingRecord{" +
                "id=" + id +
                ", actionType='" + actionType + '\'' +
                ", status='" + status + '\'' +
                ", handlingTime=" + handlingTime +
                ", operator='" + operator + '\'' +
                '}';
    }
}