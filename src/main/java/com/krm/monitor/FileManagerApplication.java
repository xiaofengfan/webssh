package com.krm.monitor;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.boot.web.servlet.support.SpringBootServletInitializer;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * 文件管理器应用程序主类
 */
@SpringBootApplication
@EnableScheduling
@EnableAsync
public class FileManagerApplication extends SpringBootServletInitializer {

    @Override
    protected SpringApplicationBuilder configure(SpringApplicationBuilder application) {
        return application.sources(FileManagerApplication.class);
    }

    public static void main(String[] args) {
        SpringApplication.run(FileManagerApplication.class, args);
    }
}