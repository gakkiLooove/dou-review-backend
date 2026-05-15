package com.doureview.content;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

@EnableDiscoveryClient
@MapperScan("com.doureview.modules.content.mapper")
@SpringBootApplication(scanBasePackages = {
        "com.doureview.content",
        "com.doureview.config",
        "com.doureview.common",
        "com.doureview.security",
        "com.doureview.events",
        "com.doureview.modules.content"
})
public class ContentServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(ContentServiceApplication.class, args);
    }
}
