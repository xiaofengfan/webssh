package com.krm.monitor.filecommon.controller;

import com.jcraft.jsch.ChannelSftp;
import com.jcraft.jsch.JSchException;
import com.jcraft.jsch.SftpException;
import com.krm.monitor.filecommon.model.Server;
import com.krm.monitor.filecommon.service.ServerService;
import com.krm.monitor.filecommon.service.SftpService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.HashMap;
import java.util.Vector;

@Controller
@RequestMapping("/server/remote-file")
public class RemoteFileController {

    private static final Logger logger = LoggerFactory.getLogger(RemoteFileController.class);

    @Autowired
    private SftpService sftpService;

    @Autowired
    private ServerService serverService;

    @GetMapping("/{serverId}")
    public String remoteFileManager(@PathVariable Long serverId, Model model) {
        model.addAttribute("serverId", serverId);
        return "server/remote-file";
    }

    @GetMapping("/server-info")
    @ResponseBody
    public Server getServerInfo(@RequestParam Long serverId) {
        return serverService.getServerById(serverId);
    }

    @GetMapping("/list")
    @ResponseBody
    public Map<String, Object> listFiles(
            @RequestParam Long serverId,
            @RequestParam String host,
            @RequestParam int port,
            @RequestParam String username,
            @RequestParam String password,
            @RequestParam(defaultValue = "/") String path) {
        Map<String, Object> result = new HashMap<>();
        List<RemoteFileInfo> files = new ArrayList<>();

        try {
            Vector<ChannelSftp.LsEntry> entries = sftpService.listFilesRaw(serverId, host, port, username, password, path);
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm");

            for (ChannelSftp.LsEntry entry : entries) {
                String name = entry.getFilename();
                if (name.equals(".") || name.equals("..")) {
                    continue;
                }

                RemoteFileInfo info = new RemoteFileInfo();
                info.setName(name);

                String longname = entry.getLongname();
                boolean isDir = longname != null && longname.startsWith("d");
                info.setDirectory(isDir);
                info.setSize(entry.getAttrs().getSize());
                info.setPermissions(entry.getAttrs().getPermissionsString());
                info.setLastModified(sdf.format(new Date(entry.getAttrs().getMTime() * 1000)));
                info.setPath(path.endsWith("/") ? path + name : path + "/" + name);

                files.add(info);
            }
            result.put("success", true);
            result.put("files", files);
        } catch (Exception e) {
            logger.error("Failed to list files at {}: {}", path, e.getMessage(), e);
            result.put("success", false);
            result.put("message", e.getMessage());
            result.put("files", files);
        }

        return result;
    }

    @GetMapping("/read")
    @ResponseBody
    public String readFile(
            @RequestParam Long serverId,
            @RequestParam String host,
            @RequestParam int port,
            @RequestParam String username,
            @RequestParam String password,
            @RequestParam String path) {
        return sftpService.readFileContent(serverId, host, port, username, password, path);
    }

    @PostMapping("/save")
    @ResponseBody
    public String saveFile(
            @RequestParam Long serverId,
            @RequestParam String host,
            @RequestParam int port,
            @RequestParam String username,
            @RequestParam String password,
            @RequestParam String path,
            @RequestParam String content) {
        return sftpService.writeFileContent(serverId, host, port, username, password, path, content);
    }

    @PostMapping("/create")
    @ResponseBody
    public String createFile(
            @RequestParam Long serverId,
            @RequestParam String host,
            @RequestParam int port,
            @RequestParam String username,
            @RequestParam String password,
            @RequestParam String path,
            @RequestParam String name,
            @RequestParam(required = false) String content) {
        String fullPath = path.endsWith("/") ? path + name : path + "/" + name;
        return sftpService.createFile(serverId, host, port, username, password, fullPath, content);
    }

    @PostMapping("/mkdir")
    @ResponseBody
    public String createDirectory(
            @RequestParam Long serverId,
            @RequestParam String host,
            @RequestParam int port,
            @RequestParam String username,
            @RequestParam String password,
            @RequestParam String path,
            @RequestParam String name) {
        String fullPath = path.endsWith("/") ? path + name : path + "/" + name;
        return sftpService.createDirectory(serverId, host, port, username, password, fullPath);
    }

    @PostMapping("/delete")
    @ResponseBody
    public String deleteFile(
            @RequestParam Long serverId,
            @RequestParam String host,
            @RequestParam int port,
            @RequestParam String username,
            @RequestParam String password,
            @RequestParam String path) {
        return sftpService.deleteFile(serverId, host, port, username, password, path);
    }

    @PostMapping("/rename")
    @ResponseBody
    public String renameFile(
            @RequestParam Long serverId,
            @RequestParam String host,
            @RequestParam int port,
            @RequestParam String username,
            @RequestParam String password,
            @RequestParam String oldPath,
            @RequestParam String newName) {
        int lastSlash = oldPath.lastIndexOf("/");
        String parentPath = lastSlash > 0 ? oldPath.substring(0, lastSlash) : "/";
        String newPath = parentPath.endsWith("/") ? parentPath + newName : parentPath + "/" + newName;
        return sftpService.renameFile(serverId, host, port, username, password, oldPath, newPath);
    }

    @GetMapping("/download")
    public ResponseEntity<byte[]> downloadFile(
            @RequestParam Long serverId,
            @RequestParam String host,
            @RequestParam int port,
            @RequestParam String username,
            @RequestParam String password,
            @RequestParam String path,
            @RequestParam String name) {
        byte[] data = sftpService.downloadFile(serverId, host, port, username, password, path);
        if (data == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + name + "\"")
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .body(data);
    }

    @PostMapping("/upload")
    @ResponseBody
    public String uploadFile(
            @RequestParam Long serverId,
            @RequestParam String host,
            @RequestParam int port,
            @RequestParam String username,
            @RequestParam String password,
            @RequestParam String path,
            @RequestParam("file") MultipartFile file) {
        String fullPath = path.endsWith("/") ? path + file.getOriginalFilename() : path + "/" + file.getOriginalFilename();
        try {
            return sftpService.uploadFileBytes(serverId, host, port, username, password, fullPath, file.getBytes());
        } catch (IOException e) {
            logger.error("Failed to read file bytes: {}", e.getMessage(), e);
            return "error:" + e.getMessage();
        }
    }

    public static class RemoteFileInfo {
        private String name;
        private boolean directory;
        private long size;
        private String permissions;
        private String lastModified;
        private String path;

        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
        public boolean isDirectory() { return directory; }
        public void setDirectory(boolean directory) { this.directory = directory; }
        public long getSize() { return size; }
        public void setSize(long size) { this.size = size; }
        public String getPermissions() { return permissions; }
        public void setPermissions(String permissions) { this.permissions = permissions; }
        public String getLastModified() { return lastModified; }
        public void setLastModified(String lastModified) { this.lastModified = lastModified; }
        public String getPath() { return path; }
        public void setPath(String path) { this.path = path; }

        public String getFormattedSize() {
            if (directory) return "-";
            if (size < 1024) return size + " B";
            if (size < 1024 * 1024) return String.format("%.1f KB", size / 1024.0);
            if (size < 1024 * 1024 * 1024) return String.format("%.1f MB", size / (1024.0 * 1024));
            return String.format("%.1f GB", size / (1024.0 * 1024 * 1024));
        }

        public String getIconClass() {
            if (directory) return "fa-folder text-warning";
            String ext = name.contains(".") ? name.substring(name.lastIndexOf(".") + 1).toLowerCase() : "";
            switch (ext) {
                case "txt": case "md": case "log": return "fa-file-alt text-info";
                case "jpg": case "jpeg": case "png": case "gif": case "bmp": return "fa-file-image text-success";
                case "zip": case "tar": case "gz": case "rar": case "7z": return "fa-file-archive text-muted";
                case "pdf": return "fa-file-pdf text-danger";
                case "doc": case "docx": case "xls": case "xlsx": case "ppt": case "pptx": return "fa-file-word text-primary";
                case "html": case "css": case "js": case "jsp": case "php": case "py": case "java": case "c": case "cpp": case "h": case "xml": case "json": case "yaml": case "yml": return "fa-file-code text-primary";
                default: return "fa-file text-secondary";
            }
        }
    }
}