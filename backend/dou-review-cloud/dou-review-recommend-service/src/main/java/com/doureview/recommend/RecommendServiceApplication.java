package com.doureview.recommend;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

@EnableDiscoveryClient
@MapperScan({
        "com.doureview.modules.recommendation.mapper",
        "com.doureview.modules.content.mapper",
        "com.doureview.modules.review.mapper"
})
@SpringBootApplication(scanBasePackages = {
        "com.doureview.recommend",
        "com.doureview.config",
        "com.doureview.common",
        "com.doureview.security",
        "com.doureview.events",
        "com.doureview.modules.recommendation",
        "com.doureview.modules.content",
        "com.doureview.modules.review"
})
public class RecommendServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(RecommendServiceApplication.class, args);
    }
}
