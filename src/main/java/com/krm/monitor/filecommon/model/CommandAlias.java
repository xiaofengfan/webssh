package com.krm.monitor.filecommon.model;

import javax.persistence.*;
import java.util.Date;

/**
 * 命令别名模型类，用于存储用户定义的命令别名
 */
@Entity
@Table(name = "sermon_command_alias")
public class CommandAlias {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(length = 100, nullable = false)
    private String name;
    @Column(length = 2000, nullable = false)
    private String command;
    @Column(length = 500)
    private String description;
    @Column(name = "created_time")
    private Date createdTime;
    @Column(length = 100)
    private String username;

    public CommandAlias() {
        this.createdTime = new Date();
    }

    public CommandAlias(String name, String command) {
        this.name = name;
        this.command = command;
        this.createdTime = new Date();
    }

    public CommandAlias(String name, String command, String description) {
        this.name = name;
        this.command = command;
        this.description = description;
        this.createdTime = new Date();
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getCommand() {
        return command;
    }

    public void setCommand(String command) {
        this.command = command;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Date getCreatedTime() {
        return createdTime;
    }

    public void setCreatedTime(Date createdTime) {
        this.createdTime = createdTime;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getFormattedCreatedTime() {
        if (createdTime == null) {
            return "";
        }
        return java.text.DateFormat.getDateTimeInstance(java.text.DateFormat.MEDIUM, java.text.DateFormat.MEDIUM)
                .format(createdTime);
    }

    @Override
    public String toString() {
        return "CommandAlias{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", command='" + command + '\'' +
                ", description='" + description + '\'' +
                ", createdTime=" + createdTime +
                ", username='" + username + '\'' +
                '}';
    }
}
