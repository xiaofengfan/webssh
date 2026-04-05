-- 创建数据库
CREATE DATABASE IF NOT EXISTS server_monitor DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE server_monitor;

-- 创建用户表
CREATE TABLE IF NOT EXISTS users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(100) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    role VARCHAR(50) NOT NULL,
    enabled BOOLEAN DEFAULT TRUE,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 创建应用服务器表
CREATE TABLE IF NOT EXISTS sermon_app_server (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    description VARCHAR(500),
    server_type VARCHAR(50) NOT NULL,
    status VARCHAR(50) NOT NULL,
    host VARCHAR(255) NOT NULL,
    port INT,
    deploy_path VARCHAR(500),
    start_command VARCHAR(2000),
    stop_command VARCHAR(2000),
    restart_command VARCHAR(2000),
    status_command VARCHAR(2000),
    log_path VARCHAR(500),
    pid VARCHAR(50),
    auto_start BOOLEAN,
    auto_restart BOOLEAN,
    check_interval INT,
    max_restart_attempts INT,
    health_check_url VARCHAR(500),
    last_start_time DATETIME,
    last_stop_time DATETIME,
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    create_by VARCHAR(100),
    restart_count INT DEFAULT 0,
    last_error_message VARCHAR(1000),
    INDEX idx_status (status),
    INDEX idx_server_type (server_type),
    INDEX idx_host (host)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 创建监控日志表
CREATE TABLE IF NOT EXISTS sermon_monitor_log (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    server_id BIGINT NOT NULL,
    server_name VARCHAR(100),
    log_type VARCHAR(50) NOT NULL,
    log_level VARCHAR(50) NOT NULL,
    message VARCHAR(1000) NOT NULL,
    details VARCHAR(5000),
    old_status VARCHAR(50),
    new_status VARCHAR(50),
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_server_id (server_id),
    INDEX idx_create_time (create_time),
    INDEX idx_log_level (log_level),
    INDEX idx_log_type (log_type)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 创建命令历史表
CREATE TABLE IF NOT EXISTS sermon_command_history (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    command VARCHAR(2000) NOT NULL,
    result VARCHAR(10000),
    success BOOLEAN,
    execution_time DATETIME NOT NULL,
    username VARCHAR(100),
    INDEX idx_execution_time (execution_time),
    INDEX idx_username (username)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 创建命令别名表
CREATE TABLE IF NOT EXISTS sermon_command_alias (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    command VARCHAR(2000) NOT NULL,
    description VARCHAR(500),
    created_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    username VARCHAR(100),
    UNIQUE KEY uk_name (name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 创建服务器表
CREATE TABLE IF NOT EXISTS sermon_server (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    server_name VARCHAR(200) NOT NULL,
    server_code VARCHAR(100) NOT NULL UNIQUE,
    ip_address VARCHAR(100) NOT NULL,
    port INT DEFAULT 22,
    username VARCHAR(100),
    password VARCHAR(255),
    category VARCHAR(100),
    location VARCHAR(200),
    status VARCHAR(50) DEFAULT 'online',
    load_capacity INT,
    description TEXT,
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    version INT DEFAULT 1,
    INDEX idx_category (category),
    INDEX idx_status (status),
    INDEX idx_ip_address (ip_address)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 创建应用服务配置表
CREATE TABLE IF NOT EXISTS sermon_app_service (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    service_name VARCHAR(200) NOT NULL,
    service_code VARCHAR(100) NOT NULL UNIQUE,
    version VARCHAR(50),
    deploy_path VARCHAR(500),
    work_dir VARCHAR(500),
    owner VARCHAR(100),
    contact_info VARCHAR(200),
    description TEXT,
    cpu_threshold DECIMAL(5,2),
    memory_threshold DECIMAL(5,2),
    disk_threshold DECIMAL(5,2),
    health_check_interval INT DEFAULT 60,
    health_check_url VARCHAR(500),
    health_check_timeout INT DEFAULT 5000,
    enable_alert BOOLEAN DEFAULT FALSE,
    alert_level VARCHAR(20) DEFAULT 'medium',
    alert_recipients TEXT,
    enable_log_collection BOOLEAN DEFAULT FALSE,
    log_paths TEXT,
    log_patterns TEXT,
    command_type VARCHAR(20) DEFAULT 'standard',
    start_command TEXT,
    stop_command TEXT,
    restart_command TEXT,
    check_command TEXT,
    command_template TEXT,
    command_description TEXT,
    startup_timeout INT DEFAULT 120,
    stop_timeout INT DEFAULT 60,
    max_retries INT DEFAULT 3,
    retry_interval INT DEFAULT 30,
    auto_restart BOOLEAN DEFAULT FALSE,
    server_id BIGINT,
    category VARCHAR(100),
    status VARCHAR(50) DEFAULT 'stopped',
    sort_order INT DEFAULT 0,
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    last_run_time DATETIME,
    last_run_status VARCHAR(50),
    last_error TEXT,
    lock_version INT DEFAULT 1,
    config_version VARCHAR(100),
    INDEX idx_server_id (server_id),
    INDEX idx_category (category),
    INDEX idx_status (status),
    INDEX idx_service_code (service_code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 创建配置版本表
CREATE TABLE IF NOT EXISTS sermon_config_version (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    config_id BIGINT NOT NULL,
    config_type VARCHAR(50) NOT NULL,
    config_version VARCHAR(100) NOT NULL,
    config_snapshot LONGTEXT,
    change_type VARCHAR(20) NOT NULL,
    change_description TEXT,
    operator VARCHAR(100),
    operation_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    previous_version VARCHAR(100),
    INDEX idx_config_id_type (config_id, config_type),
    INDEX idx_operation_time (operation_time),
    INDEX idx_operator (operator)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 创建系统资源监控表
CREATE TABLE IF NOT EXISTS sermon_system_resource (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    cpu_usage DECIMAL(5,2),
    memory_usage DECIMAL(5,2),
    disk_usage DECIMAL(5,2),
    total_memory BIGINT,
    used_memory BIGINT,
    total_disk BIGINT,
    used_disk BIGINT,
    active_processes INT,
    timestamp DATETIME DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_timestamp (timestamp)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 创建守护日志表
CREATE TABLE IF NOT EXISTS sermon_daemon_log (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    service_id BIGINT,
    service_name VARCHAR(200),
    log_type VARCHAR(50) NOT NULL,
    log_level VARCHAR(50) NOT NULL,
    log_content TEXT,
    log_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    operator VARCHAR(100),
    result VARCHAR(50),
    error_message TEXT,
    duration BIGINT,
    ip_address VARCHAR(100),
    additional_info TEXT,
    INDEX idx_service_id (service_id),
    INDEX idx_log_type (log_type),
    INDEX idx_log_level (log_level),
    INDEX idx_log_time (log_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 插入默认管理员用户
INSERT INTO users (username, password, role) VALUES ('admin', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', 'ADMIN')
ON DUPLICATE KEY UPDATE username=username;