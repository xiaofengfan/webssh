package com.krm.monitor.filecommon.service.impl;

import org.apache.commons.compress.archivers.ArchiveEntry;
import org.apache.commons.compress.archivers.ArchiveException;
import org.apache.commons.compress.archivers.ArchiveOutputStream;
import org.apache.commons.compress.archivers.ArchiveStreamFactory;
import org.apache.commons.compress.archivers.tar.TarArchiveEntry;
import org.apache.commons.compress.archivers.tar.TarArchiveInputStream;
import org.apache.commons.compress.archivers.zip.ZipArchiveEntry;
import org.apache.commons.compress.archivers.zip.ZipArchiveInputStream;
import org.apache.commons.compress.compressors.gzip.GzipCompressorInputStream;
import org.apache.commons.compress.compressors.gzip.GzipCompressorOutputStream;
import org.apache.commons.io.FileUtils;
import org.apache.commons.io.FilenameUtils;
import org.apache.commons.io.IOUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.krm.monitor.filecommon.model.FileInfo;
import com.krm.monitor.filecommon.service.FileService;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.nio.file.attribute.BasicFileAttributes;
import java.nio.file.attribute.PosixFileAttributes;
import java.nio.file.attribute.PosixFilePermission;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 文件服务实现类，实现文件操作相关的方法
 */
@Service
public class FileServiceImpl implements FileService {

    private static final Logger logger = LoggerFactory.getLogger(FileServiceImpl.class);

    @Value("${filemanager.root.directory}")
    private static  String rootDirectory;

    @Value("${filemanager.max-file-size}")
    private long maxFileSize;

    @Value("${filemanager.allowed-extensions}")
    private String allowedExtensions;

    @Value("${filemanager.temp-directory}")
    private String tempDirectory;

    /**
     * 列出指定路径下的文件和目录
     */

    @Override
    public List<FileInfo> listFiles(String path) {
        if (!isPathSafe(path)) {
            logger.warn("Unsafe path requested: {}", path);
            return Collections.emptyList();
        }

        Path directoryPath = getSafePath(path);
        if (!Files.exists(directoryPath) || !Files.isDirectory(directoryPath)) {
            logger.warn("Directory does not exist or is not a directory: {}", path);
            return Collections.emptyList();
        }

        try {
            return Files.list(directoryPath)
                    .map(this::convertToFileInfo)
                    .sorted(Comparator
                            .comparing(FileInfo::isDirectory).reversed()
                            .thenComparing(FileInfo::getName, String.CASE_INSENSITIVE_ORDER))
                    .collect(Collectors.toList());
        } catch (IOException e) {
            logger.error("Error listing files in directory: {}", path, e);
            return Collections.emptyList();
        }
    }

    /**
     * 获取文件详细信息
     */
    @Override
    public FileInfo getFileInfo(String path) {
        if (!isPathSafe(path)) {
            logger.warn("Unsafe path requested: {}", path);
            return null;
        }

        Path filePath = getSafePath(path);
        if (!Files.exists(filePath)) {
            logger.warn("File does not exist: {}", path);
            return null;
        }

        return convertToFileInfo(filePath);
    }

    /**
     * 创建新文件
     */
    @Override
    public boolean createFile(String path, String content) {
        if (!isPathSafe(path)) {
            logger.warn("Unsafe path requested: {}", path);
            return false;
        }

        Path filePath = getSafePath(path);
        try {
            Files.createFile(filePath);
            if (content != null) {
                Files.write(filePath, content.getBytes(StandardCharsets.UTF_8));
            }
            logger.info("File created: {}", path);
            return true;
        } catch (IOException e) {
            logger.error("Error creating file: {}", path, e);
            return false;
        }
    }

    /**
     * 创建新目录
     */
    @Override
    public boolean createDirectory(String path) {
        if (!isPathSafe(path)) {
            logger.warn("Unsafe path requested: {}", path);
            return false;
        }

        Path directoryPath = getSafePath(path);
        try {
            Files.createDirectories(directoryPath);
            logger.info("Directory created: {}", path);
            return true;
        } catch (IOException e) {
            logger.error("Error creating directory: {}", path, e);
            return false;
        }
    }

    /**
     * 删除文件或目录
     */
    @Override
    public boolean deleteFile(String path) {
        if (!isPathSafe(path)) {
            logger.warn("Unsafe path requested: {}", path);
            return false;
        }

        Path filePath = getSafePath(path);
        try {
            if (Files.isDirectory(filePath)) {
                FileUtils.deleteDirectory(filePath.toFile());
            } else {
                Files.delete(filePath);
            }
            logger.info("File deleted: {}", path);
            return true;
        } catch (IOException e) {
            logger.error("Error deleting file: {}", path, e);
            return false;
        }
    }

    /**
     * 复制文件或目录
     */
    @Override
    public boolean copyFile(String source, String destination) {
        if (!isPathSafe(source) || !isPathSafe(destination)) {
            logger.warn("Unsafe path requested: {} or {}", source, destination);
            return false;
        }

        Path sourcePath = getSafePath(source);
        Path destinationPath = getSafePath(destination);

        try {
            if (Files.isDirectory(sourcePath)) {
                FileUtils.copyDirectory(sourcePath.toFile(), destinationPath.toFile());
            } else {
                Files.copy(sourcePath, destinationPath, StandardCopyOption.REPLACE_EXISTING);
            }
            logger.info("File copied from {} to {}", source, destination);
            return true;
        } catch (IOException e) {
            logger.error("Error copying file from {} to {}", source, destination, e);
            return false;
        }
    }

    /**
     * 移动文件或目录
     */
    @Override
    public boolean moveFile(String source, String destination) {
        if (!isPathSafe(source) || !isPathSafe(destination)) {
            logger.warn("Unsafe path requested: {} or {}", source, destination);
            return false;
        }

        Path sourcePath = getSafePath(source);
        Path destinationPath = getSafePath(destination);

        try {
            Files.move(sourcePath, destinationPath, StandardCopyOption.REPLACE_EXISTING);
            logger.info("File moved from {} to {}", source, destination);
            return true;
        } catch (IOException e) {
            logger.error("Error moving file from {} to {}", source, destination, e);
            return false;
        }
    }

    /**
     * 读取文件内容
     */

    @Override
    public String readFileContent(String path) {
        if (!isPathSafe(path)) {
            logger.warn("Unsafe path requested: {}", path);
            return null;
        }

        Path filePath = getSafePath(path);
        if (!Files.exists(filePath) || Files.isDirectory(filePath)) {
            logger.warn("File does not exist or is a directory: {}", path);
            return null;
        }

        try {
            return Files.lines(filePath, StandardCharsets.UTF_8)
                    .collect(Collectors.joining(System.lineSeparator()));
        } catch (IOException e) {
            logger.error("Error reading file content: {}", path, e);
            return null;
        }
    }


    /**
     * 写入文件内容
     */
    @Override
    public boolean writeFileContent(String path, String content) {
        if (!isPathSafe(path)) {
            logger.warn("Unsafe path requested: {}", path);
            return false;
        }

        Path filePath = getSafePath(path);
        if (!Files.exists(filePath) || Files.isDirectory(filePath)) {
            logger.warn("File does not exist or is a directory: {}", path);
            return false;
        }

        try {
            Files.write(filePath, Collections.singleton(content), StandardCharsets.UTF_8);
            logger.info("File content written: {}", path);
            return true;
        } catch (IOException e) {
            logger.error("Error writing file content: {}", path, e);
            return false;
        }
    }

    /**
     * 上传文件
     */
    @Override
    public boolean uploadFile(MultipartFile file, String destination) {
        if (file.isEmpty()) {
            logger.warn("Empty file uploaded");
            return false;
        }

        if (file.getSize() > maxFileSize) {
            logger.warn("File size exceeds maximum allowed size: {} > {}", file.getSize(), maxFileSize);
            return false;
        }

        if (!isPathSafe(destination)) {
            logger.warn("Unsafe destination path: {}", destination);
            return false;
        }

        // 检查文件扩展名是否允许
        if (!"*".equals(allowedExtensions)) {
            String fileExtension = FilenameUtils.getExtension(file.getOriginalFilename());
            List<String> allowedExtList = Arrays.asList(allowedExtensions.split(","));
            if (!allowedExtList.contains(fileExtension.toLowerCase())) {
                logger.warn("File extension not allowed: {}", fileExtension);
                return false;
            }
        }

        Path destinationPath = getSafePath(destination);
        try {
            // 确保目标目录存在
            Files.createDirectories(destinationPath.getParent());
            // 保存文件
            file.transferTo(destinationPath);
            logger.info("File uploaded: {}", destination);
            return true;
        } catch (IOException e) {
            logger.error("Error uploading file to: {}", destination, e);
            return false;
        }
    }

    /**
     * 下载文件
     */
    @Override
    public Resource downloadFile(String path) {
        if (!isPathSafe(path)) {
            logger.warn("Unsafe path requested: {}", path);
            return null;
        }

        Path filePath = getSafePath(path);
        if (!Files.exists(filePath) || Files.isDirectory(filePath)) {
            logger.warn("File does not exist or is a directory: {}", path);
            return null;
        }

        return new FileSystemResource(filePath);
    }

    /**
     * 更改文件权限
     */
    @Override
    public boolean changeFilePermission(String path, String permission) {
        if (!isPathSafe(path)) {
            logger.warn("Unsafe path requested: {}", path);
            return false;
        }

        Path filePath = getSafePath(path);
        if (!Files.exists(filePath)) {
            logger.warn("File does not exist: {}", path);
            return false;
        }

        try {
            // 检查操作系统是否支持POSIX权限
            if (System.getProperty("os.name").toLowerCase().contains("win")) {
                logger.warn("Changing file permissions is not supported on Windows");
                return false;
            }

            // 解析权限字符串（如 "755"）
            Set<PosixFilePermission> permissions = parsePermissions(permission);
            Files.setPosixFilePermissions(filePath, permissions);
            logger.info("File permissions changed: {} to {}", path, permission);
            return true;
        } catch (IOException e) {
            logger.error("Error changing file permissions: {}", path, e);
            return false;
        }
    }

    /**
     * 压缩文件或目录
     */
    @Override
    public byte[] compressFiles(List<String> paths) {
        if (paths == null || paths.isEmpty()) {
            logger.warn("No files specified for compression");
            return new byte[0];
        }

        // 检查所有路径是否安全
        if (paths.stream().anyMatch(path -> !isPathSafe(path))) {
            logger.warn("Unsafe path in compression request");
            return new byte[0];
        }

        try (ByteArrayOutputStream baos = new ByteArrayOutputStream();
             ArchiveOutputStream aos = new ArchiveStreamFactory().createArchiveOutputStream(ArchiveStreamFactory.TAR, baos);
             GzipCompressorOutputStream gzos = new GzipCompressorOutputStream(aos)) {

            for (String path : paths) {
                Path filePath = getSafePath(path);
                if (!Files.exists(filePath)) {
                    logger.warn("File does not exist: {}", path);
                    continue;
                }

                if (Files.isDirectory(filePath)) {
                    // 压缩目录
                    Files.walkFileTree(filePath, new SimpleFileVisitor<Path>() {
                        @Override
                        public FileVisitResult visitFile(Path file, BasicFileAttributes attrs) throws IOException {
                            addFileToArchive(file, filePath.getParent(), aos);
                            return FileVisitResult.CONTINUE;
                        }
                    });
                } else {
                    // 压缩单个文件
                    addFileToArchive(filePath, filePath.getParent(), aos);
                }
            }

            aos.finish();
            gzos.finish();
            logger.info("Files compressed: {}", paths);
            return baos.toByteArray();
        } catch (IOException | ArchiveException e) {
            logger.error("Error compressing files", e);
            return new byte[0];
        }
    }

    /**
     * 解压文件
     */
    @Override
    public boolean decompressFile(String archivePath, String destination) {
        if (!isPathSafe(archivePath) || !isPathSafe(destination)) {
            logger.warn("Unsafe path requested: {} or {}", archivePath, destination);
            return false;
        }

        Path archiveFilePath = getSafePath(archivePath);
        Path destinationPath = getSafePath(destination);

        if (!Files.exists(archiveFilePath) || Files.isDirectory(archiveFilePath)) {
            logger.warn("Archive file does not exist or is a directory: {}", archivePath);
            return false;
        }

        try {
            // 确保目标目录存在
            Files.createDirectories(destinationPath);

            String fileExtension = FilenameUtils.getExtension(archivePath).toLowerCase();

            if ("zip".equals(fileExtension)) {
                // 解压ZIP文件
                try (ZipArchiveInputStream zais = new ZipArchiveInputStream(new FileInputStream(archiveFilePath.toFile()))) {
                    ZipArchiveEntry entry;
                    while ((entry = zais.getNextZipEntry()) != null) {
                        extractEntry(zais, entry, destinationPath);
                    }
                }
            } else if ("tar".equals(fileExtension) || "tgz".equals(fileExtension) || "tar.gz".equals(fileExtension)) {
                // 解压TAR或TAR.GZ文件
                InputStream is = new FileInputStream(archiveFilePath.toFile());
                if ("tgz".equals(fileExtension) || "tar.gz".equals(fileExtension)) {
                    is = new GzipCompressorInputStream(is);
                }

                try (TarArchiveInputStream tais = new TarArchiveInputStream(is)) {
                    TarArchiveEntry entry;
                    while ((entry = tais.getNextTarEntry()) != null) {
                        extractEntry(tais, entry, destinationPath);
                    }
                }
            } else {
                logger.warn("Unsupported archive format: {}", fileExtension);
                return false;
            }

            logger.info("File decompressed: {} to {}", archivePath, destination);
            return true;
        } catch (IOException e) {
            logger.error("Error decompressing file: {}", archivePath, e);
            return false;
        }
    }

    /**
     * 检查文件路径是否安全（防止路径遍历攻击）
     */
    @Override
    public boolean isPathSafe(String path) {
        if (path == null || path.isEmpty()) {
            return false;
        }

        try {
            Path normalizedPath = getSafePath(path).normalize();
            Path rootPath = Paths.get(rootDirectory).normalize();

            // 检查路径是否在根目录之下
            return normalizedPath.startsWith(rootPath);
        } catch (Exception e) {
            logger.error("Error checking path safety: {}", path, e);
            return false;
        }
    }

    /**
     * 获取文件系统根目录
     */
    @Override
    public String getRootDirectory() {
        return rootDirectory;
    }

    /**
     * 将Path对象转换为FileInfo对象
     */
    private FileInfo convertToFileInfo(Path path) {
        FileInfo fileInfo = new FileInfo();
        fileInfo.setName(path.getFileName().toString());

        // 获取相对路径
        Path rootPath = Paths.get(rootDirectory).normalize();
        Path relativePath = rootPath.relativize(path);

        // 设置相对路径，确保以/开头
        if (relativePath.toString().isEmpty()) {
            fileInfo.setPath("/");
        } else {
            fileInfo.setPath("/" + relativePath.toString());
        }

        try {
            BasicFileAttributes attrs = Files.readAttributes(path, BasicFileAttributes.class);
            fileInfo.setSize(attrs.size());
            fileInfo.setDirectory(Files.isDirectory(path));
            fileInfo.setLastModified(new Date(attrs.lastModifiedTime().toMillis()));

            // 如果是POSIX系统，获取更多属性
            if (!System.getProperty("os.name").toLowerCase().contains("win")) {
                try {
                    PosixFileAttributes posixAttrs = Files.readAttributes(path, PosixFileAttributes.class);
                    fileInfo.setPermission(formatPermissions(posixAttrs.permissions()));
                    fileInfo.setOwner(posixAttrs.owner().getName());
                    fileInfo.setGroup(posixAttrs.group().getName());
                } catch (Exception e) {
                    // 忽略POSIX属性错误
                    fileInfo.setPermission("unknown");
                    fileInfo.setOwner("unknown");
                    fileInfo.setGroup("unknown");
                }
            } else {
                // Windows系统
                fileInfo.setPermission("windows");
                fileInfo.setOwner(System.getProperty("user.name"));
                fileInfo.setGroup("users");
            }
        } catch (IOException e) {
            logger.error("Error reading file attributes: {}", path, e);
        }

        return fileInfo;
    }

    /**
     * 解析权限字符串（如 "755"）为PosixFilePermission集合
     */
    private Set<PosixFilePermission> parsePermissions(String permission) {
        Set<PosixFilePermission> permissions = new HashSet<>();

        if (permission == null || permission.length() != 3) {
            return permissions;
        }

        try {
            int ownerPerm = Character.getNumericValue(permission.charAt(0));
            int groupPerm = Character.getNumericValue(permission.charAt(1));
            int othersPerm = Character.getNumericValue(permission.charAt(2));

            // 添加所有者权限
            if ((ownerPerm & 4) != 0) permissions.add(PosixFilePermission.OWNER_READ);
            if ((ownerPerm & 2) != 0) permissions.add(PosixFilePermission.OWNER_WRITE);
            if ((ownerPerm & 1) != 0) permissions.add(PosixFilePermission.OWNER_EXECUTE);

            // 添加组权限
            if ((groupPerm & 4) != 0) permissions.add(PosixFilePermission.GROUP_READ);
            if ((groupPerm & 2) != 0) permissions.add(PosixFilePermission.GROUP_WRITE);
            if ((groupPerm & 1) != 0) permissions.add(PosixFilePermission.GROUP_EXECUTE);

            // 添加其他用户权限
            if ((othersPerm & 4) != 0) permissions.add(PosixFilePermission.OTHERS_READ);
            if ((othersPerm & 2) != 0) permissions.add(PosixFilePermission.OTHERS_WRITE);
            if ((othersPerm & 1) != 0) permissions.add(PosixFilePermission.OTHERS_EXECUTE);
        } catch (Exception e) {
            logger.error("Error parsing permissions: {}", permission, e);
        }

        return permissions;
    }

    /**
     * 格式化PosixFilePermission集合为权限字符串（如 "rwxr-xr-x"）
     */
    private String formatPermissions(Set<PosixFilePermission> permissions) {
        StringBuilder sb = new StringBuilder();

        // 所有者权限
        sb.append(permissions.contains(PosixFilePermission.OWNER_READ) ? 'r' : '-');
        sb.append(permissions.contains(PosixFilePermission.OWNER_WRITE) ? 'w' : '-');
        sb.append(permissions.contains(PosixFilePermission.OWNER_EXECUTE) ? 'x' : '-');

        // 组权限
        sb.append(permissions.contains(PosixFilePermission.GROUP_READ) ? 'r' : '-');
        sb.append(permissions.contains(PosixFilePermission.GROUP_WRITE) ? 'w' : '-');
        sb.append(permissions.contains(PosixFilePermission.GROUP_EXECUTE) ? 'x' : '-');

        // 其他用户权限
        sb.append(permissions.contains(PosixFilePermission.OTHERS_READ) ? 'r' : '-');
        sb.append(permissions.contains(PosixFilePermission.OTHERS_WRITE) ? 'w' : '-');
        sb.append(permissions.contains(PosixFilePermission.OTHERS_EXECUTE) ? 'x' : '-');

        return sb.toString();
    }

    /**
     * 将文件添加到归档中
     */
    private void addFileToArchive(Path file, Path baseDir, ArchiveOutputStream aos) throws IOException {
        String entryName = baseDir.relativize(file).toString();
        ArchiveEntry entry = aos.createArchiveEntry(file.toFile(), entryName);
        aos.putArchiveEntry(entry);

        if (!Files.isDirectory(file)) {
            try (InputStream is = Files.newInputStream(file)) {
                IOUtils.copy(is, aos);
            }
        }

        aos.closeArchiveEntry();
    }

    /**
     * 从归档中提取条目
     */
    private void extractEntry(InputStream is, ArchiveEntry entry, Path destinationPath) throws IOException {
        Path entryPath = destinationPath.resolve(entry.getName());

        // 确保目标目录存在
        Files.createDirectories(entryPath.getParent());

        if (!entry.isDirectory()) {
            try (OutputStream os = Files.newOutputStream(entryPath)) {
                IOUtils.copy(is, os);
            }
        } else {
            Files.createDirectories(entryPath);
        }
    }

    // 确保所有文件操作都基于rootDirectory
    private Path getSafePath(String path) {
        boolean isWindows = System.getProperty("os.name").toLowerCase().contains("win");

        // 处理Windows系统上的路径
        if (isWindows) {
            // 如果rootDirectory是"/"，在Windows上使用当前用户目录
            if (rootDirectory.equals("/")) {
                Path userHome = Paths.get(System.getProperty("user.home"));
                if (path.equals("/")) {
                    return userHome;
                } else {
                    // 处理类似"/DEV"的路径，转换为"userHome/DEV"
                    return userHome.resolve(path.substring(1));
                }
            } else {
                // 如果rootDirectory已经是有效的Windows路径
                if (path.equals("/")) {
                    return Paths.get(rootDirectory);
                } else {
                    return Paths.get(rootDirectory, path.substring(1));
                }
            }
        } else {
            // Unix/Linux系统正常处理
            if (path.equals("/")) {
                return Paths.get(rootDirectory);
            } else {
                return Paths.get(rootDirectory, path.substring(1));
            }
        }
    }



    @Override
    public String getAbsolutePath(String path) {
        File file = new File(path);
        try {
            return file.getCanonicalPath(); // 返回规范的完整路径
        } catch (IOException e) {
            return file.getAbsolutePath(); // 失败时返回绝对路径
        }
    }


    @Override
    public String getFullPath(String path) {
        return getSafePath(path).toString();
    }

    // 使用@Value的setter方法来初始化静态属性
    @Value("${filemanager.root.directory}")
    public void setRootDirectoryFromConfig(String rootDir) {
        if (rootDir == null || rootDir.isEmpty() || rootDir.equals("/")) {
            rootDirectory = System.getProperty("user.dir");
        } else {
            rootDirectory = rootDir;
        }
        logger.info("File manager root directory set to: {}", rootDirectory);
    }
    @Override
    public boolean setRootDirectory(String newRootDirectory) {
        if (newRootDirectory == null || newRootDirectory.isEmpty()) {
            logger.error("Invalid root directory: {}", newRootDirectory);
            return false;
        }

        // 验证新根目录是否存在且是目录
        File dir = new File(newRootDirectory);
        if (!dir.exists() || !dir.isDirectory()) {
            logger.error("Root directory does not exist or is not a directory: {}", newRootDirectory);
            return false;
        }

        try {
            // 使用规范化路径
            rootDirectory = dir.getCanonicalPath();
            logger.info("File manager root directory changed to: {}", rootDirectory);
            return true;
        } catch (IOException e) {
            logger.error("Error setting root directory: {}", newRootDirectory, e);
            return false;
        }
    }
}
