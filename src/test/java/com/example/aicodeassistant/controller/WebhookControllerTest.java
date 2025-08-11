package com.example.aicodeassistant.controller;

import com.example.aicodeassistant.config.GitHubConfig;
import com.example.aicodeassistant.model.GitHubWebhookEvent;
import com.example.aicodeassistant.service.PRAnalysisService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.test.util.ReflectionTestUtils;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.*;

class WebhookControllerTest {

    private GitHubConfig gitHubConfig;
    private TestPRAnalysisService prAnalysisService;
    private WebhookController webhookController;
    private final String testSecret = "test-secret";

    // Test implementation of PRAnalysisService
    private static class TestPRAnalysisService extends PRAnalysisService {
        private boolean shouldThrowException = false;
        private int callCount = 0;

        public TestPRAnalysisService() {
            super(null, null, null); // Pass nulls since we won't use the actual dependencies
        }

        @Override
        public void analyzePullRequest(GitHubWebhookEvent event) {
            callCount++;
            if (shouldThrowException) {
                throw new RuntimeException("Service error");
            }
        }

        public void setShouldThrowException(boolean shouldThrowException) {
            this.shouldThrowException = shouldThrowException;
        }

        public int getCallCount() {
            return callCount;
        }

        public void resetCallCount() {
            callCount = 0;
        }
    }

    @BeforeEach
    void setUp() {
        gitHubConfig = new GitHubConfig();
        // Use reflection to set the private field
        ReflectionTestUtils.setField(gitHubConfig, "webhookSecret", testSecret);
        prAnalysisService = new TestPRAnalysisService();
        webhookController = new WebhookController(gitHubConfig, prAnalysisService);
    }

    @Test
    void testHealthEndpoint() {
        ResponseEntity<String> response = webhookController.health();
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals("Webhook endpoint is healthy", response.getBody());
    }

    @Test
    void testValidWebhookSignature() throws Exception {
        String payload = createTestPullRequestPayload("opened");
        String signature = generateSignature(payload, testSecret);
        
        ResponseEntity<String> response = webhookController.handleGitHubWebhook(signature, payload);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(1, prAnalysisService.getCallCount());
    }

    @Test
    void testInvalidWebhookSignature() {
        String payload = createTestPullRequestPayload("opened");
        String invalidSignature = "sha256=invalid";
        
        ResponseEntity<String> response = webhookController.handleGitHubWebhook(invalidSignature, payload);
        assertEquals(HttpStatus.UNAUTHORIZED, response.getStatusCode());
    }

    @Test
    void testSupportedActions() throws Exception {
        String[] supportedActions = {"opened", "synchronize", "reopened"};
        
        for (String action : supportedActions) {
            String payload = createTestPullRequestPayload(action);
            String signature = generateSignature(payload, testSecret);
            
            ResponseEntity<String> response = webhookController.handleGitHubWebhook(signature, payload);
            assertEquals(HttpStatus.OK, response.getStatusCode());
        }
        
        assertEquals(3, prAnalysisService.getCallCount());
    }

    @Test
    void testUnsupportedAction() throws Exception {
        String payload = createTestPullRequestPayload("closed");
        String signature = generateSignature(payload, testSecret);
        
        ResponseEntity<String> response = webhookController.handleGitHubWebhook(signature, payload);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(0, prAnalysisService.getCallCount());
    }

    @Test
    void testNonPullRequestEvent() throws Exception {
        String payload = createTestIssuePayload();
        String signature = generateSignature(payload, testSecret);
        
        ResponseEntity<String> response = webhookController.handleGitHubWebhook(signature, payload);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(0, prAnalysisService.getCallCount());
    }

    @Test
    void testMalformedPayload() throws Exception {
        String malformedPayload = "{invalid json}";
        String signature = generateSignature(malformedPayload, testSecret);
        
        ResponseEntity<String> response = webhookController.handleGitHubWebhook(signature, malformedPayload);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertTrue(response.getBody().contains("Event ignored - not a pull request"));
    }

    @Test
    void testServiceException() throws Exception {
        String payload = createTestPullRequestPayload("opened");
        String signature = generateSignature(payload, testSecret);
        
        prAnalysisService.setShouldThrowException(true);
        
        ResponseEntity<String> response = webhookController.handleGitHubWebhook(signature, payload);
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
    }

    private String generateSignature(String payload, String secret) throws Exception {
        Mac mac = Mac.getInstance("HmacSHA256");
        SecretKeySpec secretKeySpec = new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256");
        mac.init(secretKeySpec);
        byte[] hash = mac.doFinal(payload.getBytes(StandardCharsets.UTF_8));
        
        StringBuilder hexString = new StringBuilder();
        for (byte b : hash) {
            String hex = Integer.toHexString(0xff & b);
            if (hex.length() == 1) {
                hexString.append('0');
            }
            hexString.append(hex);
        }
        return "sha256=" + hexString.toString();
    }

    private String createTestPullRequestPayload(String action) {
        return String.format("{"
            + "\"action\": \"%s\","
            + "\"pull_request\": {"
            + "\"number\": 123,"
            + "\"title\": \"Test PR\","
            + "\"body\": \"Test description\","
            + "\"state\": \"open\","
            + "\"html_url\": \"https://github.com/test/repo/pull/123\","
            + "\"diff_url\": \"https://github.com/test/repo/pull/123.diff\","
            + "\"commits_url\": \"https://api.github.com/repos/test/repo/pulls/123/commits\","
            + "\"comments_url\": \"https://api.github.com/repos/test/repo/issues/123/comments\","
            + "\"head\": {"
            + "\"sha\": \"abc123\","
            + "\"ref\": \"feature-branch\""
            + "},"
            + "\"base\": {"
            + "\"sha\": \"def456\","
            + "\"ref\": \"main\""
            + "}"
            + "},"
            + "\"repository\": {"
            + "\"name\": \"repo\","
            + "\"full_name\": \"test/repo\","
            + "\"html_url\": \"https://github.com/test/repo\","
            + "\"owner\": {"
            + "\"login\": \"test\","
            + "\"avatar_url\": \"https://github.com/test.png\""
            + "}"
            + "}"
            + "}", action);
    }

    private String createTestIssuePayload() {
        return "{"
            + "\"action\": \"opened\","
            + "\"issue\": {"
            + "\"number\": 123,"
            + "\"title\": \"Test Issue\","
            + "\"body\": \"Test issue description\""
            + "},"
            + "\"repository\": {"
            + "\"name\": \"repo\","
            + "\"full_name\": \"test/repo\","
            + "\"owner\": {"
            + "\"login\": \"test\""
            + "}"
            + "}"
            + "}";
    }
}