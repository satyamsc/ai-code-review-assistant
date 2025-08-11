package com.example.aicodeassistant.service;

import com.example.aicodeassistant.config.GitHubConfig;
import com.example.aicodeassistant.model.PullRequestFile;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import okhttp3.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.util.List;
import java.util.Map;

@Service
public class GitHubClientService {

    private static final Logger logger = LoggerFactory.getLogger(GitHubClientService.class);
    private static final String GITHUB_API_BASE = "https://api.github.com";
    private static final MediaType JSON = MediaType.get("application/json; charset=utf-8");

    private final OkHttpClient httpClient;
    private final GitHubConfig gitHubConfig;
    private final ObjectMapper objectMapper;

    @Autowired
    public GitHubClientService(OkHttpClient httpClient, GitHubConfig gitHubConfig) {
        this.httpClient = httpClient;
        this.gitHubConfig = gitHubConfig;
        this.objectMapper = new ObjectMapper();
    }

    public List<PullRequestFile> getPullRequestFiles(String owner, String repo, Long prNumber) throws IOException {
        String url = String.format("%s/repos/%s/%s/pulls/%d/files", GITHUB_API_BASE, owner, repo, prNumber);
        
        Request request = new Request.Builder()
                .url(url)
                .header("Authorization", "Bearer " + gitHubConfig.getGithubToken())
                .header("Accept", "application/vnd.github.v3+json")
                .header("X-GitHub-Api-Version", "2022-11-28")
                .build();

        try (Response response = httpClient.newCall(request).execute()) {
            if (!response.isSuccessful()) {
                throw new IOException("Failed to fetch PR files: " + response.code() + " " + response.message());
            }

            String responseBody = response.body().string();
            return objectMapper.readValue(responseBody, new TypeReference<List<PullRequestFile>>() {});
        }
    }

    public String getPullRequestDiff(String owner, String repo, Long prNumber) throws IOException {
        String url = String.format("%s/repos/%s/%s/pulls/%d", GITHUB_API_BASE, owner, repo, prNumber);
        
        Request request = new Request.Builder()
                .url(url)
                .header("Authorization", "Bearer " + gitHubConfig.getGithubToken())
                .header("Accept", "application/vnd.github.v3.diff")
                .header("X-GitHub-Api-Version", "2022-11-28")
                .build();

        try (Response response = httpClient.newCall(request).execute()) {
            if (!response.isSuccessful()) {
                throw new IOException("Failed to fetch PR diff: " + response.code() + " " + response.message());
            }

            return response.body().string();
        }
    }

    public void postComment(String owner, String repo, Long prNumber, String comment) throws IOException {
        String url = String.format("%s/repos/%s/%s/issues/%d/comments", GITHUB_API_BASE, owner, repo, prNumber);
        
        Map<String, String> commentBody = Map.of("body", comment);
        String jsonBody = objectMapper.writeValueAsString(commentBody);
        
        RequestBody body = RequestBody.create(jsonBody, JSON);
        Request request = new Request.Builder()
                .url(url)
                .post(body)
                .header("Authorization", "Bearer " + gitHubConfig.getGithubToken())
                .header("Accept", "application/vnd.github.v3+json")
                .header("X-GitHub-Api-Version", "2022-11-28")
                .build();

        try (Response response = httpClient.newCall(request).execute()) {
            if (!response.isSuccessful()) {
                throw new IOException("Failed to post comment: " + response.code() + " " + response.message());
            }
            logger.info("Successfully posted comment to PR {}/{}/#{}", owner, repo, prNumber);
        }
    }

    public String getFileContent(String owner, String repo, String path, String ref) throws IOException {
        String url = String.format("%s/repos/%s/%s/contents/%s?ref=%s", GITHUB_API_BASE, owner, repo, path, ref);
        
        Request request = new Request.Builder()
                .url(url)
                .header("Authorization", "Bearer " + gitHubConfig.getGithubToken())
                .header("Accept", "application/vnd.github.v3.raw")
                .header("X-GitHub-Api-Version", "2022-11-28")
                .build();

        try (Response response = httpClient.newCall(request).execute()) {
            if (!response.isSuccessful()) {
                if (response.code() == 404) {
                    return null; // File not found
                }
                throw new IOException("Failed to fetch file content: " + response.code() + " " + response.message());
            }

            return response.body().string();
        }
    }
}