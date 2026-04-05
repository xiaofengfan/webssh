package com.krm.monitor.filecommon.service;

import org.springframework.core.io.Resource;
import org.springframework.web.multipart.MultipartFile;

import com.krm.monitor.filecommon.model.FileInfo;

import java.io.IOException;
import java.util.List;

/**
 * 文件服务接口，定义文件操作相关的方法
 */
public interface FileService {
    /**
     * 列出指定路径下的文件和目录
     * @param path 目录路径
     * @return 文件和目录列表
     */
    List<FileInfo> listFiles(String path) throws IOException;

    /**
     * 获取文件详细信息
     * @param path 文件路径
     * @return 文件信息对象
     */
    FileInfo getFileInfo(String path);

    /**
     * 创建新文件
     * @param path 文件路径
     * @param content 文件内容
     * @return 是否创建成功
     */
    boolean createFile(String path, String content);

    /**
     * 创建新目录
     * @param path 目录路径
     * @return 是否创建成功
     */
    boolean createDirectory(String path);

    /**
     * 删除文件或目录
     * @param path 文件或目录路径
     * @return 是否删除成功
     */
    boolean deleteFile(String path);

    /**
     * 复制文件或目录
     * @param source 源路径
     * @param destination 目标路径
     * @return 是否复制成功
     */
    boolean copyFile(String source, String destination);

    /**
     * 移动文件或目录
     * @param source 源路径
     * @param destination 目标路径
     * @return 是否移动成功
     */
    boolean moveFile(String source, String destination);

    /**
     * 读取文件内容
     * @param path 文件路径
     * @return 文件内容
     */
    String readFileContent(String path);

    /**
     * 写入文件内容
     * @param path 文件路径
     * @param content 文件内容
     * @return 是否写入成功
     */
    boolean writeFileContent(String path, String content);

    /**
     * 上传文件
     * @param file 上传的文件
     * @param destination 目标路径
     * @return 是否上传成功
     */
    boolean uploadFile(MultipartFile file, String destination);

    /**
     * 下载文件
     * @param path 文件路径
     * @return 文件资源对象
     */
    Resource downloadFile(String path);

    /**
     * 更改文件权限
     * @param path 文件路径
     * @param permission 权限字符串（如 "755"）
     * @return 是否更改成功
     */
    boolean changeFilePermission(String path, String permission);

    /**
     * 压缩文件或目录
     * @param paths 要压缩的文件或目录路径列表
     * @return 压缩后的字节数组
     */
    byte[] compressFiles(List<String> paths);

    /**
     * 解压文件
     * @param archivePath 压缩文件路径
     * @param destination 目标目录
     * @return 是否解压成功
     */
    boolean decompressFile(String archivePath, String destination);

    /**
     * 检查文件路径是否安全（防止路径遍历攻击）
     * @param path 要检查的路径
     * @return 是否安全
     */
    boolean isPathSafe(String path);

    /**
     * 获取文件系统根目录
     * @return 根目录路径
     */
    String getRootDirectory();

    /**
 * 获取文件的完整路径
 * @param path 相对路径
 * @return 完整路径字符串
 */
String getFullPath(String path);


String getAbsolutePath(String path); // 新增方法
        // 其他现有方法...
    /**
     * 设置文件系统根目录
     * @param rootDirectory 新的根目录路径
     * @return 设置是否成功
     */
    boolean setRootDirectory(String rootDirectory);

}