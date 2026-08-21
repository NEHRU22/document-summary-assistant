package com.example.demo.service;

import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

@Service
public class AiSummaryService {

    private final String apiKey = "AIzaSyA1paksRSbxk8pD1PBxS3q7iojT39UCz4s";

    @Value("${gemini.model:gemini-3.6-flash}")
    private String model;

    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;

    public AiSummaryService() {
        this.restTemplate = new RestTemplate();
        this.objectMapper = new ObjectMapper();
    }

    public SummaryResult generateSummary(
            String text,
            String length) throws Exception {

        // Validate API key
        if (apiKey == null
                || apiKey.isBlank()
                || apiKey.equals("YOUR_NEW_GEMINI_API_KEY")) {

            throw new IllegalStateException(
                    "Gemini API key is not configured."
            );
        }

        // Validate extracted text
        if (text == null || text.isBlank()) {

            throw new IllegalArgumentException(
                    "No text available for summarization."
            );
        }

        // Get summary instruction
        String instruction = getInstruction(length);

        /*
         * Prompt sent to Gemini
         */
        String prompt = """
                You are an intelligent document summarization assistant.

                Analyze the following document and create a useful summary.

                Summary requirement:
                %s

                Return the response in exactly this format:

                SUMMARY:
                <summary>

                KEY POINTS:
                - point 1
                - point 2
                - point 3

                IMPROVEMENT SUGGESTIONS:
                <suggestions>

                Document:
                %s
                """.formatted(
                instruction,
                text
        );

        /*
         * Gemini REST API URL
         */
        String url =
                "https://generativelanguage.googleapis.com/v1beta/models/"
                        + model
                        + ":generateContent?key="
                        + apiKey;

        /*
         * Create JSON request body.
         *
         * ObjectMapper is used to safely escape the prompt.
         */
        String requestBody = """
                {
                  "contents": [
                    {
                      "parts": [
                        {
                          "text": %s
                        }
                      ]
                    }
                  ]
                }
                """.formatted(
                objectMapper.writeValueAsString(prompt)
        );

        /*
         * HTTP headers
         */
        HttpHeaders headers = new HttpHeaders();

        headers.setContentType(
                MediaType.APPLICATION_JSON
        );

        /*
         * HTTP request
         */
        HttpEntity<String> request =
                new HttpEntity<>(
                        requestBody,
                        headers
                );

        /*
         * Call Gemini
         */
        ResponseEntity<String> response;

        try {

            response = restTemplate.exchange(
                    url,
                    HttpMethod.POST,
                    request,
                    String.class
            );

        } catch (Exception e) {

            throw new RuntimeException(
                    "Unable to connect to Gemini API: "
                            + e.getMessage(),
                    e
            );
        }

        /*
         * Check HTTP status
         */
        if (!response.getStatusCode().is2xxSuccessful()) {

            throw new RuntimeException(
                    "Gemini API returned HTTP status: "
                            + response.getStatusCode()
            );
        }

        /*
         * Check response body
         */
        if (response.getBody() == null
                || response.getBody().isBlank()) {

            throw new RuntimeException(
                    "Gemini returned an empty response."
            );
        }

        /*
         * Parse Gemini response
         */
        JsonNode root =
                objectMapper.readTree(
                        response.getBody()
                );

        JsonNode candidates =
                root.path("candidates");

        if (!candidates.isArray()
                || candidates.isEmpty()) {

            throw new RuntimeException(
                    "Gemini returned no candidates."
            );
        }

        JsonNode firstCandidate =
                candidates.get(0);

        JsonNode content =
                firstCandidate.path("content");

        JsonNode parts =
                content.path("parts");

        if (!parts.isArray()
                || parts.isEmpty()) {

            throw new RuntimeException(
                    "Gemini returned no text content."
            );
        }

        String result =
                parts
                        .get(0)
                        .path("text")
                        .asText();

        if (result == null
                || result.isBlank()) {

            throw new RuntimeException(
                    "Gemini returned an empty summary."
            );
        }

        /*
         * Convert Gemini response into our
         * SummaryResult object.
         */
        return parseResult(result);
    }

    /*
     * Controls summary length.
     */
    private String getInstruction(String length) {

        if (length == null
                || length.isBlank()) {

            length = "medium";
        }

        return switch (length.toLowerCase()) {

            case "short" ->
                    """
                    Create a very concise summary
                    in approximately 3-5 sentences.
                    Focus only on the most important information.
                    """;

            case "long" ->
                    """
                    Create a detailed summary covering
                    all important concepts, facts,
                    explanations and conclusions.
                    """;

            case "medium" ->
                    """
                    Create a balanced summary covering
                    the main ideas and important details.
                    """;

            default ->
                    """
                    Create a balanced summary covering
                    the main ideas and important details.
                    """;
        };
    }

    /*
     * Parse Gemini's formatted response.
     */
    private SummaryResult parseResult(String result) {

        String summary = "";

        List<String> keyPoints =
                new ArrayList<>();

        String suggestions = "";

        /*
         * Split at KEY POINTS
         */
        String[] sections =
                result.split(
                        "KEY POINTS:",
                        2
                );

        /*
         * Extract summary
         */
        if (sections.length > 0) {

            String summaryPart =
                    sections[0]
                            .replace(
                                    "SUMMARY:",
                                    ""
                            )
                            .trim();

            summary = summaryPart;
        }

        /*
         * Extract key points
         * and improvement suggestions.
         */
        if (sections.length > 1) {

            String remaining =
                    sections[1];

            String[] suggestionSections =
                    remaining.split(
                            "IMPROVEMENT SUGGESTIONS:",
                            2
                    );

            /*
             * Key points section
             */
            String pointsPart =
                    suggestionSections[0];

            for (String line :
                    pointsPart.split("\\r?\\n")) {

                line = line.trim();

                if (line.startsWith("-")) {

                    String point =
                            line.substring(1)
                                    .trim();

                    if (!point.isBlank()) {

                        keyPoints.add(point);
                    }
                }
            }

            /*
             * Improvement suggestions
             */
            if (suggestionSections.length > 1) {

                suggestions =
                        suggestionSections[1]
                                .trim();
            }
        }

        /*
         * Fallback if Gemini didn't follow
         * the requested format perfectly.
         */
        if (summary.isBlank()) {

            summary = result.trim();
        }

        return new SummaryResult(
                summary,
                keyPoints,
                suggestions
        );
    }

    /*
     * Response object returned to controller.
     */
    public record SummaryResult(
            String summary,
            List<String> keyPoints,
            String suggestions
    ) {
    }
}