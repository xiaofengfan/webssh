package com.krm.monitor.filecommon.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.krm.monitor.filecommon.model.FileInfo;
import com.krm.monitor.filecommon.service.FileService;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.List;

import static org.springframework.web.util.UriUtils.encode;


/**
 * 文件管理控制器，处理文件相关的HTTP请求
 */
@Controller
@RequestMapping("/file")
public class FileController {

    private static final Logger logger = LoggerFactory.getLogger(FileController.class);

    @Autowired
    private FileService fileService;

    /**
     * 列出指定路径下的文件和目录
     */


    /**
     * 查看文件详细信息
     */
    @GetMapping("/view")
    public String viewFile(@RequestParam String path, Model model) {
        logger.info("Viewing file: {}", path);

        FileInfo fileInfo = fileService.getFileInfo(path);
        if (fileInfo == null) {
            model.addAttribute("error", "File not found");
            return "error";
        }

        model.addAttribute("fileInfo", fileInfo);

        // 如果是文件而不是目录，读取文件内容
        if (!fileInfo.isDirectory()) {
            String content = fileService.readFileContent(path);
            model.addAttribute("content", content);
        }

        return "file/view";
    }

    /**
     * 编辑文件内容
     */
    @GetMapping("/edit")
    public String editFile(@RequestParam String path, Model model) {
        logger.info("Editing file: {}", path);

        FileInfo fileInfo = fileService.getFileInfo(path);
        if (fileInfo == null) {
            model.addAttribute("error", "File not found");
            return "error";
        }

        if (fileInfo.isDirectory()) {
            model.addAttribute("error", "Cannot edit a directory");
            return "error";
        }

        String content = fileService.readFileContent(path);
        model.addAttribute("fileInfo", fileInfo);
        model.addAttribute("content", content);

        return "file/edit";
    }

    /**
     * 保存文件内容
     */
    @PostMapping("/save")
    public String saveFile(@RequestParam String path, @RequestParam String content,
                           RedirectAttributes redirectAttributes) {
        logger.info("Saving file: {}", path);

        boolean success = fileService.writeFileContent(path, content);
        if (success) {
            redirectAttributes.addFlashAttribute("message", "File saved successfully");
        } else {
            redirectAttributes.addFlashAttribute("error", "Failed to save file");
        }

        return "redirect:/file/view?path=" + encode(path, StandardCharsets.UTF_8);
    }

    /**
     * 创建新文件
     */
    @GetMapping("/create")
    public String createFileForm(@RequestParam String path, Model model) {
        logger.info("Creating new file in directory: {}", path);

        FileInfo dirInfo = fileService.getFileInfo(path);
        if (dirInfo == null || !dirInfo.isDirectory()) {
            model.addAttribute("error", "Directory not found");
            return "error";
        }

        model.addAttribute("parentPath", path);
        return "file/create";
    }

    /**
     * 创建新文件提交
     */
    @PostMapping("/create")
    public String createFile(@RequestParam String path, @RequestParam String filename,
                             @RequestParam(required = false) String content,
                             RedirectAttributes redirectAttributes) {
        String fullPath = path.endsWith("/") ? path + filename : path + "/" + filename;
        logger.info("Creating file: {}", fullPath);

        boolean success = fileService.createFile(fullPath, content);
        if (success) {
            redirectAttributes.addFlashAttribute("message", "File created successfully");
        } else {
            redirectAttributes.addFlashAttribute("error", "Failed to create file");
        }

        return "redirect:/file/list?path=" + encode(path, StandardCharsets.UTF_8);
    }

    /**
     * 创建新目录
     */
    @PostMapping("/createdir")
    public String createDirectory(@RequestParam String path, @RequestParam String dirname,
                                  RedirectAttributes redirectAttributes) {
        String fullPath = path.endsWith("/") ? path + dirname : path + "/" + dirname;
        logger.info("Creating directory: {}", fullPath);

        boolean success = fileService.createDirectory(fullPath);
        if (success) {
            redirectAttributes.addFlashAttribute("message", "Directory created successfully");
        } else {
            redirectAttributes.addFlashAttribute("error", "Failed to create directory");
        }

        return "redirect:/file/list?path=" + encode(path, StandardCharsets.UTF_8);
    }

    /**
     * 删除文件或目录
     */
    @PostMapping("/delete")
    public String deleteFile(@RequestParam String path, @RequestParam String returnPath,
                             RedirectAttributes redirectAttributes) {
        logger.info("Deleting file: {}", path);

        boolean success = fileService.deleteFile(path);
        if (success) {
            redirectAttributes.addFlashAttribute("message", "File deleted successfully");
        } else {
            redirectAttributes.addFlashAttribute("error", "Failed to delete file");
        }

        return "redirect:/file/list?path=" + encode(returnPath, StandardCharsets.UTF_8);
    }

    /**
     * 复制文件
     */
    @PostMapping("/copy")
    public String copyFile(@RequestParam String path, @RequestParam String destination,
                           RedirectAttributes redirectAttributes) {
        logger.info("Copying file from {} to {}", path, destination);

        boolean success = fileService.copyFile(path, destination);
        if (success) {
            redirectAttributes.addFlashAttribute("message", "File copied successfully");
        } else {
            redirectAttributes.addFlashAttribute("error", "Failed to copy file");
        }

        // 获取源文件的父目录作为返回路径
        String returnPath = "/";
        if (!path.equals("/")) {
            int lastSlashIndex = path.lastIndexOf("/");
            returnPath = lastSlashIndex > 0 ? path.substring(0, lastSlashIndex) : "/";
        }

        return "redirect:/file/list?path=" + encode(returnPath, StandardCharsets.UTF_8);
    }

    /**
     * 移动文件
     */
    @PostMapping("/move")
    public String moveFile(@RequestParam String path, @RequestParam String destination,
                           RedirectAttributes redirectAttributes) {
        logger.info("Moving file from {} to {}", path, destination);

        boolean success = fileService.moveFile(path, destination);
        if (success) {
            redirectAttributes.addFlashAttribute("message", "File moved successfully");
        } else {
            redirectAttributes.addFlashAttribute("error", "Failed to move file");
        }

        // 获取源文件的父目录作为返回路径
        String returnPath = "/";
        if (!path.equals("/")) {
            int lastSlashIndex = path.lastIndexOf("/");
            returnPath = lastSlashIndex > 0 ? path.substring(0, lastSlashIndex) : "/";
        }

        return "redirect:/file/list?path=" + encode(returnPath, StandardCharsets.UTF_8);
    }

    /**
     * 上传文件
     */
    @GetMapping("/upload")
    public String uploadFileForm(@RequestParam String path, Model model) {
        logger.info("Uploading file to directory: {}", path);

        FileInfo dirInfo = fileService.getFileInfo(path);
        if (dirInfo == null || !dirInfo.isDirectory()) {
            model.addAttribute("error", "Directory not found");
            return "error";
        }

        model.addAttribute("targetPath", path);
        return "file/upload";
    }

    /**
     * 上传文件提交
     */
    @PostMapping("/upload")
    public String uploadFile(@RequestParam String path, @RequestParam("file") MultipartFile file,
                             RedirectAttributes redirectAttributes) {
        if (file.isEmpty()) {
            redirectAttributes.addFlashAttribute("error", "Please select a file to upload");
            return "redirect:/file/upload?path=" + encode(path, StandardCharsets.UTF_8);
        }

        String filename = file.getOriginalFilename();
        String destination = path.endsWith("/") ? path + filename : path + "/" + filename;
        logger.info("Uploading file to: {}", destination);

        boolean success = fileService.uploadFile(file, destination);
        if (success) {
            redirectAttributes.addFlashAttribute("message", "File uploaded successfully");
        } else {
            redirectAttributes.addFlashAttribute("error", "Failed to upload file");
        }

        return "redirect:/file/list?path=" + encode(path, StandardCharsets.UTF_8);
    }

    /**
     * 下载文件
     */
    @GetMapping("/download")
    public ResponseEntity<Resource> downloadFile(@RequestParam String path) {
        logger.info("Downloading file: {}", path);

        Resource resource = fileService.downloadFile(path);
        if (resource == null) {
            return ResponseEntity.notFound().build();
        }

        FileInfo fileInfo = fileService.getFileInfo(path);
        if (fileInfo == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + fileInfo.getName() + "\"")
                .body(resource);
    }

    /**
     * 更改文件权限
     */
    @PostMapping("/chmod")
    public String changeFilePermission(@RequestParam String path, @RequestParam String permission,
                                       RedirectAttributes redirectAttributes) {
        logger.info("Changing file permission for {} to {}", path, permission);

        boolean success = fileService.changeFilePermission(path, permission);
        if (success) {
            redirectAttributes.addFlashAttribute("message", "File permission changed successfully");
        } else {
            redirectAttributes.addFlashAttribute("error", "Failed to change file permission");
        }

        // 获取文件的父目录作为返回路径
        String returnPath = "/";
        if (!path.equals("/")) {
            int lastSlashIndex = path.lastIndexOf("/");
            returnPath = lastSlashIndex > 0 ? path.substring(0, lastSlashIndex) : "/";
        }

        return "redirect:/file/list?path=" + encode(returnPath, StandardCharsets.UTF_8);
    }

    /**
     * 压缩文件
     */
    @PostMapping("/compress")
    public ResponseEntity<byte[]> compressFiles(@RequestParam("files") List<String> files) {
        logger.info("Compressing files: {}", files);

        byte[] compressedData = fileService.compressFiles(files);
        if (compressedData == null || compressedData.length == 0) {
            return ResponseEntity.notFound().build();
        }

        // 生成压缩文件名
        String filename = "archive.tar.gz";

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + filename + "\"")
                .header(HttpHeaders.CONTENT_TYPE, "application/gzip")
                .body(compressedData);
    }

    /**
     * 解压文件
     */
    @PostMapping("/decompress")
    public String decompressFile(@RequestParam String path, @RequestParam String destination,
                                 RedirectAttributes redirectAttributes) {
        logger.info("Decompressing file {} to {}", path, destination);

        boolean success = fileService.decompressFile(path, destination);
        if (success) {
            redirectAttributes.addFlashAttribute("message", "File decompressed successfully");
        } else {
            redirectAttributes.addFlashAttribute("error", "Failed to decompress file");
        }

        return "redirect:/file/list?path=" + encode(destination, StandardCharsets.UTF_8);
    }

    /**
     * 处理错误
     */
    @ExceptionHandler(Exception.class)
    public String handleException(Exception e, Model model) {
        logger.error("Error in FileController", e);
        model.addAttribute("error", "An error occurred: " + e.getMessage());
        return "error";
    }
    // 修复路径处理
    @GetMapping("/list")
    public String listFiles(@RequestParam(defaultValue = "/") String path, Model model) {
        logger.info("Listing files in directory: {}", path);

        // 确保路径安全
        if (!fileService.isPathSafe(path)) {
            model.addAttribute("error", "无效的路径");
            return "error";
        }

        List<FileInfo> files = null;
        try {
            files = fileService.listFiles(path);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        model.addAttribute("files", files);
        model.addAttribute("currentPath", path);
        model.addAttribute("fullPath", fileService.getFullPath(path)); // 显示完整路径

        // 获取父目录路径
        String parentPath = "/";
        if (!path.equals("/")) {
            int lastSlashIndex = path.lastIndexOf("/");
            parentPath = lastSlashIndex > 0 ? path.substring(0, lastSlashIndex) : "/";
        }
        model.addAttribute("parentPath", parentPath);

        return "file/list";
    }

    // 文件列表页面 - 支持路径参数


    // 目录跳转功能
    @PostMapping("/jump")

    public String jumpToPath(@RequestParam("targetPath") String targetPath, Model model) {
        // 确保路径安全
        //if (!fileService.isPathSafe(targetPath)) {
          //  model.addAttribute("error", "无效的路径");
          //  return "error";
       // }
        return "redirect:/file/list?path=" + encode(targetPath, StandardCharsets.UTF_8);
    }
    @GetMapping("/settings")
    public String showSettings(Model model) {
        model.addAttribute("currentRootDirectory", fileService.getRootDirectory());
        return "file/settings";
    }

    /**
     * 设置根目录
     */
    @PostMapping("/set-root-directory")
    public String setRootDirectory(@RequestParam String newRootDirectory, RedirectAttributes redirectAttributes) {
        logger.info("Setting new root directory: {}", newRootDirectory);

        boolean success = fileService.setRootDirectory(newRootDirectory);
        if (success) {
            redirectAttributes.addFlashAttribute("message", "根目录设置成功！");
            redirectAttributes.addFlashAttribute("messageType", "success");
        } else {
            redirectAttributes.addFlashAttribute("message", "根目录设置失败，请检查路径是否存在且是有效的目录。");
            redirectAttributes.addFlashAttribute("messageType", "error");
        }

        return "redirect:/file/settings";
    }

}