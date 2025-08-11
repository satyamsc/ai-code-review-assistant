package com.example.aicodeassistant.config;

import okhttp3.OkHttpClient;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Duration;

@Configuration
public class GitHubConfig {

    @Value("${github.token}")
    private String githubToken;

    @Value("${github.webhookSecret}")
    private String webhookSecret;

    @Bean
    public OkHttpClient okHttpClient() {
        return new OkHttpClient.Builder()
                .connectTimeout(Duration.ofSeconds(30))
                .readTimeout(Duration.ofSeconds(60))
                .writeTimeout(Duration.ofSeconds(60))
                .build();
    }

    public String getGithubToken() {
        return githubToken;
    }

    public String getWebhookSecret() {
        return webhookSecret;
    }
}