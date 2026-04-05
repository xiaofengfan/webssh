package com.krm.monitor.filecommon.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;
import java.util.regex.Pattern;

@Service
public class CommandFilterService {

    private static final Logger logger = LoggerFactory.getLogger(CommandFilterService.class);

    private static final Set<String> DANGEROUS_COMMANDS = new HashSet<>(Arrays.asList(
        "shutdown",
        "halt",
        "poweroff",
        "reboot",
        "init",
        "systemctl poweroff",
        "systemctl reboot",
        "systemctl halt",
        "telinit",
        "wall",
        "wall '",
        "wall\"",
        "broadcast",
        "pkill -9",
        "kill -9",
        "mkfs",
        "dd if=",
        ":(){:|:&};:",
        "rm -rf /",
        "rm -rf /var",
        "rm -rf /usr",
        "rm -rf /etc",
        ">/dev/sda",
        "dd if=/dev/zero of=/dev/sda",
        "mv / /dev/null",
        "chmod -R 000 /",
        "chown -R",
        "fdisk",
        "parted",
        "yum remove",
        "apt remove",
        "apt-get remove",
        "dpkg -r",
        "rpm -e",
        "service --stop-all",
        "stop apache2",
        "stop nginx",
        "stop mysql",
        "stop postgresql",
        "ctrl+alt+del"
    ));

    private static final Set<String> DANGEROUS_PATTERNS = new HashSet<>(Arrays.asList(
        ".*shutdown.*",
        ".*halt.*poweroff.*",
        ".*reboot.*",
        ".*init 0.*",
        ".*init 6.*",
        ".*telinit 0.*",
        ".*telinit 6.*",
        ".*wall.*broadcast.*",
        ".*>.*/dev/sd[a-z].*",
        ".*dd if=.*of=/dev/sd[a-z].*",
        ".*rm -rf /etc.*",
        ".*rm -rf /var.*",
        ".*rm -rf /usr.*",
        ".*mkfs\\..*",
        ".*fdisk.*",
        ".*parted.*",
        ".*:\\(\\)::&};:.*"
    ));

    @Value("${command.filter.enabled:true}")
    private boolean filterEnabled;

    @Value("${command.filter.allow.sudo:true}")
    private boolean allowSudo;

    public boolean isCommandAllowed(String command) {
        if (!filterEnabled) {
            return true;
        }

        if (command == null || command.trim().isEmpty()) {
            return false;
        }

        String lowerCommand = command.toLowerCase().trim();

        if (DANGEROUS_COMMANDS.stream().anyMatch(cmd -> lowerCommand.contains(cmd))) {
            logger.warn("Blocked dangerous command: {}", command);
            return false;
        }

        for (String pattern : DANGEROUS_PATTERNS) {
            if (Pattern.matches(pattern, lowerCommand)) {
                logger.warn("Blocked dangerous command pattern: {}", command);
                return false;
            }
        }

        if (!allowSudo) {
            if (lowerCommand.contains("sudo") && isDangerousSudoCommand(command)) {
                logger.warn("Blocked dangerous sudo command: {}", command);
                return false;
            }
        }

        return true;
    }

    private boolean isDangerousSudoCommand(String command) {
        String lower = command.toLowerCase();
        return lower.contains("shutdown") ||
               lower.contains("reboot") ||
               lower.contains("halt") ||
               lower.contains("poweroff") ||
               lower.contains("mount") ||
               lower.contains("umount") ||
               lower.contains("fdisk") ||
               lower.contains("mkfs") ||
               lower.contains("dd ");
    }

    public String getBlockedMessage() {
        return "危险命令已禁止执行！\n不允许执行关机、重启、格式化等危险操作。\n如需执行系统管理操作，请联系管理员。";
    }

    public Set<String> getDangerousCommands() {
        return DANGEROUS_COMMANDS;
    }
}
