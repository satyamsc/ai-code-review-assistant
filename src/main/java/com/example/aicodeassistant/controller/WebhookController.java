package com.example.aicodeassistant.controller;

import com.example.aicodeassistant.config.GitHubConfig;
import com.example.aicodeassistant.model.GitHubWebhookEvent;
import com.example.aicodeassistant.service.PRAnalysisService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.util.Set;

@RestController
@RequestMapping("/webhook")
public class WebhookController {

    private static final Logger logger = LoggerFactory.getLogger(WebhookController.class);
    private static final Set<String> SUPPORTED_ACTIONS = Set.of("opened", "reopened", "synchronize");
    private static final String HMAC_SHA256 = "HmacSHA256";

    private final GitHubConfig gitHubConfig;
    private final PRAnalysisService prAnalysisService;

    @Autowired
    public WebhookController(GitHubConfig gitHubConfig, PRAnalysisService prAnalysisService) {
        this.gitHubConfig = gitHubConfig;
        this.prAnalysisService = prAnalysisService;
    }

    @PostMapping("/github")
    public ResponseEntity<String> handleGitHubWebhook(
            @RequestHeader("X-Hub-Signature-256") String signature,
            @RequestBody String payload) {
        
        logger.info("Received GitHub webhook event");
        
        try {
            // Validate webhook signature
            if (!isValidSignature(payload, signature)) {
                logger.warn("Invalid webhook signature");
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Invalid signature");
            }

            // Parse the webhook event
            GitHubWebhookEvent event = parseWebhookEvent(payload);
            
            if (event == null || event.getPullRequest() == null) {
                logger.info("Event is not a pull request event, ignoring");
                return ResponseEntity.ok("Event ignored - not a pull request");
            }

            String action = event.getAction();
            if (!SUPPORTED_ACTIONS.contains(action)) {
                logger.info("Unsupported action: {}, ignoring", action);
                return ResponseEntity.ok("Event ignored - unsupported action: " + action);
            }

            logger.info("Processing PR {} action: {}", event.getPullRequest().getNumber(), action);
            
            // Process the pull request asynchronously
            prAnalysisService.analyzePullRequest(event);
            
            return ResponseEntity.ok("Webhook processed successfully");
            
        } catch (Exception e) {
            logger.error("Error processing webhook", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error processing webhook: " + e.getMessage());
        }
    }

    private boolean isValidSignature(String payload, String signature) {
        try {
            String expectedSignature = calculateSignature(payload, gitHubConfig.getWebhookSecret());
            return signature.equals(expectedSignature);
        } catch (Exception e) {
            logger.error("Error validating signature", e);
            return false;
        }
    }

    private String calculateSignature(String payload, String secret) 
            throws NoSuchAlgorithmException, InvalidKeyException {
        Mac mac = Mac.getInstance(HMAC_SHA256);
        SecretKeySpec secretKeySpec = new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), HMAC_SHA256);
        mac.init(secretKeySpec);
        byte[] hash = mac.doFinal(payload.getBytes(StandardCharsets.UTF_8));
        
        StringBuilder hexString = new StringBuilder("sha256=");
        for (byte b : hash) {
            String hex = Integer.toHexString(0xff & b);
            if (hex.length() == 1) {
                hexString.append('0');
            }
            hexString.append(hex);
        }
        return hexString.toString();
    }

    private GitHubWebhookEvent parseWebhookEvent(String payload) {
        try {
            return com.fasterxml.jackson.databind.ObjectMapper.class
                    .getDeclaredConstructor()
                    .newInstance()
                    .readValue(payload, GitHubWebhookEvent.class);
        } catch (Exception e) {
            logger.error("Error parsing webhook payload", e);
            return null;
        }
    }

    @GetMapping("/health")
    public ResponseEntity<String> health() {
        return ResponseEntity.ok("Webhook endpoint is healthy");
    }
}