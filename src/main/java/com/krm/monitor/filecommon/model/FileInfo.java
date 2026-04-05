package com.krm.monitor.filecommon.model;

import java.util.Date;

/**
 * 文件信息模型类，用于存储文件和目录的详细信息
 */
public class FileInfo {
    private String name;           // 文件名
    private String path;           // 文件完整路径
    private long size;             // 文件大小（字节）
    private boolean isDirectory;   // 是否为目录
    private String permission;     // 文件权限（如 rwxrwxrwx）
    private String owner;          // 文件所有者
    private String group;          // 文件所属组
    private Date lastModified;     // 最后修改时间

    // 构造函数
    public FileInfo() {
    }

    public FileInfo(String name, String path, long size, boolean isDirectory) {
        this.name = name;
        this.path = path;
        this.size = size;
        this.isDirectory = isDirectory;
    }

    // getter和setter方法
    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getPath() {
        return path;
    }

    public void setPath(String path) {
        this.path = path;
    }

    public long getSize() {
        return size;
    }

    public void setSize(long size) {
        this.size = size;
    }

    public boolean isDirectory() {
        return isDirectory;
    }

    public void setDirectory(boolean isDirectory) {
        this.isDirectory = isDirectory;
    }

    public String getPermission() {
        return permission;
    }

    public void setPermission(String permission) {
        this.permission = permission;
    }

    public String getOwner() {
        return owner;
    }

    public void setOwner(String owner) {
        this.owner = owner;
    }

    public String getGroup() {
        return group;
    }

    public void setGroup(String group) {
        this.group = group;
    }

    public Date getLastModified() {
        return lastModified;
    }

    public void setLastModified(Date lastModified) {
        this.lastModified = lastModified;
    }

    /**
     * 获取格式化后的文件大小
     * @return 格式化后的文件大小字符串
     */
    public String getFormattedSize() {
        if (isDirectory) {
            return "-";
        }

        if (size < 1024) {
            return size + " B";
        } else if (size < 1024 * 1024) {
            return String.format("%.2f KB", size / 1024.0);
        } else if (size < 1024 * 1024 * 1024) {
            return String.format("%.2f MB", size / (1024.0 * 1024.0));
        } else {
            return String.format("%.2f GB", size / (1024.0 * 1024.0 * 1024.0));
        }
    }

    /**
     * 获取文件图标类名（用于前端显示）
     * @return 文件图标类名
     */
    public String getIconClass() {
        if (isDirectory) {
            return "fas fa-folder";
        }

        String extension = "";
        int dotIndex = name.lastIndexOf('.');
        if (dotIndex > 0) {
            extension = name.substring(dotIndex + 1).toLowerCase();
        }

        switch (extension) {
            case "txt":
            case "log":
                return "fas fa-file-alt";
            case "doc":
            case "docx":
                return "fas fa-file-word";
            case "xls":
            case "xlsx":
                return "fas fa-file-excel";
            case "ppt":
            case "pptx":
                return "fas fa-file-powerpoint";
            case "pdf":
                return "fas fa-file-pdf";
            case "jpg":
            case "jpeg":
            case "png":
            case "gif":
            case "bmp":
                return "fas fa-file-image";
            case "zip":
            case "rar":
            case "tar":
            case "gz":
            case "7z":
                return "fas fa-file-archive";
            case "java":
            case "class":
            case "jar":
                return "fab fa-java";
            case "js":
                return "fab fa-js";
            case "html":
            case "htm":
                return "fab fa-html5";
            case "css":
                return "fab fa-css3";
            case "php":
                return "fab fa-php";
            case "py":
                return "fab fa-python";
            case "sql":
                return "fas fa-database";
            case "exe":
            case "msi":
                return "fas fa-file-executable";
            default:
                return "fas fa-file";
        }
    }

    @Override
    public String toString() {
        return "FileInfo{" +
                "name='" + name + '\'' +
                ", path='" + path + '\'' +
                ", size=" + size +
                ", isDirectory=" + isDirectory +
                ", permission='" + permission + '\'' +
                ", owner='" + owner + '\'' +
                ", group='" + group + '\'' +
                ", lastModified=" + lastModified +
                '}';
    }
}