package com.example.aicodeassistant.service;

import com.example.aicodeassistant.model.AIReviewResult;
import com.example.aicodeassistant.model.PullRequestFile;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.ChatClient;
import org.springframework.ai.chat.ChatResponse;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.chat.prompt.PromptTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class AIReviewService {

    private static final Logger logger = LoggerFactory.getLogger(AIReviewService.class);
    private static final int MAX_DIFF_LENGTH = 8000; // Limit diff size for AI processing

    private final ChatClient chatClient;

    @Autowired
    public AIReviewService(ChatClient chatClient) {
        this.chatClient = chatClient;
    }

    public AIReviewResult reviewPullRequest(String prTitle, String prDescription, 
                                          List<PullRequestFile> files, String diff) {
        try {
            logger.info("Starting AI review for PR: {}", prTitle);
            
            // Generate summary
            String summary = generateSummary(prTitle, prDescription, files, diff);
            
            // Generate detailed review
            String detailedReview = generateDetailedReview(prTitle, prDescription, files, diff);
            
            AIReviewResult result = new AIReviewResult();
            result.setSummary(summary);
            result.setDetailedReview(detailedReview);
            
            logger.info("AI review completed successfully");
            return result;
            
        } catch (Exception e) {
            logger.error("Error during AI review", e);
            return createErrorResult(e.getMessage());
        }
    }

    private String generateSummary(String prTitle, String prDescription, 
                                 List<PullRequestFile> files, String diff) throws IOException {
        String template = loadPromptTemplate("summarize-changes.txt");
        
        Map<String, Object> variables = Map.of(
            "prTitle", prTitle != null ? prTitle : "No title",
            "prDescription", prDescription != null ? prDescription : "No description",
            "fileCount", files.size(),
            "changedFiles", formatFileList(files),
            "diff", truncateDiff(diff)
        );
        
        PromptTemplate promptTemplate = new PromptTemplate(template, variables);
        Prompt prompt = promptTemplate.create();
        
        ChatResponse response = chatClient.call(prompt);
        return response.getResult().getOutput().getContent();
    }

    private String generateDetailedReview(String prTitle, String prDescription, 
                                        List<PullRequestFile> files, String diff) throws IOException {
        String template = loadPromptTemplate("review-code.txt");
        
        Map<String, Object> variables = Map.of(
            "prTitle", prTitle != null ? prTitle : "No title",
            "prDescription", prDescription != null ? prDescription : "No description",
            "fileCount", files.size(),
            "changedFiles", formatFileList(files),
            "diff", truncateDiff(diff)
        );
        
        PromptTemplate promptTemplate = new PromptTemplate(template, variables);
        Prompt prompt = promptTemplate.create();
        
        ChatResponse response = chatClient.call(prompt);
        return response.getResult().getOutput().getContent();
    }

    private String loadPromptTemplate(String filename) throws IOException {
        ClassPathResource resource = new ClassPathResource("prompts/" + filename);
        return resource.getContentAsString(StandardCharsets.UTF_8);
    }

    private String formatFileList(List<PullRequestFile> files) {
        return files.stream()
                .map(file -> String.format("- %s (%s, +%d/-%d)", 
                    file.getFilename(), 
                    file.getStatus(),
                    file.getAdditions() != null ? file.getAdditions() : 0,
                    file.getDeletions() != null ? file.getDeletions() : 0))
                .collect(Collectors.joining("\n"));
    }

    private String truncateDiff(String diff) {
        if (diff == null) {
            return "No diff available";
        }
        
        if (diff.length() <= MAX_DIFF_LENGTH) {
            return diff;
        }
        
        return diff.substring(0, MAX_DIFF_LENGTH) + "\n\n... (diff truncated for AI processing)";
    }

    private AIReviewResult createErrorResult(String errorMessage) {
        AIReviewResult result = new AIReviewResult();
        result.setSummary("Error occurred during AI review: " + errorMessage);
        result.setDetailedReview("Unable to complete detailed review due to error.");
        return result;
    }
}