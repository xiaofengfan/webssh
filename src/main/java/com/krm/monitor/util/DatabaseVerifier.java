package com.krm.monitor.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.Statement;

public class DatabaseVerifier {

    public static void main(String[] args) {
        String url = "jdbc:mysql://localhost:3306/server_monitor?useUnicode=true&characterEncoding=utf8&useSSL=false&serverTimezone=Asia/Shanghai&allowPublicKeyRetrieval=true";
        String username = "root";
        String password = "root";
        
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            
            try (Connection conn = DriverManager.getConnection(url, username, password);
                 Statement stmt = conn.createStatement()) {
                
                System.out.println("=== 数据库连接成功 ===");
                System.out.println("数据库: server_monitor");
                System.out.println();
                
                ResultSet tables = stmt.executeQuery("SHOW TABLES");
                System.out.println("=== 数据库表列表 ===");
                while (tables.next()) {
                    String tableName = tables.getString(1);
                    System.out.println("- " + tableName);
                }
                System.out.println();
                
                System.out.println("=== 表结构详情 ===");
                String[] tableNames = {"users", "sermon_app_server", "sermon_monitor_log", "sermon_command_history", "sermon_command_alias"};
                for (String tableName : tableNames) {
                    System.out.println("\n表名: " + tableName);
                    ResultSet columns = stmt.executeQuery("DESCRIBE " + tableName);
                    System.out.println("字段名\t\t类型\t\t允许NULL\t键\t默认值");
                    System.out.println("------------------------------------------------------------");
                    while (columns.next()) {
                        String field = columns.getString("Field");
                        String type = columns.getString("Type");
                        String nullStr = columns.getString("Null");
                        String key = columns.getString("Key");
                        String defaultVal = columns.getString("Default");
                        System.out.printf("%-20s\t%-20s\t%-10s\t%-5s\t%s%n", field, type, nullStr, key, defaultVal);
                    }
                }
                
                System.out.println("\n=== 用户表数据 ===");
                ResultSet users = stmt.executeQuery("SELECT id, username, role, enabled FROM users");
                System.out.println("ID\t用户名\t\t角色\t\t启用");
                System.out.println("------------------------------------------------");
                while (users.next()) {
                    System.out.printf("%d\t%-15s\t%-10s\t%b%n", 
                        users.getInt("id"),
                        users.getString("username"),
                        users.getString("role"),
                        users.getBoolean("enabled"));
                }
                
                System.out.println("\n=== 验证完成 ===");
                
            }
        } catch (Exception e) {
            System.err.println("验证数据库失败: " + e.getMessage());
            e.printStackTrace();
            System.exit(1);
        }
    }
}