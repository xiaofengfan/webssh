package com.krm.monitor.filecommon.model;

import javax.persistence.*;
import java.util.Date;

@Entity
@Table(name = "sermon_managed_command")
public class ManagedCommand {

    public enum CommandStatus {
        NEW("新建", "primary"),
        TESTING("测试中", "warning"),
        PUBLISHED("已发布", "success");

        private final String displayName;
        private final String badgeClass;

        CommandStatus(String displayName, String badgeClass) {
            this.displayName = displayName;
            this.badgeClass = badgeClass;
        }

        public String getDisplayName() {
            return displayName;
        }

        public String getBadgeClass() {
            return badgeClass;
        }
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "command_name", length = 100, nullable = false)
    private String commandName;

    @Column(name = "command_code", length = 100, nullable = false, unique = true)
    private String commandCode;

    @Column(name = "description", length = 500)
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", length = 50, nullable = false)
    private CommandStatus status;

    @Column(name = "command_definition", length = 2000, nullable = false)
    private String commandDefinition;

    @Column(name = "test_server_location", length = 200)
    private String testServerLocation;

    @Column(name = "publish_node_count")
    private Integer publishNodeCount;

    @Column(name = "category", length = 100)
    private String category;

    @Column(name = "file_type", length = 20)
    private String fileType;

    @Column(name = "version")
    private Integer version;

    @Column(name = "created_by", length = 100)
    private String createdBy;

    @Column(name = "created_time")
    private Date createdTime;

    @Column(name = "updated_by", length = 100)
    private String updatedBy;

    @Column(name = "updated_time")
    private Date updatedTime;

    @PrePersist
    protected void onCreate() {
        this.createdTime = new Date();
        this.updatedTime = new Date();
        if (this.status == null) {
            this.status = CommandStatus.NEW;
        }
        if (this.version == null) {
            this.version = 1;
        }
        if (this.publishNodeCount == null) {
            this.publishNodeCount = 0;
        }
    }

    @PreUpdate
    protected void onUpdate() {
        this.updatedTime = new Date();
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getCommandName() {
        return commandName;
    }

    public void setCommandName(String commandName) {
        this.commandName = commandName;
    }

    public String getCommandCode() {
        return commandCode;
    }

    public void setCommandCode(String commandCode) {
        this.commandCode = commandCode;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public CommandStatus getStatus() {
        return status;
    }

    public void setStatus(CommandStatus status) {
        this.status = status;
    }

    public String getCommandDefinition() {
        return commandDefinition;
    }

    public void setCommandDefinition(String commandDefinition) {
        this.commandDefinition = commandDefinition;
    }

    public String getTestServerLocation() {
        return testServerLocation;
    }

    public void setTestServerLocation(String testServerLocation) {
        this.testServerLocation = testServerLocation;
    }

    public Integer getPublishNodeCount() {
        return publishNodeCount;
    }

    public void setPublishNodeCount(Integer publishNodeCount) {
        this.publishNodeCount = publishNodeCount;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getFileType() {
        return fileType;
    }

    public void setFileType(String fileType) {
        this.fileType = fileType;
    }

    public Integer getVersion() {
        return version;
    }

    public void setVersion(Integer version) {
        this.version = version;
    }

    public String getCreatedBy() {
        return createdBy;
    }

    public void setCreatedBy(String createdBy) {
        this.createdBy = createdBy;
    }

    public Date getCreatedTime() {
        return createdTime;
    }

    public void setCreatedTime(Date createdTime) {
        this.createdTime = createdTime;
    }

    public String getUpdatedBy() {
        return updatedBy;
    }

    public void setUpdatedBy(String updatedBy) {
        this.updatedBy = updatedBy;
    }

    public Date getUpdatedTime() {
        return updatedTime;
    }

    public void setUpdatedTime(Date updatedTime) {
        this.updatedTime = updatedTime;
    }

    public String getStatusDisplayName() {
        return status != null ? status.getDisplayName() : "未知";
    }

    public String getStatusBadgeClass() {
        return status != null ? status.getBadgeClass() : "secondary";
    }

    @Override
    public String toString() {
        return "ManagedCommand{" +
                "id=" + id +
                ", commandName='" + commandName + '\'' +
                ", commandCode='" + commandCode + '\'' +
                ", status=" + status +
                '}';
    }
}