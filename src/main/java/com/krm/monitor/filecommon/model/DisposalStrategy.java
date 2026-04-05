package com.krm.monitor.filecommon.model;

import javax.persistence.*;
import java.util.Date;

/**
 * 处置策略模型类，用于管理应用的异常处理策略
 */
@Entity
@Table(name = "sermon_disposal_strategy")
public class DisposalStrategy {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, cascade = CascadeType.ALL)
    @JoinColumn(name = "service_id", nullable = false, referencedColumnName = "id")
    private AppService service;

    @Column(name = "name", length = 100, nullable = false)
    private String name;

    @Column(name = "description", length = 500)
    private String description;

    @Column(name = "enabled", nullable = false)
    private boolean enabled = true;

    @Column(name = "auto_handling", nullable = false)
    private boolean autoHandling = true;

    @Column(name = "auto_restart", nullable = false)
    private boolean autoRestart = true;

    @Column(name = "failure_threshold")
    private Integer failureThreshold;

    @Column(name = "restart_command", columnDefinition = "TEXT")
    private String restartCommand;

    @Column(name = "restart_user", length = 100)
    private String restartUser;

    @Column(name = "restart_timeout")
    private Integer restartTimeout;

    @Column(name = "max_restart_attempts")
    private Integer maxRestartAttempts;

    @Column(name = "restart_interval")
    private Integer restartInterval;

    @Column(name = "level1_threshold")
    private Integer level1Threshold;

    @Column(name = "level1_action", length = 50)
    private String level1Action;

    @Column(name = "level2_threshold")
    private Integer level2Threshold;

    @Column(name = "level2_action", length = 50)
    private String level2Action;

    @Column(name = "level3_threshold")
    private Integer level3Threshold;

    @Column(name = "level3_action", length = 50)
    private String level3Action;

    @Column(name = "created_at")
    private Date createdAt;

    @Column(name = "updated_at")
    private Date updatedAt;

    public DisposalStrategy() {
        this.enabled = true;
        this.autoHandling = true;
        this.autoRestart = true;
        this.failureThreshold = 3;
        this.restartTimeout = 60;
        this.maxRestartAttempts = 3;
        this.restartInterval = 30;
        this.level1Threshold = 3;
        this.level2Threshold = 5;
        this.level3Threshold = 10;
    }

    @PrePersist
    protected void onCreate() {
        this.createdAt = new Date();
        this.updatedAt = new Date();
    }

    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = new Date();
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

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public boolean isAutoHandling() {
        return autoHandling;
    }

    public void setAutoHandling(boolean autoHandling) {
        this.autoHandling = autoHandling;
    }

    public boolean isAutoRestart() {
        return autoRestart;
    }

    public void setAutoRestart(boolean autoRestart) {
        this.autoRestart = autoRestart;
    }

    public Integer getFailureThreshold() {
        return failureThreshold;
    }

    public void setFailureThreshold(Integer failureThreshold) {
        this.failureThreshold = failureThreshold;
    }

    public String getRestartCommand() {
        return restartCommand;
    }

    public void setRestartCommand(String restartCommand) {
        this.restartCommand = restartCommand;
    }

    public String getRestartUser() {
        return restartUser;
    }

    public void setRestartUser(String restartUser) {
        this.restartUser = restartUser;
    }

    public Integer getRestartTimeout() {
        return restartTimeout;
    }

    public void setRestartTimeout(Integer restartTimeout) {
        this.restartTimeout = restartTimeout;
    }

    public Integer getMaxRestartAttempts() {
        return maxRestartAttempts;
    }

    public void setMaxRestartAttempts(Integer maxRestartAttempts) {
        this.maxRestartAttempts = maxRestartAttempts;
    }

    public Integer getRestartInterval() {
        return restartInterval;
    }

    public void setRestartInterval(Integer restartInterval) {
        this.restartInterval = restartInterval;
    }

    public Integer getLevel1Threshold() {
        return level1Threshold;
    }

    public void setLevel1Threshold(Integer level1Threshold) {
        this.level1Threshold = level1Threshold;
    }

    public String getLevel1Action() {
        return level1Action;
    }

    public void setLevel1Action(String level1Action) {
        this.level1Action = level1Action;
    }

    public Integer getLevel2Threshold() {
        return level2Threshold;
    }

    public void setLevel2Threshold(Integer level2Threshold) {
        this.level2Threshold = level2Threshold;
    }

    public String getLevel2Action() {
        return level2Action;
    }

    public void setLevel2Action(String level2Action) {
        this.level2Action = level2Action;
    }

    public Integer getLevel3Threshold() {
        return level3Threshold;
    }

    public void setLevel3Threshold(Integer level3Threshold) {
        this.level3Threshold = level3Threshold;
    }

    public String getLevel3Action() {
        return level3Action;
    }

    public void setLevel3Action(String level3Action) {
        this.level3Action = level3Action;
    }

    public Date getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Date createdAt) {
        this.createdAt = createdAt;
    }

    public Date getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(Date updatedAt) {
        this.updatedAt = updatedAt;
    }

    @Override
    public String toString() {
        return "DisposalStrategy{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", enabled=" + enabled +
                ", autoHandling=" + autoHandling +
                ", autoRestart=" + autoRestart +
                ", createdAt=" + createdAt +
                ", updatedAt=" + updatedAt +
                '}';
    }
}