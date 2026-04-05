package com.krm.monitor.filecommon.service;

import com.krm.monitor.filecommon.model.CommandPublishRecord;
import com.krm.monitor.filecommon.model.ManagedCommand;
import com.krm.monitor.filecommon.model.Server;

import java.util.List;
import java.util.Map;

public interface ManagedCommandService {

    List<ManagedCommand> getAllCommands();

    List<ManagedCommand> getCommandsByStatus(ManagedCommand.CommandStatus status);

    List<ManagedCommand> searchCommands(String keyword);

    ManagedCommand getCommandById(Long id);

    ManagedCommand getCommandByCode(String commandCode);

    boolean saveCommand(ManagedCommand command);

    boolean updateCommand(ManagedCommand command);

    boolean deleteCommand(Long id);

    Map<String, Object> publishCommand(Long commandId, Long serverId, String deployPath);

    boolean testCommand(Long commandId, String testServerLocation);

    boolean updateCommandStatus(Long id, ManagedCommand.CommandStatus status);

    List<CommandPublishRecord> getPublishRecords(Long commandId);

    List<Server> getAvailableServers();

    List<ManagedCommand> getCommandsByCategory(String category);

    List<String> getAllCategories();

    Map<String, Object> executeCommandOnServer(Long commandId, Long serverId);

    Map<String, Object> validateCommandDefinition(String commandDefinition);
}