package com.example.demo.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.ArrayList;
import java.util.List;

@Service
public class AiSummaryService {

    @Value("AIzaSyA1paksRSbxk8pD1PBxS3q7iojT39UCz4s")
    private String apiKey;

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

        if (apiKey == null || apiKey.isBlank()) {
            throw new IllegalStateException(
                    "Gemini API key is not configured");
        }

        if (text == null || text.isBlank()) {
            throw new IllegalArgumentException(
                    "No text available for summarization");
        }

        String instruction = getInstruction(length);

        String prompt = """
                You are an intelligent document summarization assistant.

                Analyze the following document.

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
                """.formatted(instruction, text);

        String url =
                "https://generativelanguage.googleapis.com/v1beta/models/"
                        + model
                        + ":generateContent?key="
                        + apiKey;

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
                        objectMapper.writeValueAsString(prompt));

        HttpHeaders headers = new HttpHeaders();

        headers.setContentType(MediaType.APPLICATION_JSON);

        HttpEntity<String> request =
                new HttpEntity<>(requestBody, headers);

        ResponseEntity<String> response =
                restTemplate.exchange(
                        url,
                        HttpMethod.POST,
                        request,
                        String.class);

        if (!response.getStatusCode().is2xxSuccessful()) {
            throw new RuntimeException(
                    "Gemini API error: "
                            + response.getStatusCode());
        }

        JsonNode root =
                objectMapper.readTree(response.getBody());

        JsonNode candidates =
                root.path("candidates");

        if (!candidates.isArray()
                || candidates.isEmpty()) {

            throw new RuntimeException(
                    "Gemini returned no response");
        }

        String result =
                candidates
                        .get(0)
                        .path("content")
                        .path("parts")
                        .get(0)
                        .path("text")
                        .asText();

        return parseResult(result);
    }

    private String getInstruction(String length) {

        if (length == null) {
            length = "medium";
        }

        return switch (length.toLowerCase()) {

            case "short" ->
                    "Create a very concise summary in about 3-5 sentences.";

            case "long" ->
                    "Create a detailed summary covering all important concepts, facts and conclusions.";

            default ->
                    "Create a balanced summary covering the main ideas and important details.";
        };
    }

    private SummaryResult parseResult(String result) {

        String summary = "";
        List<String> keyPoints = new ArrayList<>();
        String suggestions = "";

        String[] sections =
                result.split(
                        "KEY POINTS:",
                        2);

        if (sections.length > 0) {

            String summaryPart =
                    sections[0]
                            .replace("SUMMARY:", "")
                            .trim();

            summary = summaryPart;
        }

        if (sections.length > 1) {

            String remaining =
                    sections[1];

            String[] suggestionSections =
                    remaining.split(
                            "IMPROVEMENT SUGGESTIONS:",
                            2);

            String pointsPart =
                    suggestionSections[0];

            for (String line :
                    pointsPart.split("\\r?\\n")) {

                line = line.trim();

                if (line.startsWith("-")) {
                    keyPoints.add(
                            line.substring(1).trim());
                }
            }

            if (suggestionSections.length > 1) {

                suggestions =
                        suggestionSections[1].trim();
            }
        }

        return new SummaryResult(
                summary,
                keyPoints,
                suggestions);
    }

    public record SummaryResult(
            String summary,
            List<String> keyPoints,
            String suggestions) {
    }
}