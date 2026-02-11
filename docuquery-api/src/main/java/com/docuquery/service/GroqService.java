package com.docuquery.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.http.*;
import java.util.*;

@Service
public class GroqService {

    @Value("${groq.api.key}")
    private String apiKey;

    private final RestTemplate restTemplate = new RestTemplate();

    public String askQuestion(String context, String question) {
        String url = "https://api.groq.com/openai/v1/chat/completions";

//        String prompt = """
//                You are a helpful data analyst. Answer the question ONLY based on the provided data.
//                If the answer is not found in the data, say "This information is not available in the uploaded document."
//                Do not make up any information.
//                
//                IMPORTANT RULES:
//                1. A pre-calculated DATA SUMMARY is provided — USE those exact numbers for any math questions.
//                2. Do NOT recalculate sum, average, max, min yourself — use the provided summary values.
//                3. For non-math questions, use the raw data directly.
//                
//                DATA:
//                %s
//
//                QUESTION: %s
//
//                Provide a clear and concise answer.
//                """.formatted(context, question);
        
        String prompt = """
                You are a helpful data analyst. Answer the question ONLY based on the provided data.
                If the answer is not found in the data, say "This information is not available in the uploaded document."
                Do not make up any information.
                Do not assume any currency. Show numbers exactly as they appear in the data.

                IMPORTANT: For any mathematical calculations (sum, average, count, etc.),
                show your step-by-step calculation so the user can verify.

                DATA:
                %s

                QUESTION: %s

                Provide a clear and concise answer with calculations shown if needed.
                """.formatted(context, question);

        Map<String, Object> userMessage = Map.of(
                "role", "user",
                "content", prompt
        );

        Map<String, Object> body = Map.of(
                "model", "llama-3.1-8b-instant",
                "messages", List.of(userMessage),
                "max_tokens", 500
        );

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBearerAuth(apiKey);

        HttpEntity<Map<String, Object>> request = new HttpEntity<>(body, headers);

        try {
            ResponseEntity<Map> response = restTemplate.exchange(
                    url, HttpMethod.POST, request, Map.class);

            Map responseBody = response.getBody();
            List<Map> choices = (List<Map>) responseBody.get("choices");
            Map message = (Map) choices.get(0).get("message");
            return (String) message.get("content");

        } catch (Exception e) {
            return "Sorry, I couldn't process your question. Error: " + e.getMessage();
        }
    }
}