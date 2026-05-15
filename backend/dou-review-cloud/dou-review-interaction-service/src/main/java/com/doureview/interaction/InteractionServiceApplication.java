package com.doureview.interaction;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

@EnableDiscoveryClient
@MapperScan({
        "com.doureview.modules.interaction.mapper",
        "com.doureview.modules.review.mapper",
        "com.doureview.modules.auth.mapper",
        "com.doureview.modules.moderation.mapper",
        "com.doureview.modules.notification.mapper"
})
@SpringBootApplication(scanBasePackages = {
        "com.doureview.interaction",
        "com.doureview.config",
        "com.doureview.common",
        "com.doureview.security",
        "com.doureview.events",
        "com.doureview.modules.interaction",
        "com.doureview.modules.review",
        "com.doureview.modules.auth",
        "com.doureview.modules.moderation",
        "com.doureview.modules.notification"
})
public class InteractionServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(InteractionServiceApplication.class, args);
    }
}
