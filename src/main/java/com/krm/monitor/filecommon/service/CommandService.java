package com.krm.monitor.filecommon.service;

import com.krm.monitor.filecommon.model.CommandHistory;
import com.krm.monitor.filecommon.model.CommandAlias;
import com.krm.monitor.filecommon.model.CommandResult;

import java.util.List;

/**
 * 命令执行服务接口，定义命令执行相关的方法
 */
public interface CommandService {
    /**
     * 执行系统命令
     * @param command 要执行的命令
     * @return 命令执行结果
     */
    CommandResult executeCommand(String command);

    /**
     * 获取命令执行历史记录
     * @return 命令历史记录列表
     */
    List<CommandHistory> getCommandHistory();

    /**
     * 保存命令执行历史记录
     * @param command 执行的命令
     * @param result 命令执行结果
     * @return 是否保存成功
     */
    boolean saveCommandHistory(String command, String result);

    /**
     * 获取命令别名列表
     * @return 命令别名列表
     */
    List<CommandAlias> getCommandAliases();

    /**
     * 保存命令别名
     * @param name 别名名称
     * @param command 对应的完整命令
     * @return 是否保存成功
     */
    boolean saveCommandAlias(String name, String command);

    /**
     * 保存命令别名（带描述）
     * @param name 别名名称
     * @param command 对应的完整命令
     * @param description 别名描述
     * @return 是否保存成功
     */
    boolean saveCommandAlias(String name, String command, String description);

    /**
     * 删除命令别名
     * @param name 别名名称
     * @return 是否删除成功
     */
    boolean deleteCommandAlias(String name);

    /**
     * 检查命令是否允许执行
     * @param command 要检查的命令
     * @return 是否允许执行
     */
    boolean isCommandAllowed(String command);
}