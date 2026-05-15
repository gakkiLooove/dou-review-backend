package com.doureview.search;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

@EnableDiscoveryClient
@MapperScan({
        "com.doureview.modules.search.mapper",
        "com.doureview.modules.content.mapper",
        "com.doureview.modules.review.mapper"
})
@SpringBootApplication(scanBasePackages = {
        "com.doureview.search",
        "com.doureview.config",
        "com.doureview.common",
        "com.doureview.security",
        "com.doureview.events",
        "com.doureview.modules.search",
        "com.doureview.modules.content",
        "com.doureview.modules.review"
})
public class SearchServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(SearchServiceApplication.class, args);
    }
}
