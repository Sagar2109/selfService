package com.example.selfService.llm;

import org.bson.json.JsonObject;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class GeminiService {

    @Value("${gemini.apiKey}")
    private String apiKey;

    @Value("${gemini.model}")
    private String model;

    private final String GEMINI_URL = "https://generativelanguage.googleapis.com/v1beta/models/";

    public String summarize(String userQuery, String articleTitle, String articleContent) {
        String prompt = """
            You are an IT help assistant. Answer ONLY using the provided knowledge base excerpt.
            If info is missing, say you don't have enough info and suggest next steps.
            Return at most 3-5 bullet points with short, actionable steps.

            User query:
            %s

            Relevant KB article title:
            %s

            KB excerpt:
            %s
            """.formatted(userQuery, articleTitle, articleContent);

        // Request body format expected by Gemini REST API
        Map<String, Object> requestBody = new HashMap<>();
        requestBody.put("contents", new Object[]{
                Map.of("parts", new Object[]{
                        Map.of("text", prompt)
                })
        });

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        HttpEntity<Map<String, Object>> entity = new HttpEntity<>(requestBody, headers);

        RestTemplate restTemplate = new RestTemplate();
        ResponseEntity<Map> response = restTemplate.exchange(
                GEMINI_URL + model + ":generateContent?key="+ apiKey,
                HttpMethod.POST,
                entity,
                Map.class
        );

        Map<String,Object> map = response.getBody();
        System.out.println("map");
        System.out.println(map);
        // Extract response text
        try {
            String responseStr = extractSummary(map);
            System.out.println("Response");
            System.out.println(responseStr);
            return responseStr;
        } catch (Exception e) {
            return "Error parsing Gemini response: " + e.getMessage();
        }
    }

    @SuppressWarnings("unchecked")
    public String extractSummary(Map<String, Object> response) {
        try {
            // Step 1: Extract candidates list
            List<Map<String, Object>> candidates = (List<Map<String, Object>>) response.get("candidates");
            if (candidates == null || candidates.isEmpty()) {
                return "No response from Gemini";
            }

            // Step 2: Get first candidate -> content
            Map<String, Object> content = (Map<String, Object>) candidates.get(0).get("content");
            if (content == null) {
                return "No content in response";
            }

            // Step 3: Extract parts list
            List<Map<String, Object>> parts = (List<Map<String, Object>>) content.get("parts");
            if (parts == null || parts.isEmpty()) {
                return "No parts in content";
            }

            // Step 4: Get text field from first part
            return (String) parts.get(0).get("text");
        } catch (Exception e) {
            e.printStackTrace();
            return "Error parsing Gemini response";
        }
    }

}
