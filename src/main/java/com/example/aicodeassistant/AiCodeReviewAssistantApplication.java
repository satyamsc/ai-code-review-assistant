package com.example.aicodeassistant;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;

@SpringBootApplication
@EnableAsync
public class AiCodeReviewAssistantApplication {

    public static void main(String[] args) {
        SpringApplication.run(AiCodeReviewAssistantApplication.class, args);
    }
}