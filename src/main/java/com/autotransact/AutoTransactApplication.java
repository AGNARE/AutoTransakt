package com.autotransact;

import com.autotransact.config.AppProperties;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.retry.annotation.EnableRetry;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
@EnableAsync
@EnableRetry
@EnableCaching
@EnableConfigurationProperties(AppProperties.class)
public class AutoTransactApplication {

    public static void main(String[] args) {
        SpringApplication.run(AutoTransactApplication.class, args);
    }
}
