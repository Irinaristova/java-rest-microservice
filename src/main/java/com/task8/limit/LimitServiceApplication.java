package com.task8.limit;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

@SpringBootApplication
public class LimitServiceApplication {
    public static void main(String[] args) {
        SpringApplication.run(LimitServiceApplication.class, args);
        System.out.println("=".repeat(60));
        System.out.println("Limit Service started on port 8083");
        System.out.println("=".repeat(60));
    }
}