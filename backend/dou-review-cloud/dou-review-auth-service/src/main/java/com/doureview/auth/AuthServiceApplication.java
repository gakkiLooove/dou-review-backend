package com.doureview.auth;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

@EnableDiscoveryClient
@MapperScan("com.doureview.modules.auth.mapper")
@SpringBootApplication(scanBasePackages = {
        "com.doureview.auth",
        "com.doureview.config",
        "com.doureview.common",
        "com.doureview.security",
        "com.doureview.modules.auth"
})
public class AuthServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(AuthServiceApplication.class, args);
    }
}
