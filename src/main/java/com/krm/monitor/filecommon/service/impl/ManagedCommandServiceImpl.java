package com.krm.monitor.filecommon.service.impl;

import com.krm.monitor.filecommon.model.CommandPublishRecord;
import com.krm.monitor.filecommon.model.ManagedCommand;
import com.krm.monitor.filecommon.model.Server;
import com.krm.monitor.filecommon.repository.CommandPublishRecordRepository;
import com.krm.monitor.filecommon.repository.ManagedCommandRepository;
import com.krm.monitor.filecommon.repository.ServerRepository;
import com.krm.monitor.filecommon.service.ManagedCommandService;
import com.krm.monitor.filecommon.service.ShellValidationService;
import com.krm.monitor.filecommon.service.SshService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Collections;

@Service
public class ManagedCommandServiceImpl implements ManagedCommandService {

    private static final Logger logger = LoggerFactory.getLogger(ManagedCommandServiceImpl.class);

    @Autowired
    private ManagedCommandRepository managedCommandRepository;

    @Autowired
    private CommandPublishRecordRepository commandPublishRecordRepository;

    @Autowired
    private ServerRepository serverRepository;

    @Autowired
    private SshService sshService;

    @Autowired
    private ShellValidationService shellValidationService;

    @Override
    public List<ManagedCommand> getAllCommands() {
        return managedCommandRepository.findAll();
    }

    @Override
    public List<ManagedCommand> getCommandsByStatus(ManagedCommand.CommandStatus status) {
        return managedCommandRepository.findByStatus(status);
    }

    @Override
    public List<ManagedCommand> searchCommands(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return managedCommandRepository.findAll();
        }
        return managedCommandRepository.searchCommands(keyword);
    }

    @Override
    public ManagedCommand getCommandById(Long id) {
        return managedCommandRepository.findById(id).orElse(null);
    }

    @Override
    public ManagedCommand getCommandByCode(String commandCode) {
        return managedCommandRepository.findByCommandCode(commandCode).orElse(null);
    }

    @Override
    @Transactional
    public boolean saveCommand(ManagedCommand command) {
        try {
            if (command.getStatus() == null) {
                command.setStatus(ManagedCommand.CommandStatus.NEW);
            }
            managedCommandRepository.save(command);
            logger.info("Command saved successfully: {}", command.getCommandName());
            return true;
        } catch (Exception e) {
            logger.error("Error saving command: {}", command.getCommandName(), e);
            return false;
        }
    }

    @Override
    @Transactional
    public boolean updateCommand(ManagedCommand command) {
        try {
            ManagedCommand existing = managedCommandRepository.findById(command.getId()).orElse(null);
            if (existing == null) {
                return false;
            }
            existing.setCommandName(command.getCommandName());
            existing.setCommandCode(command.getCommandCode());
            existing.setDescription(command.getDescription());
            existing.setCommandDefinition(command.getCommandDefinition());
            existing.setTestServerLocation(command.getTestServerLocation());
            existing.setCategory(command.getCategory());
            existing.setFileType(command.getFileType());
            existing.setVersion(existing.getVersion() + 1);
            managedCommandRepository.save(existing);
            logger.info("Command updated successfully: {}", command.getCommandName());
            return true;
        } catch (Exception e) {
            logger.error("Error updating command: {}", command.getCommandName(), e);
            return false;
        }
    }

    @Override
    @Transactional
    public boolean deleteCommand(Long id) {
        try {
            managedCommandRepository.deleteById(id);
            logger.info("Command deleted successfully, id: {}", id);
            return true;
        } catch (Exception e) {
            logger.error("Error deleting command: {}", id, e);
            return false;
        }
    }

    @Override
    @Transactional
    public Map<String, Object> publishCommand(Long commandId, Long serverId, String deployPath) {
        Map<String, Object> result = new HashMap<>();
        StringBuilder detailedLog = new StringBuilder();
        detailedLog.append("================== 发布详细日志 ==================\n");
        detailedLog.append("发布时间: ").append(new Date()).append("\n");

        try {
            ManagedCommand command = managedCommandRepository.findById(commandId).orElse(null);
            Server server = serverRepository.findById(serverId).orElse(null);

            if (command == null || server == null) {
                detailedLog.append("错误: 命令或服务器未找到\n");
                logger.error("Command or Server not found, commandId: {}, serverId: {}", commandId, serverId);
                result.put("success", false);
                result.put("message", "命令或服务器未找到");
                result.put("log", detailedLog.toString());
                return result;
            }

            detailedLog.append("命令ID: ").append(commandId).append("\n");
            detailedLog.append("命令名称: ").append(command.getCommandName()).append("\n");
            detailedLog.append("命令编码: ").append(command.getCommandCode()).append("\n");
            detailedLog.append("服务器ID: ").append(serverId).append("\n");
            detailedLog.append("服务器名称: ").append(server.getServerName()).append("\n");
            detailedLog.append("服务器IP: ").append(server.getIpAddress()).append("\n");
            detailedLog.append("服务器端口: ").append(server.getPort() != null ? server.getPort() : 22).append("\n");
            detailedLog.append("服务器用户名: ").append(server.getUsername()).append("\n");
            detailedLog.append("部署路径: ").append(deployPath != null ? deployPath : "未指定").append("\n");

            detailedLog.append("\n-------- 步骤1: 建立SSH连接 --------\n");
            detailedLog.append("目标: ").append(server.getIpAddress()).append(":").append(server.getPort() != null ? server.getPort() : 22).append("\n");
            detailedLog.append("用户名: ").append(server.getUsername()).append("\n");

            String sshResult = sshService.connect(
                    server.getId(),
                    server.getIpAddress(),
                    server.getPort() != null ? server.getPort() : 22,
                    server.getUsername(),
                    server.getPassword()
            );

            detailedLog.append("SSH连接返回: ").append(sshResult).append("\n");

            if (sshResult != null && sshResult.startsWith("connect_failed")) {
                detailedLog.append("错误: SSH连接失败 - ").append(sshResult).append("\n");
                logger.error("SSH connection failed to server: {}", server.getServerName());

                CommandPublishRecord record = new CommandPublishRecord();
                record.setCommand(command);
                record.setServerName(server.getServerName());
                record.setServerIp(server.getIpAddress());
                record.setDeployPath(deployPath);
                record.setPublishTime(new Date());
                record.setPublishedBy(System.getProperty("user.name"));
                record.setPublishResult("SSH连接失败: " + sshResult);
                record.setStatus("failed");
                record.setExecuteLog(detailedLog.toString());
                commandPublishRecordRepository.save(record);

                result.put("success", false);
                result.put("message", "SSH连接失败: " + sshResult);
                result.put("log", detailedLog.toString());
                return result;
            }

            detailedLog.append("SSH连接状态: ").append(sshResult).append("\n");

            detailedLog.append("\n-------- 步骤2: 在目标服务器创建部署目录 --------\n");
            String targetDir = deployPath != null && !deployPath.isEmpty() ? deployPath : "/tmp/managed-commands";
            detailedLog.append("创建目录: ").append(targetDir).append("\n");

            String mkdirResult = sshService.executeCommand(server.getId(), server.getIpAddress(), "mkdir -p " + targetDir);
            detailedLog.append("创建目录结果: ").append(mkdirResult != null ? mkdirResult : "null").append("\n");

            detailedLog.append("\n-------- 步骤3: 上传命令脚本 --------\n");
            String fileType = command.getFileType() != null ? command.getFileType() : "sh";
            String fileName = command.getCommandCode() != null ? command.getCommandCode() : "command_" + commandId;
            fileName = fileName.replaceAll("[^a-zA-Z0-9_-]", "_");
            if (!fileName.endsWith("." + fileType)) {
                fileName = fileName + "." + fileType;
            }
            String remoteFilePath = targetDir.endsWith("/") ? targetDir + fileName : targetDir + "/" + fileName;
            detailedLog.append("文件类型: ").append(fileType).append("\n");
            detailedLog.append("远程文件路径: ").append(remoteFilePath).append("\n");

            String escapedContent = command.getCommandDefinition().replace("\\", "\\\\").replace("'", "'\\''").replace("\n", "\\n").replace("\r", "");
            String writeCommand = "echo -e '" + escapedContent + "' > " + remoteFilePath + " && chmod +x " + remoteFilePath;
            detailedLog.append("写入命令长度: ").append(writeCommand.length()).append(" 字符\n");

            String writeResult = sshService.executeCommand(server.getId(), server.getIpAddress(), writeCommand);
            detailedLog.append("写入结果: ").append(writeResult != null ? writeResult : "null").append("\n");

            detailedLog.append("\n-------- 步骤4: 验证文件已上传 --------\n");
            String verifyResult = sshService.executeCommand(server.getId(), server.getIpAddress(), "ls -la " + remoteFilePath);
            detailedLog.append("文件验证: ").append(verifyResult != null ? verifyResult : "null").append("\n");

            boolean isSuccess = verifyResult != null && !verifyResult.contains("No such file") && !verifyResult.contains("error");

            detailedLog.append("\n-------- 步骤5: 保存发布记录 --------\n");
            CommandPublishRecord record = new CommandPublishRecord();
            record.setCommand(command);
            record.setServerName(server.getServerName());
            record.setServerIp(server.getIpAddress());
            record.setDeployPath(remoteFilePath);
            record.setPublishTime(new Date());
            record.setPublishedBy(System.getProperty("user.name"));
            record.setStatus(isSuccess ? "success" : "failed");
            record.setPublishResult("脚本已" + (isSuccess ? "成功" : "失败") + "部署到 " + server.getServerName());
            record.setExecuteLog(detailedLog.toString() + "\n-------- 发布完成 --------");

            commandPublishRecordRepository.save(record);
            detailedLog.append("发布记录已保存, ID: ").append(record.getId()).append("\n");

            long publishCount = commandPublishRecordRepository.countDistinctNodesByCommand(command);
            command.setPublishNodeCount((int) publishCount);
            command.setStatus(ManagedCommand.CommandStatus.PUBLISHED);
            managedCommandRepository.save(command);

            detailedLog.append("\n-------- 最终结果 --------\n");
            detailedLog.append("命令发布").append(isSuccess ? "成功" : "失败").append("！\n");
            detailedLog.append("当前发布节点数: ").append(publishCount).append("\n");

            logger.info("Command published: {} to server: {}, success: {}", command.getCommandName(), server.getServerName(), isSuccess);

            result.put("success", isSuccess);
            result.put("message", isSuccess ? "命令发布成功，脚本已部署到 " + server.getServerName() : "命令部署失败，请检查服务器连接和目录权限");
            result.put("log", detailedLog.toString());
            result.put("remoteFilePath", remoteFilePath);
            return result;
        } catch (Exception e) {
            detailedLog.append("\n-------- 错误 --------\n");
            detailedLog.append("异常类型: ").append(e.getClass().getName()).append("\n");
            detailedLog.append("错误信息: ").append(e.getMessage()).append("\n");
            detailedLog.append("详细堆栈:\n");
            for (StackTraceElement element : e.getStackTrace()) {
                detailedLog.append("  at ").append(element.toString()).append("\n");
            }
            detailedLog.append("\n-------- 发布失败 --------");

            logger.error("Error publishing command: {}\nDetailed log:\n{}", commandId, detailedLog.toString(), e);

            try {
                CommandPublishRecord errorRecord = new CommandPublishRecord();
                errorRecord.setCommand(managedCommandRepository.findById(commandId).orElse(null));
                errorRecord.setServerName(serverRepository.findById(serverId).map(Server::getServerName).orElse("Unknown"));
                errorRecord.setServerIp(serverRepository.findById(serverId).map(Server::getIpAddress).orElse("Unknown"));
                errorRecord.setDeployPath(deployPath);
                errorRecord.setPublishTime(new Date());
                errorRecord.setPublishedBy(System.getProperty("user.name"));
                errorRecord.setPublishResult("Error: " + e.getMessage());
                errorRecord.setStatus("failed");
                errorRecord.setExecuteLog(detailedLog.toString());
                commandPublishRecordRepository.save(errorRecord);
            } catch (Exception ex) {
                logger.error("Failed to save error record", ex);
            }

            result.put("success", false);
            result.put("message", "发布异常: " + e.getMessage());
            result.put("log", detailedLog.toString());
            return result;
        }
    }

    @Override
    @Transactional
    public boolean testCommand(Long commandId, String testServerLocation) {
        StringBuilder detailedLog = new StringBuilder();
        detailedLog.append("================== 测试详细日志 ==================\n");
        detailedLog.append("测试时间: ").append(new Date()).append("\n");

        try {
            ManagedCommand command = managedCommandRepository.findById(commandId).orElse(null);
            if (command == null) {
                detailedLog.append("错误: 命令未找到，ID: ").append(commandId).append("\n");
                logger.error("Command not found: {}", commandId);
                return false;
            }

            detailedLog.append("命令ID: ").append(commandId).append("\n");
            detailedLog.append("命令名称: ").append(command.getCommandName()).append("\n");
            detailedLog.append("命令编码: ").append(command.getCommandCode()).append("\n");
            detailedLog.append("测试位置: ").append(testServerLocation != null ? testServerLocation : "未指定").append("\n");

            command.setStatus(ManagedCommand.CommandStatus.TESTING);
            managedCommandRepository.save(command);
            detailedLog.append("\n命令状态已更新为: 测试中\n");

            if (testServerLocation != null && !testServerLocation.isEmpty()) {
                String[] parts = testServerLocation.split(":");
                if (parts.length >= 2) {
                    String ip = parts[0];
                    int port = Integer.parseInt(parts[1]);

                    detailedLog.append("\n-------- 开始SSH连接测试 --------\n");
                    detailedLog.append("目标服务器IP: ").append(ip).append("\n");
                    detailedLog.append("目标服务器端口: ").append(port).append("\n");

                    Server testServer = serverRepository.findByIpAddress(ip);
                    if (testServer != null) {
                        detailedLog.append("服务器名称: ").append(testServer.getServerName()).append("\n");
                        detailedLog.append("用户名: ").append(testServer.getUsername()).append("\n");

                        String sshResult = sshService.connect(
                                testServer.getId(),
                                ip,
                                port,
                                testServer.getUsername(),
                                testServer.getPassword()
                        );

                        detailedLog.append("SSH连接结果: ").append(sshResult).append("\n");

                        if (sshResult != null && !sshResult.startsWith("connect_failed")) {
                            detailedLog.append("\n-------- 执行测试命令 --------\n");
                            detailedLog.append("执行的命令:\n").append(command.getCommandDefinition()).append("\n\n");

                            String execResult = sshService.executeCommand(testServer.getId(), ip, command.getCommandDefinition());
                            detailedLog.append("命令执行结果:\n").append(execResult).append("\n");
                        } else {
                            detailedLog.append("警告: SSH连接失败，无法执行测试\n");
                        }
                    } else {
                        detailedLog.append("警告: 在服务器列表中未找到IP为 ").append(ip).append(" 的服务器\n");
                        detailedLog.append("提示: 请确保目标服务器已在服务器管理中配置\n");
                    }
                } else {
                    detailedLog.append("警告: 测试位置格式不正确，应为 IP:端口 格式\n");
                }
            } else {
                detailedLog.append("提示: 未提供测试位置，跳过远程执行测试\n");
            }

            detailedLog.append("\n-------- 测试完成 --------\n");
            detailedLog.append("测试状态: 成功启动\n");

            logger.info("Command test initiated: {}\nDetailed log:\n{}", command.getCommandName(), detailedLog.toString());
            return true;
        } catch (Exception e) {
            detailedLog.append("\n-------- 错误 --------\n");
            detailedLog.append("异常类型: ").append(e.getClass().getName()).append("\n");
            detailedLog.append("错误信息: ").append(e.getMessage()).append("\n");

            logger.error("Error testing command: {}\nDetailed log:\n{}", commandId, detailedLog.toString(), e);
            return false;
        }
    }

    @Override
    @Transactional
    public boolean updateCommandStatus(Long id, ManagedCommand.CommandStatus status) {
        try {
            ManagedCommand command = managedCommandRepository.findById(id).orElse(null);
            if (command == null) {
                return false;
            }
            command.setStatus(status);
            managedCommandRepository.save(command);
            logger.info("Command status updated: {} to {}", command.getCommandName(), status);
            return true;
        } catch (Exception e) {
            logger.error("Error updating command status: {}", id, e);
            return false;
        }
    }

    @Override
    public List<CommandPublishRecord> getPublishRecords(Long commandId) {
        ManagedCommand command = managedCommandRepository.findById(commandId).orElse(null);
        if (command == null) {
            return Collections.emptyList();
        }
        return commandPublishRecordRepository.findByCommandOrderByPublishTimeDesc(command);
    }

    @Override
    public List<Server> getAvailableServers() {
        return serverRepository.findAll();
    }

    @Override
    public List<ManagedCommand> getCommandsByCategory(String category) {
        return managedCommandRepository.findByCategory(category);
    }

    @Override
    public List<String> getAllCategories() {
        return managedCommandRepository.findAllCategories();
    }

    @Override
    public Map<String, Object> executeCommandOnServer(Long commandId, Long serverId) {
        Map<String, Object> result = new HashMap<>();
        try {
            ManagedCommand command = managedCommandRepository.findById(commandId).orElse(null);
            Server server = serverRepository.findById(serverId).orElse(null);

            if (command == null || server == null) {
                result.put("success", false);
                result.put("message", "Command or Server not found");
                return result;
            }

            String sshResult = sshService.connect(
                    server.getId(),
                    server.getIpAddress(),
                    server.getPort() != null ? server.getPort() : 22,
                    server.getUsername(),
                    server.getPassword()
            );

            if (sshResult != null && sshResult.startsWith("connect_failed")) {
                result.put("success", false);
                result.put("message", "SSH connection failed: " + sshResult);
                return result;
            }

            String execResult = sshService.executeCommand(
                    server.getId(),
                    server.getIpAddress(),
                    command.getCommandDefinition()
            );

            result.put("success", true);
            result.put("output", execResult);
            result.put("serverName", server.getServerName());
            result.put("serverIp", server.getIpAddress());
            return result;
        } catch (Exception e) {
            logger.error("Error executing command on server", e);
            result.put("success", false);
            result.put("message", e.getMessage());
            return result;
        }
    }

    @Override
    public Map<String, Object> validateCommandDefinition(String commandDefinition) {
        if (commandDefinition == null || commandDefinition.trim().isEmpty()) {
            Map<String, Object> error = new HashMap<>();
            error.put("valid", false);
            error.put("errors", Collections.singletonList("命令定义不能为空"));
            return error;
        }
        return shellValidationService.validateSyntax(commandDefinition);
    }
}