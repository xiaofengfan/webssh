package com.krm.monitor.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.Statement;

public class DatabaseCreator {

    public static void main(String[] args) {
        String url = "jdbc:mysql://localhost:3306?useUnicode=true&characterEncoding=utf8&useSSL=false&serverTimezone=Asia/Shanghai&allowPublicKeyRetrieval=true";
        String username = "root";
        String password = "root";
        
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            
            try (Connection conn = DriverManager.getConnection(url, username, password);
                 Statement stmt = conn.createStatement()) {
                
                String createDatabaseSql = "CREATE DATABASE IF NOT EXISTS server_monitor DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci";
                stmt.execute(createDatabaseSql);
                System.out.println("数据库 'server_monitor' 创建成功！");
                
                String useDatabaseSql = "USE server_monitor";
                stmt.execute(useDatabaseSql);
                
                String createUsersTable = "CREATE TABLE IF NOT EXISTS users (" +
                    "id BIGINT AUTO_INCREMENT PRIMARY KEY," +
                    "username VARCHAR(100) NOT NULL UNIQUE," +
                    "password VARCHAR(255) NOT NULL," +
                    "role VARCHAR(50) NOT NULL," +
                    "enabled BOOLEAN DEFAULT TRUE," +
                    "created_at DATETIME DEFAULT CURRENT_TIMESTAMP" +
                    ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci";
                stmt.execute(createUsersTable);
                System.out.println("表 'users' 创建成功！");
                
                String insertAdmin = "INSERT INTO users (username, password, role) VALUES ('admin', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', 'ADMIN') " +
                    "ON DUPLICATE KEY UPDATE username=username";
                stmt.execute(insertAdmin);
                System.out.println("默认管理员用户创建成功！");
                
                System.out.println("\n数据库初始化完成！");
                System.out.println("数据库名: server_monitor");
                System.out.println("默认用户名: admin");
                System.out.println("默认密码: admin123");
                
            }
        } catch (Exception e) {
            System.err.println("创建数据库失败: " + e.getMessage());
            e.printStackTrace();
            System.exit(1);
        }
    }
}