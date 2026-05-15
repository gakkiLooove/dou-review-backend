package com.doureview.review;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

@EnableDiscoveryClient
@MapperScan({
        "com.doureview.modules.review.mapper",
        "com.doureview.modules.content.mapper",
        "com.doureview.modules.auth.mapper",
        "com.doureview.modules.moderation.mapper",
        "com.doureview.modules.notification.mapper"
})
@SpringBootApplication(scanBasePackages = {
        "com.doureview.review",
        "com.doureview.config",
        "com.doureview.common",
        "com.doureview.security",
        "com.doureview.events",
        "com.doureview.modules.review",
        "com.doureview.modules.content",
        "com.doureview.modules.auth",
        "com.doureview.modules.moderation",
        "com.doureview.modules.notification"
})
public class ReviewServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(ReviewServiceApplication.class, args);
    }
}
