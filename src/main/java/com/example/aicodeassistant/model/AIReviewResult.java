package com.example.aicodeassistant.model;

import java.util.List;

public class AIReviewResult {

    private String summary;
    private String detailedReview;
    private List<String> suggestions;
    private List<String> issues;
    private String formattedComment;

    public AIReviewResult() {}

    public AIReviewResult(String summary, String detailedReview, List<String> suggestions, List<String> issues) {
        this.summary = summary;
        this.detailedReview = detailedReview;
        this.suggestions = suggestions;
        this.issues = issues;
    }

    public String getSummary() {
        return summary;
    }

    public void setSummary(String summary) {
        this.summary = summary;
    }

    public String getDetailedReview() {
        return detailedReview;
    }

    public void setDetailedReview(String detailedReview) {
        this.detailedReview = detailedReview;
    }

    public List<String> getSuggestions() {
        return suggestions;
    }

    public void setSuggestions(List<String> suggestions) {
        this.suggestions = suggestions;
    }

    public List<String> getIssues() {
        return issues;
    }

    public void setIssues(List<String> issues) {
        this.issues = issues;
    }

    public String getFormattedComment() {
        return formattedComment;
    }

    public void setFormattedComment(String formattedComment) {
        this.formattedComment = formattedComment;
    }
}