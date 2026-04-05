# Java Web文件管理与运维系统

一个基于Spring Boot和Spring MVC的Java Web文件管理与运维系统，提供服务器文件管理、命令执行和系统监控等功能。

## 功能特性

### 文件管理模块
- 文件浏览：支持服务器端文件和目录的浏览
- 文件操作：支持创建、编辑、删除、复制、移动文件和目录
- 文件上传下载：支持文件的上传和下载
- 文件权限管理：支持修改文件权限
- 压缩解压：支持文件和目录的压缩和解压

### 命令执行模块
- 命令终端：提供Web界面的命令行终端
- 命令历史：记录和查看命令执行历史
- 命令别名：支持创建和使用命令别名

### 系统监控模块
- 资源监控：实时监控CPU、内存、磁盘等系统资源使用情况
- 进程管理：查看系统运行的进程
- 网络监控：查看网络连接信息
- 系统负载：查看系统负载信息

## 技术栈

### 后端技术
- Spring Boot：应用程序框架
- Spring MVC：Web框架
- Spring Security：安全框架
- Thymeleaf：模板引擎
- Apache Commons IO：文件操作工具
- Apache Commons Compress：压缩解压工具
- JSch：SSH连接工具

### 前端技术
- Bootstrap：响应式UI框架
- jQuery：JavaScript库
- DataTables：表格插件
- Font Awesome：图标库
- Chart.js：图表库

## 系统要求

- JDK 8 或更高版本
- Maven 3.6 或更高版本
- Tomcat 9.0 或更高版本（可选，也可使用Spring Boot内嵌的Tomcat）
- 支持的操作系统：Linux、Windows、macOS

## 安装与部署

### 1. 克隆项目

```bash
git clone https://github.com/yourusername/filemanager.git
cd filemanager
```

### 2. 配置数据库

系统默认使用H2内存数据库，无需额外配置。如需使用其他数据库，请修改`application.properties`文件中的数据库配置。

### 3. 构建项目

```bash
mvn clean package
```

### 4. 运行项目

#### 方式一：使用Spring Boot内嵌的Tomcat运行

```bash
java -jar target/filemanager-1.0-SNAPSHOT.jar
```

#### 方式二：部署到外部Tomcat

1. 将`target/filemanager-1.0-SNAPSHOT.war`文件复制到Tomcat的`webapps`目录
2. 启动Tomcat服务器
3. 访问`http://localhost:8080/filemanager`

## 配置说明

主要配置文件位于`src/main/resources/application.properties`，包含以下配置项：

### 应用程序配置
```properties
spring.application.name=filemanager
server.port=8080
server.servlet.context-path=/filemanager
```

### 文件管理配置
```properties
filemanager.root.directory=/
filemanager.max-file-size=100MB
filemanager.allowed-extensions=*
```

### 命令执行配置
```properties
filemanager.command.timeout=60
filemanager.command.allowed=true
filemanager.command.allowed-patterns=^ls|^cd|^pwd|^cat|^tail|^head|^grep|^find|^df|^du|^free|^top|^ps|^netstat|^ifconfig|^ping|^mkdir|^rmdir|^touch|^rm|^cp|^mv|^chmod|^chown|^tar|^zip|^unzip|^gzip|^gunzip
filemanager.command.blocked-patterns=^rm -rf|^shutdown|^reboot|^halt|^poweroff|^init|^kill -9|^dd|^mkfs|^fdisk|^mount|^umount
```

### 系统监控配置
```properties
filemanager.system.monitor.interval=10000
```

## 使用说明

### 访问系统

启动应用后，通过浏览器访问`http://localhost:8080/filemanager`（如果使用默认配置）。

### 默认登录凭据

系统默认使用Spring Security的内存认证，默认凭据为：
- 用户名：admin
- 密码：admin123

### 文件管理

1. 点击左侧导航栏的"File Manager"进入文件管理页面
2. 可以浏览文件系统，点击文件夹进入子目录
3. 使用"Create File"、"Create Directory"、"Upload File"按钮进行文件操作
4. 点击文件名可以查看文件内容，点击"Edit"按钮编辑文件
5. 使用文件右侧的操作按钮进行下载、删除等操作

### 命令终端

1. 点击左侧导航栏的"Terminal"进入命令终端页面
2. 在输入框中输入命令，按Enter键执行
3. 可以在"Command History"标签页查看历史命令
4. 可以在"Command Aliases"标签页管理命令别名

### 系统监控

1. 点击左侧导航栏的"System Monitor"进入系统监控页面
2. 可以查看CPU、内存、磁盘等资源的使用情况
3. 点击"Processes"查看系统进程
4. 点击"Disk Usage"、"Memory"、"CPU"等查看详细信息

## 安全注意事项

1. 命令执行功能具有较高的系统权限，请确保只授权给可信用户
2. 默认配置中限制了一些危险命令的执行，但仍建议根据实际需求调整`allowed-patterns`和`blocked-patterns`配置
3. 在生产环境中，建议使用HTTPS协议和更强的认证方式
4. 定期检查系统日志，监控异常操作

## 故障排除

### 常见问题

1. **无法执行命令**
   - 检查`filemanager.command.allowed`配置是否为`true`
   - 检查命令是否在`allowed-patterns`列表中，不在`blocked-patterns`列表中

2. **无法访问文件**
   - 检查应用程序是否有足够的文件系统权限
   - 检查`filemanager.root.directory`配置是否正确

3. **上传文件失败**
   - 检查文件大小是否超过`filemanager.max-file-size`限制
   - 检查文件扩展名是否在`allowed-extensions`列表中

## 许可证

[MIT License](LICENSE)

## 贡献

欢迎提交问题报告和功能请求，以及代码贡献。

## 更新日志

### 版本 1.0.0 (2023-07-15)
- 初始版本发布
- 实现文件管理功能
- 实现命令执行功能
- 实现系统监控功能