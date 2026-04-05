package com.krm.monitor.filecommon.service;

import com.jcraft.jsch.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class SshService {

    private static final Logger logger = LoggerFactory.getLogger(SshService.class);

    private final Map<String, Session> sessions = new ConcurrentHashMap<>();
    private final Map<String, String> currentDirs = new ConcurrentHashMap<>();

    @Autowired
    private CommandFilterService commandFilterService;

    public String connect(Long serverId, String host, int port, String username, String password) {
        String sessionKey = serverId + "-" + host;
        logger.info("Attempting SSH connection to {}:{} for server {}, username: {}", host, port, serverId, username);

        if (sessions.containsKey(sessionKey)) {
            Session existingSession = sessions.get(sessionKey);
            if (existingSession.isConnected()) {
                logger.info("Session already exists and connected for {}", sessionKey);
                return "already_connected";
            } else {
                sessions.remove(sessionKey);
                currentDirs.remove(sessionKey);
            }
        }

        try {
            JSch jsch = new JSch();
            Session session = jsch.getSession(username, host, port);
            session.setPassword(password);
            session.setConfig("StrictHostKeyChecking", "no");
            session.setConfig("PreferredAuthentications", "password");
            session.setTimeout(30000);
            session.connect(30000);

            sessions.put(sessionKey, session);
            currentDirs.put(sessionKey, "/root");
            logger.info("SSH connected successfully to {}:{} for server {}", host, port, serverId);
            return "connected";
        } catch (JSchException e) {
            logger.error("Failed to connect to {}:{}, error: {}", host, port, e.getMessage(), e);
            return "connect_failed:" + e.getMessage();
        } catch (Exception e) {
            logger.error("Unexpected error connecting to {}:{}, error: {}", host, port, e.getMessage(), e);
            return "connect_failed:" + e.getMessage();
        }
    }

    public void disconnect(Long serverId, String host) {
        String sessionKey = serverId + "-" + host;
        Session session = sessions.remove(sessionKey);
        currentDirs.remove(sessionKey);
        if (session != null && session.isConnected()) {
            session.disconnect();
            logger.info("SSH disconnected from {} for server {}", host, serverId);
        }
    }

    public boolean isConnected(Long serverId, String host) {
        String sessionKey = serverId + "-" + host;
        Session session = sessions.get(sessionKey);
        return session != null && session.isConnected();
    }

    public String executeCommand(Long serverId, String host, String command) {
        String sessionKey = serverId + "-" + host;
        Session session = sessions.get(sessionKey);

        if (session == null || !session.isConnected()) {
            logger.warn("Session not found or not connected for {} when executing command: {}", sessionKey, command);
            return "not_connected";
        }

        if (!commandFilterService.isCommandAllowed(command)) {
            logger.warn("Command blocked by filter for {}: {}", host, command);
            return "command_blocked:" + commandFilterService.getBlockedMessage().replace("\n", " | ");
        }

        try {
            String trimmedCommand = command.trim();

            if (trimmedCommand.toLowerCase().startsWith("cd ")) {
                return handleCdCommand(sessionKey, host, trimmedCommand);
            }

            String currentDir = currentDirs.getOrDefault(sessionKey, "/root");
            String actualCommand = "cd " + escapeForBash(currentDir) + " && " + command;

            return executeSingleCommand(session, actualCommand);
        } catch (Exception e) {
            logger.error("Failed to execute command on {}: {}, error: {}", host, command, e.getMessage(), e);
            return "error:" + e.getMessage();
        }
    }

    private String handleCdCommand(String sessionKey, String host, String command) {
        try {
            String pathPart = command.substring(3).trim();
            String targetPath;

            if (pathPart.isEmpty() || pathPart.equals("~")) {
                targetPath = "/root";
            } else if (pathPart.equals("-")) {
                return "cd: OLDPWD not set";
            } else if (pathPart.startsWith("/")) {
                targetPath = pathPart;
            } else {
                String current = currentDirs.getOrDefault(sessionKey, "/root");
                targetPath = current.equals("/") ? "/" + pathPart : current + "/" + pathPart;
            }

            while (targetPath.contains("//")) {
                targetPath = targetPath.replace("//", "/");
            }
            if (targetPath.length() > 1 && targetPath.endsWith("/")) {
                targetPath = targetPath.substring(0, targetPath.length() - 1);
            }

            String checkCmd = "bash -c " + escapeForBash("[ -d " + escapeForBash(targetPath) + " ] && echo OK || echo FAIL");
            String result = executeSingleCommand(sessions.get(sessionKey), checkCmd);

            if (result.trim().equals("OK")) {
                currentDirs.put(sessionKey, targetPath);
                logger.info("Directory changed to {} for session {}", targetPath, sessionKey);
                return "";
            } else {
                return "cd: " + pathPart + ": No such file or directory";
            }
        } catch (Exception e) {
            logger.error("Error handling cd command: {}", e.getMessage(), e);
            return "cd: " + e.getMessage();
        }
    }

    private String executeSingleCommand(Session session, String wrappedCommand) throws JSchException, java.io.IOException {
        ChannelExec channel = (ChannelExec) session.openChannel("exec");
        channel.setCommand(wrappedCommand);
        channel.setInputStream(null);
        channel.setErrStream(System.err);

        InputStream in = channel.getInputStream();
        channel.connect();

        StringBuilder output = new StringBuilder();
        BufferedReader reader = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8));
        String line;
        while ((line = reader.readLine()) != null) {
            output.append(line).append("\n");
        }

        channel.disconnect();

        String result = output.toString();
        if (result.endsWith("\n")) {
            result = result.substring(0, result.length() - 1);
        }
        return result;
    }

    private String escapeForBash(String command) {
        return "'" + command.replace("'", "'\\''") + "'";
    }

    public String getSessionOutput(Long serverId, String host, String command) {
        return executeCommand(serverId, host, command);
    }

    public String getCurrentDir(Long serverId, String host) {
        String sessionKey = serverId + "-" + host;
        return currentDirs.getOrDefault(sessionKey, "/root");
    }

    public void disconnectAll() {
        for (Map.Entry<String, Session> entry : sessions.entrySet()) {
            Session session = entry.getValue();
            if (session.isConnected()) {
                session.disconnect();
            }
        }
        sessions.clear();
        currentDirs.clear();
        logger.info("All SSH sessions disconnected");
    }
}