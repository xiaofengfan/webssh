package com.krm.monitor.filecommon.controller;

import com.krm.monitor.filecommon.model.Server;
import com.krm.monitor.filecommon.model.AppService;
import com.krm.monitor.filecommon.service.ServerService;
import com.krm.monitor.filecommon.service.AppServiceService;
import com.krm.monitor.filecommon.service.SshService;
import com.krm.monitor.filecommon.service.SftpService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/server")
public class ServerController {
    
    private static final Logger logger = LoggerFactory.getLogger(ServerController.class);
    
    @Autowired
    private ServerService serverService;
    
    @Autowired
    private AppServiceService appServiceService;
    
    @Autowired
    private SshService sshService;
    
    @Autowired
    private SftpService sftpService;
    
    @GetMapping("/list")
    public String listServers(Model model) {
        logger.info("Listing all servers");
        List<Server> servers = serverService.getAllServers();
        List<String> categories = serverService.getAllCategories();
        model.addAttribute("servers", servers);
        model.addAttribute("categories", categories);
        return "server/list";
    }
    
    @GetMapping("/add")
    public String showAddForm(Model model) {
        logger.info("Showing add server form");
        model.addAttribute("server", new Server());
        model.addAttribute("categories", serverService.getAllCategories());
        return "server/form";
    }
    
    @GetMapping("/edit/{id}")
    public String showEditForm(@PathVariable Long id, Model model) {
        logger.info("Showing edit server form for id: {}", id);
        Server server = serverService.getServerById(id);
        if (server == null) {
            return "redirect:/server/list";
        }
        model.addAttribute("server", server);
        model.addAttribute("categories", serverService.getAllCategories());
        return "server/form";
    }
    
    @PostMapping("/save")
    @ResponseBody
    public Map<String, Object> saveServer(@RequestBody Server server) {
        Map<String, Object> result = new HashMap<>();
        try {
            serverService.saveServer(server);
            result.put("success", true);
            result.put("message", "服务器保存成功");
        } catch (Exception e) {
            logger.error("Error saving server", e);
            result.put("success", false);
            result.put("message", "保存失败: " + e.getMessage());
        }
        return result;
    }
    
    @PostMapping("/delete/{id}")
    @ResponseBody
    public Map<String, Object> deleteServer(@PathVariable Long id) {
        Map<String, Object> result = new HashMap<>();
        try {
            boolean deleted = serverService.deleteServer(id);
            if (deleted) {
                result.put("success", true);
                result.put("message", "服务器删除成功");
            } else {
                result.put("success", false);
                result.put("message", "服务器不存在");
            }
        } catch (Exception e) {
            logger.error("Error deleting server", e);
            result.put("success", false);
            result.put("message", "删除失败: " + e.getMessage());
        }
        return result;
    }
    
    @GetMapping("/api/all")
    @ResponseBody
    public List<Server> getAllServersApi() {
        return serverService.getAllServers();
    }
    
    @GetMapping("/api/categories")
    @ResponseBody
    public List<String> getCategoriesApi() {
        return serverService.getAllCategories();
    }
    
    @GetMapping("/api/search")
    @ResponseBody
    public List<Server> searchServersApi(@RequestParam String keyword) {
        return serverService.searchServers(keyword);
    }
    
    @GetMapping("/detail/{id}")
    public String viewServerDetails(@PathVariable Long id, Model model) {
        logger.info("Viewing server details for id: {}", id);
        Server server = serverService.getServerById(id);
        if (server == null) {
            return "redirect:/server/list";
        }
        List<AppService> applications = appServiceService.getServicesByServerId(id);
        model.addAttribute("server", server);
        model.addAttribute("applications", applications);
        return "server/detail";
    }
    
    @PostMapping("/api/{id}/status")
    @ResponseBody
    public Map<String, Object> updateServerStatus(@PathVariable Long id, @RequestBody Map<String, String> request) {
        Map<String, Object> result = new HashMap<>();
        try {
            String status = request.get("status");
            Server server = serverService.updateServerStatus(id, status);
            if (server != null) {
                result.put("success", true);
                result.put("server", server);
            } else {
                result.put("success", false);
                result.put("message", "服务器不存在");
            }
        } catch (Exception e) {
            logger.error("Error updating server status", e);
            result.put("success", false);
            result.put("message", "更新失败: " + e.getMessage());
        }
        return result;
    }
    
    @GetMapping("/terminal/{id}")
    public String openTerminal(@PathVariable Long id, Model model) {
        logger.info("Opening terminal for server id: {}", id);
        Server server = serverService.getServerById(id);
        if (server == null) {
            return "redirect:/server/list";
        }
        model.addAttribute("server", server);
        return "server/terminal";
    }
    
    @PostMapping("/ssh/connect")
    @ResponseBody
    public Map<String, Object> sshConnect(@RequestBody Map<String, Object> request) {
        Map<String, Object> result = new HashMap<>();
        try {
            Long serverId = Long.valueOf(request.get("serverId").toString());
            String host = request.get("host").toString();
            int port = Integer.parseInt(request.get("port").toString());
            String username = request.get("username").toString();
            String password = request.get("password").toString();

            String connectResult = sshService.connect(serverId, host, port, username, password);

            if (connectResult != null && connectResult.startsWith("connect_failed")) {
                result.put("success", false);
                String errorMsg = connectResult.replace("connect_failed:", "");
                result.put("message", "连接失败: " + errorMsg + "，请检查主机地址、端口、用户名或密码");
            } else {
                result.put("success", true);
                result.put("message", connectResult);
            }
            result.put("serverId", serverId);
            result.put("host", host);
        } catch (Exception e) {
            logger.error("SSH connect error", e);
            result.put("success", false);
            result.put("message", "连接失败: " + e.getMessage() + "，请检查连接信息");
        }
        return result;
    }
    
    @PostMapping("/ssh/disconnect")
    @ResponseBody
    public Map<String, Object> sshDisconnect(@RequestBody Map<String, Object> request) {
        Map<String, Object> result = new HashMap<>();
        try {
            Long serverId = Long.valueOf(request.get("serverId").toString());
            String host = request.get("host").toString();
            
            sshService.disconnect(serverId, host);
            result.put("success", true);
            result.put("message", "已断开连接");
        } catch (Exception e) {
            logger.error("SSH disconnect error", e);
            result.put("success", false);
            result.put("message", "断开连接失败: " + e.getMessage());
        }
        return result;
    }
    
    @PostMapping("/ssh/execute")
    @ResponseBody
    public Map<String, Object> sshExecute(@RequestBody Map<String, Object> request) {
        Map<String, Object> result = new HashMap<>();
        try {
            Long serverId = Long.valueOf(request.get("serverId").toString());
            String host = request.get("host").toString();
            String command = request.get("command").toString();
            
            String output = sshService.executeCommand(serverId, host, command);
            result.put("success", true);
            result.put("output", output);
        } catch (Exception e) {
            logger.error("SSH execute error", e);
            result.put("success", false);
            result.put("output", "执行命令失败: " + e.getMessage());
        }
        return result;
    }
    
    @GetMapping("/ssh/status")
    @ResponseBody
    public Map<String, Object> sshStatus(@RequestParam Long serverId, @RequestParam String host) {
        Map<String, Object> result = new HashMap<>();
        try {
            boolean connected = sshService.isConnected(serverId, host);
            result.put("success", true);
            result.put("connected", connected);
            if (connected) {
                result.put("currentDir", sshService.getCurrentDir(serverId, host));
            }
        } catch (Exception e) {
            logger.error("SSH status check error", e);
            result.put("success", false);
            result.put("message", e.getMessage());
        }
        return result;
    }
    
    @PostMapping("/sftp/upload")
    @ResponseBody
    public Map<String, Object> sftpUpload(
            @RequestParam Long serverId,
            @RequestParam String host,
            @RequestParam Integer port,
            @RequestParam String username,
            @RequestParam String password,
            @RequestParam("file") MultipartFile file,
            @RequestParam String remotePath) {
        Map<String, Object> result = new HashMap<>();
        try {
            String uploadResult = sftpService.uploadFile(serverId, host, port, username, password, file, remotePath);
            if (uploadResult.startsWith("success:")) {
                result.put("success", true);
                result.put("message", uploadResult);
            } else {
                result.put("success", false);
                result.put("message", uploadResult);
            }
        } catch (Exception e) {
            logger.error("SFTP upload error", e);
            result.put("success", false);
            result.put("message", "上传失败: " + e.getMessage());
        }
        return result;
    }
    
    @GetMapping("/sftp/download")
    @ResponseBody
    public ResponseEntity<ByteArrayResource> sftpDownload(
            @RequestParam Long serverId,
            @RequestParam String host,
            @RequestParam Integer port,
            @RequestParam String username,
            @RequestParam String password,
            @RequestParam String remotePath) {
        try {
            byte[] data = sftpService.downloadFile(serverId, host, port, username, password, remotePath);
            if (data != null) {
                ByteArrayResource resource = new ByteArrayResource(data);
                String fileName = remotePath.substring(remotePath.lastIndexOf("/") + 1);
                return ResponseEntity.ok()
                        .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + fileName + "\"")
                        .contentType(MediaType.APPLICATION_OCTET_STREAM)
                        .contentLength(data.length)
                        .body(resource);
            } else {
                return ResponseEntity.notFound().build();
            }
        } catch (Exception e) {
            logger.error("SFTP download error", e);
            return ResponseEntity.internalServerError().build();
        }
    }
    
    @PostMapping("/sftp/list")
    @ResponseBody
    public Map<String, Object> sftpList(
            @RequestParam Long serverId,
            @RequestParam String host,
            @RequestParam Integer port,
            @RequestParam String username,
            @RequestParam String password,
            @RequestParam String remotePath) {
        Map<String, Object> result = new HashMap<>();
        try {
            String listResult = sftpService.listFiles(serverId, host, port, username, password, remotePath);
            if (listResult != null && !listResult.startsWith("error")) {
                result.put("success", true);
                result.put("output", listResult);
            } else {
                result.put("success", false);
                result.put("message", listResult);
            }
        } catch (Exception e) {
            logger.error("SFTP list error", e);
            result.put("success", false);
            result.put("message", "列出文件失败: " + e.getMessage());
        }
        return result;
    }
    
    @PostMapping("/sftp/delete")
    @ResponseBody
    public Map<String, Object> sftpDelete(
            @RequestParam Long serverId,
            @RequestParam String host,
            @RequestParam Integer port,
            @RequestParam String username,
            @RequestParam String password,
            @RequestParam String remotePath) {
        Map<String, Object> result = new HashMap<>();
        try {
            String deleteResult = sftpService.deleteFile(serverId, host, port, username, password, remotePath);
            if (deleteResult.startsWith("success:")) {
                result.put("success", true);
                result.put("message", deleteResult);
            } else {
                result.put("success", false);
                result.put("message", deleteResult);
            }
        } catch (Exception e) {
            logger.error("SFTP delete error", e);
            result.put("success", false);
            result.put("message", "删除失败: " + e.getMessage());
        }
        return result;
    }
    
    @PostMapping("/sftp/mkdir")
    @ResponseBody
    public Map<String, Object> sftpMkdir(
            @RequestParam Long serverId,
            @RequestParam String host,
            @RequestParam Integer port,
            @RequestParam String username,
            @RequestParam String password,
            @RequestParam String remotePath) {
        Map<String, Object> result = new HashMap<>();
        try {
            String mkdirResult = sftpService.createDirectory(serverId, host, port, username, password, remotePath);
            if (mkdirResult.startsWith("success:")) {
                result.put("success", true);
                result.put("message", mkdirResult);
            } else {
                result.put("success", false);
                result.put("message", mkdirResult);
            }
        } catch (Exception e) {
            logger.error("SFTP mkdir error", e);
            result.put("success", false);
            result.put("message", "创建目录失败: " + e.getMessage());
        }
        return result;
    }
}