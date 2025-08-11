package com.example.aicodeassistant.service;

import com.example.aicodeassistant.model.AIReviewResult;
import com.example.aicodeassistant.model.GitHubWebhookEvent;
import com.example.aicodeassistant.model.PullRequestFile;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class PRAnalysisService {

    private static final Logger logger = LoggerFactory.getLogger(PRAnalysisService.class);

    private final GitHubClientService gitHubClientService;
    private final AIReviewService aiReviewService;
    private final CommentFormatterService commentFormatterService;

    @Autowired
    public PRAnalysisService(GitHubClientService gitHubClientService,
                           AIReviewService aiReviewService,
                           CommentFormatterService commentFormatterService) {
        this.gitHubClientService = gitHubClientService;
        this.aiReviewService = aiReviewService;
        this.commentFormatterService = commentFormatterService;
    }

    @Async
    public void analyzePullRequest(GitHubWebhookEvent event) {
        GitHubWebhookEvent.PullRequest pr = event.getPullRequest();
        GitHubWebhookEvent.Repository repo = event.getRepository();
        String owner = repo.getOwner().getLogin();
        String repoName = repo.getName();
        Long prNumber = pr.getNumber();

        logger.info("Starting analysis for PR #{} in {}/{}", prNumber, owner, repoName);

        try {
            // Post initial welcome comment for new PRs
            if ("opened".equals(event.getAction())) {
                String welcomeComment = commentFormatterService.formatWelcomeComment();
                gitHubClientService.postComment(owner, repoName, prNumber, welcomeComment);
                logger.info("Posted welcome comment for PR #{}", prNumber);
            }

            // Fetch PR files and diff
            List<PullRequestFile> files = gitHubClientService.getPullRequestFiles(owner, repoName, prNumber);
            logger.info("Fetched {} files for PR #{}", files.size(), prNumber);

            if (files.isEmpty()) {
                logger.info("No files found for PR #{}, skipping analysis", prNumber);
                return;
            }

            // Filter out binary files and large files
            List<PullRequestFile> reviewableFiles = filterReviewableFiles(files);
            if (reviewableFiles.isEmpty()) {
                logger.info("No reviewable files found for PR #{}, skipping AI analysis", prNumber);
                String comment = "## 🤖 AI Code Review\n\n" +
                        "No reviewable code files found in this pull request. " +
                        "This might contain only binary files, documentation, or configuration files.";
                gitHubClientService.postComment(owner, repoName, prNumber, comment);
                return;
            }

            String diff = gitHubClientService.getPullRequestDiff(owner, repoName, prNumber);
            logger.info("Fetched diff for PR #{}, length: {} characters", prNumber, diff.length());

            // Perform AI review
            AIReviewResult reviewResult = aiReviewService.reviewPullRequest(
                    pr.getTitle(),
                    pr.getBody(),
                    reviewableFiles,
                    diff
            );

            // Format and post the review comment
            String formattedComment = commentFormatterService.formatReviewComment(reviewResult);
            gitHubClientService.postComment(owner, repoName, prNumber, formattedComment);

            logger.info("Successfully completed analysis and posted review for PR #{}", prNumber);

        } catch (Exception e) {
            logger.error("Error analyzing PR #{} in {}/{}", prNumber, owner, repoName, e);
            
            try {
                // Post error comment
                String errorComment = commentFormatterService.formatErrorComment(e.getMessage());
                gitHubClientService.postComment(owner, repoName, prNumber, errorComment);
            } catch (Exception commentError) {
                logger.error("Failed to post error comment for PR #{}", prNumber, commentError);
            }
        }
    }

    private List<PullRequestFile> filterReviewableFiles(List<PullRequestFile> files) {
        return files.stream()
                .filter(this::isReviewableFile)
                .filter(file -> file.getChanges() != null && file.getChanges() <= 1000) // Skip very large files
                .toList();
    }

    private boolean isReviewableFile(PullRequestFile file) {
        String filename = file.getFilename().toLowerCase();
        
        // Skip binary files
        if (isBinaryFile(filename)) {
            return false;
        }
        
        // Skip generated files
        if (isGeneratedFile(filename)) {
            return false;
        }
        
        // Skip deleted files
        if ("removed".equals(file.getStatus())) {
            return false;
        }
        
        return true;
    }

    private boolean isBinaryFile(String filename) {
        String[] binaryExtensions = {
                ".jpg", ".jpeg", ".png", ".gif", ".bmp", ".ico", ".svg",
                ".pdf", ".doc", ".docx", ".xls", ".xlsx", ".ppt", ".pptx",
                ".zip", ".tar", ".gz", ".rar", ".7z",
                ".exe", ".dll", ".so", ".dylib",
                ".jar", ".war", ".ear",
                ".mp3", ".mp4", ".avi", ".mov", ".wmv"
        };
        
        for (String ext : binaryExtensions) {
            if (filename.endsWith(ext)) {
                return true;
            }
        }
        return false;
    }

    private boolean isGeneratedFile(String filename) {
        return filename.contains("generated") ||
               filename.contains(".min.") ||
               filename.endsWith(".lock") ||
               filename.equals("package-lock.json") ||
               filename.equals("yarn.lock") ||
               filename.startsWith("target/") ||
               filename.startsWith("build/") ||
               filename.startsWith("dist/") ||
               filename.startsWith("node_modules/");
    }
}