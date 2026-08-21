package com.example.demo.dto;

import java.util.List;

public class SummaryResponse {

    private String summary;
    private List<String> keyPoints;
    private String suggestions;
    private String extractedText;

    public SummaryResponse() {
    }

    public SummaryResponse(
            String summary,
            List<String> keyPoints,
            String suggestions,
            String extractedText) {

        this.summary = summary;
        this.keyPoints = keyPoints;
        this.suggestions = suggestions;
        this.extractedText = extractedText;
    }

    public String getSummary() {
        return summary;
    }

    public void setSummary(String summary) {
        this.summary = summary;
    }

    public List<String> getKeyPoints() {
        return keyPoints;
    }

    public void setKeyPoints(List<String> keyPoints) {
        this.keyPoints = keyPoints;
    }

    public String getSuggestions() {
        return suggestions;
    }

    public void setSuggestions(String suggestions) {
        this.suggestions = suggestions;
    }

    public String getExtractedText() {
        return extractedText;
    }

    public void setExtractedText(String extractedText) {
        this.extractedText = extractedText;
    }
}