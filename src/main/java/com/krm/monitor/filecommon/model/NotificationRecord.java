package com.krm.monitor.filecommon.model;

import javax.persistence.*;
import java.util.Date;

/**
 * 通知记录模型类，用于记录应用的异常通知记录
 */
@Entity
@Table(name = "sermon_notification_record")
public class NotificationRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, cascade = CascadeType.ALL)
    @JoinColumn(name = "service_id", nullable = false, referencedColumnName = "id")
    private AppService service;

    @ManyToOne(fetch = FetchType.LAZY, cascade = CascadeType.ALL)
    @JoinColumn(name = "notification_config_id", nullable = false, referencedColumnName = "id")
    private NotificationConfig notificationConfig;

    @Column(name = "notification_time", nullable = false)
    private Date notificationTime;

    @Column(name = "notification_type", length = 50, nullable = false)
    private String notificationType;

    @Column(name = "recipients", columnDefinition = "TEXT")
    private String recipients;

    @Column(name = "subject", length = 500)
    private String subject;

    @Column(name = "content", columnDefinition = "TEXT")
    private String content;

    @Column(name = "status", length = 50, nullable = false)
    private String status;

    @Column(name = "retry_count")
    private Integer retryCount;

    @Column(name = "error_message", length = 1000)
    private String errorMessage;

    public NotificationRecord() {
        this.notificationTime = new Date();
        this.retryCount = 0;
    }

    @PrePersist
    protected void onCreate() {
        if (this.notificationTime == null) {
            this.notificationTime = new Date();
        }
        if (this.retryCount == null) {
            this.retryCount = 0;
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

    public NotificationConfig getNotificationConfig() {
        return notificationConfig;
    }

    public void setNotificationConfig(NotificationConfig notificationConfig) {
        this.notificationConfig = notificationConfig;
    }

    public Date getNotificationTime() {
        return notificationTime;
    }

    public void setNotificationTime(Date notificationTime) {
        this.notificationTime = notificationTime;
    }

    public String getNotificationType() {
        return notificationType;
    }

    public void setNotificationType(String notificationType) {
        this.notificationType = notificationType;
    }

    public String getRecipients() {
        return recipients;
    }

    public void setRecipients(String recipients) {
        this.recipients = recipients;
    }

    public String getSubject() {
        return subject;
    }

    public void setSubject(String subject) {
        this.subject = subject;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Integer getRetryCount() {
        return retryCount;
    }

    public void setRetryCount(Integer retryCount) {
        this.retryCount = retryCount;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public void setErrorMessage(String errorMessage) {
        this.errorMessage = errorMessage;
    }

    @Override
    public String toString() {
        return "NotificationRecord{" +
                "id=" + id +
                ", notificationType='" + notificationType + '\'' +
                ", status='" + status + '\'' +
                ", notificationTime=" + notificationTime +
                ", retryCount=" + retryCount +
                '}';
    }
}