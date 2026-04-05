package com.krm.monitor.filecommon.service;

import com.jcraft.jsch.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.Vector;

@Service
public class SftpService {

    private static final Logger logger = LoggerFactory.getLogger(SftpService.class);

    public String uploadFile(Long serverId, String host, int port, String username, String password,
                            MultipartFile file, String remotePath) {
        Session session = createSession(serverId, host, port, username, password);
        if (session == null) {
            return "error:Failed to create session";
        }

        try {
            ChannelSftp sftpChannel = (ChannelSftp) session.openChannel("sftp");
            sftpChannel.connect();

            String fileName = file.getOriginalFilename();
            String remoteFilePath = remotePath.endsWith("/") ? remotePath + fileName : remotePath + "/" + fileName;

            try (InputStream inputStream = file.getInputStream()) {
                sftpChannel.put(inputStream, remoteFilePath);
            }

            sftpChannel.disconnect();
            session.disconnect();
            logger.info("File uploaded successfully: {} to {}", fileName, remoteFilePath);
            return "success:" + fileName + " uploaded to " + remoteFilePath;
        } catch (JSchException | SftpException | IOException e) {
            logger.error("Failed to upload file to {}: {}", remotePath, e.getMessage(), e);
            return "error:" + e.getMessage();
        }
    }

    public byte[] downloadFile(Long serverId, String host, int port, String username, String password, String remoteFilePath) {
        Session session = createSession(serverId, host, port, username, password);
        if (session == null) {
            return null;
        }

        try {
            ChannelSftp sftpChannel = (ChannelSftp) session.openChannel("sftp");
            sftpChannel.connect();

            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            sftpChannel.get(remoteFilePath, outputStream);
            sftpChannel.disconnect();
            session.disconnect();

            logger.info("File downloaded successfully: {}", remoteFilePath);
            return outputStream.toByteArray();
        } catch (JSchException | SftpException e) {
            logger.error("Failed to download file {}: {}", remoteFilePath, e.getMessage(), e);
            return null;
        }
    }

    @SuppressWarnings("unchecked")
    public Vector<ChannelSftp.LsEntry> listFilesRaw(Long serverId, String host, int port, String username, String password, String remotePath) throws JSchException, SftpException {
        Session session = createSession(serverId, host, port, username, password);
        if (session == null) {
            throw new JSchException("Failed to create session");
        }

        ChannelSftp sftpChannel = (ChannelSftp) session.openChannel("sftp");
        sftpChannel.connect();

        Vector<ChannelSftp.LsEntry> entries = sftpChannel.ls(remotePath);

        sftpChannel.disconnect();
        session.disconnect();

        return entries;
    }

    public String listFiles(Long serverId, String host, int port, String username, String password, String remotePath) {
        Session session = createSession(serverId, host, port, username, password);
        if (session == null) {
            return "error:Failed to create session";
        }

        try {
            ChannelSftp sftpChannel = (ChannelSftp) session.openChannel("sftp");
            sftpChannel.connect();

            Vector<ChannelSftp.LsEntry> entries = sftpChannel.ls(remotePath);
            StringBuilder result = new StringBuilder();
            for (ChannelSftp.LsEntry entry : entries) {
                String prefix = entry.getAttrs().isDir() ? "d" : "-";
                String size = String.format("%10d", entry.getAttrs().getSize());
                String filename = entry.getFilename();
                result.append(prefix).append(" ").append(size).append(" ").append(filename).append("\n");
            }

            sftpChannel.disconnect();
            session.disconnect();
            return result.toString();
        } catch (JSchException | SftpException e) {
            logger.error("Failed to list files at {}: {}", remotePath, e.getMessage(), e);
            return "error:" + e.getMessage();
        }
    }

    public String readFileContent(Long serverId, String host, int port, String username, String password, String remotePath) {
        Session session = createSession(serverId, host, port, username, password);
        if (session == null) {
            return "error:Failed to create session";
        }

        try {
            ChannelSftp sftpChannel = (ChannelSftp) session.openChannel("sftp");
            sftpChannel.connect();

            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            sftpChannel.get(remotePath, outputStream);
            sftpChannel.disconnect();
            session.disconnect();

            return outputStream.toString(StandardCharsets.UTF_8.name());
        } catch (JSchException | SftpException | UnsupportedEncodingException e) {
            logger.error("Failed to read file {}: {}", remotePath, e.getMessage(), e);
            return "error:" + e.getMessage();
        }
    }

    public String writeFileContent(Long serverId, String host, int port, String username, String password, String remotePath, String content) {
        Session session = createSession(serverId, host, port, username, password);
        if (session == null) {
            return "error:Failed to create session";
        }

        try {
            ChannelSftp sftpChannel = (ChannelSftp) session.openChannel("sftp");
            sftpChannel.connect();

            ByteArrayInputStream inputStream = new ByteArrayInputStream(content.getBytes(StandardCharsets.UTF_8));
            sftpChannel.put(inputStream, remotePath);

            sftpChannel.disconnect();
            session.disconnect();

            logger.info("File saved successfully: {}", remotePath);
            return "success:File saved";
        } catch (JSchException | SftpException e) {
            logger.error("Failed to write file {}: {}", remotePath, e.getMessage(), e);
            return "error:" + e.getMessage();
        }
    }

    public String createFile(Long serverId, String host, int port, String username, String password, String remotePath, String content) {
        Session session = createSession(serverId, host, port, username, password);
        if (session == null) {
            return "error:Failed to create session";
        }

        try {
            ChannelSftp sftpChannel = (ChannelSftp) session.openChannel("sftp");
            sftpChannel.connect();

            String fileContent = content != null ? content : "";
            ByteArrayInputStream inputStream = new ByteArrayInputStream(fileContent.getBytes(StandardCharsets.UTF_8));
            sftpChannel.put(inputStream, remotePath);

            sftpChannel.disconnect();
            session.disconnect();

            logger.info("File created successfully: {}", remotePath);
            return "success:File created";
        } catch (JSchException | SftpException e) {
            logger.error("Failed to create file {}: {}", remotePath, e.getMessage(), e);
            return "error:" + e.getMessage();
        }
    }

    public String deleteFile(Long serverId, String host, int port, String username, String password, String remoteFilePath) {
        Session session = createSession(serverId, host, port, username, password);
        if (session == null) {
            return "error:Failed to create session";
        }

        try {
            ChannelSftp sftpChannel = (ChannelSftp) session.openChannel("sftp");
            sftpChannel.connect();
            sftpChannel.rm(remoteFilePath);
            sftpChannel.disconnect();
            session.disconnect();

            logger.info("File deleted successfully: {}", remoteFilePath);
            return "success:" + remoteFilePath + " deleted";
        } catch (JSchException | SftpException e) {
            logger.error("Failed to delete file {}: {}", remoteFilePath, e.getMessage(), e);
            return "error:" + e.getMessage();
        }
    }

    public String createDirectory(Long serverId, String host, int port, String username, String password, String remotePath) {
        Session session = createSession(serverId, host, port, username, password);
        if (session == null) {
            return "error:Failed to create session";
        }

        try {
            ChannelSftp sftpChannel = (ChannelSftp) session.openChannel("sftp");
            sftpChannel.connect();
            sftpChannel.mkdir(remotePath);
            sftpChannel.disconnect();
            session.disconnect();

            logger.info("Directory created successfully: {}", remotePath);
            return "success:" + remotePath + " created";
        } catch (JSchException | SftpException e) {
            logger.error("Failed to create directory {}: {}", remotePath, e.getMessage(), e);
            return "error:" + e.getMessage();
        }
    }

    public String renameFile(Long serverId, String host, int port, String username, String password, String oldPath, String newPath) {
        Session session = createSession(serverId, host, port, username, password);
        if (session == null) {
            return "error:Failed to create session";
        }

        try {
            ChannelSftp sftpChannel = (ChannelSftp) session.openChannel("sftp");
            sftpChannel.connect();
            sftpChannel.rename(oldPath, newPath);
            sftpChannel.disconnect();
            session.disconnect();

            logger.info("File renamed from {} to {}", oldPath, newPath);
            return "success:File renamed";
        } catch (JSchException | SftpException e) {
            logger.error("Failed to rename file from {} to {}: {}", oldPath, newPath, e.getMessage(), e);
            return "error:" + e.getMessage();
        }
    }

    public String uploadFileBytes(Long serverId, String host, int port, String username, String password, String remotePath, byte[] data) {
        Session session = createSession(serverId, host, port, username, password);
        if (session == null) {
            return "error:Failed to create session";
        }

        try {
            ChannelSftp sftpChannel = (ChannelSftp) session.openChannel("sftp");
            sftpChannel.connect();

            ByteArrayInputStream inputStream = new ByteArrayInputStream(data);
            sftpChannel.put(inputStream, remotePath);

            sftpChannel.disconnect();
            session.disconnect();

            logger.info("File uploaded successfully: {}", remotePath);
            return "success:File uploaded";
        } catch (JSchException | SftpException e) {
            logger.error("Failed to upload file to {}: {}", remotePath, e.getMessage(), e);
            return "error:" + e.getMessage();
        }
    }

    private Session createSession(Long serverId, String host, int port, String username, String password) {
        try {
            JSch jsch = new JSch();
            Session session = jsch.getSession(username, host, port);
            session.setPassword(password);
            session.setConfig("StrictHostKeyChecking", "no");
            session.setConfig("PreferredAuthentications", "password");
            session.setTimeout(30000);
            session.connect(30000);
            return session;
        } catch (JSchException e) {
            logger.error("Failed to create session for {}:{}: {}", host, port, e.getMessage());
            return null;
        }
    }
}