// src/main/java/com/example/app/ChallengeService.java
package com.example.demo;

import com.example.demo.dto.FinalQueryRequest;
import com.example.demo.dto.GenerateWebhookRequest;
import com.example.demo.dto.GenerateWebhookResponse;
import com.example.demo.sql.SqlQueries;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

@Service
public class ChallengeService {
    private final RestTemplate restTemplate;

    public ChallengeService(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    public GenerateWebhookResponse generateWebhook() {
        String url = "https://bfhldevapigw.healthrx.co.in/hiring/generateWebhook/JAVA";

        GenerateWebhookRequest body = new GenerateWebhookRequest(
                "John Doe",
                "22BCE3221",          // <-- your reg no (odd -> Q1)
                "john@example.com"
        );

        ResponseEntity<GenerateWebhookResponse> res =
                restTemplate.postForEntity(url, body, GenerateWebhookResponse.class);

        if (!res.getStatusCode().is2xxSuccessful() || res.getBody() == null) {
            throw new RuntimeException("Failed to generate webhook: " + res.getStatusCode());
        }

        return res.getBody();
    }

    public void submitFinalQuery(String accessToken, String finalQuery) {
        String url = "https://bfhldevapigw.healthrx.co.in/hiring/testWebhook/JAVA";

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        // The instruction says: "Use JWT in Authorization header".
        // Many APIs accept plain token; some require "Bearer <token>".
        // Start with plain token; if you get 401, add "Bearer " prefix.
        headers.set("Authorization", accessToken);
        // If needed, comment previous line and use:
        // headers.setBearerAuth(accessToken);

        HttpEntity<FinalQueryRequest> req =
                new HttpEntity<>(new FinalQueryRequest(finalQuery), headers);

        ResponseEntity<String> res = restTemplate.postForEntity(url, req, String.class);

        if (!res.getStatusCode().is2xxSuccessful()) {
            throw new RuntimeException("Submit failed: " + res.getStatusCode() + " body=" + res.getBody());
        }

        System.out.println("Submit OK: " + res.getBody());
    }

    public void runFlow() {
        // 1) Get webhook + token
        GenerateWebhookResponse meta = generateWebhook();
        System.out.println("Webhook: " + meta.getWebhook());
        System.out.println("AccessToken (JWT): " + meta.getAccessToken());

        // 2) Solve SQL (Question 1) — use the Postgres string by default
        String finalQuery = SqlQueries.FINAL_QUERY_POSTGRES;

        // 3) Submit
        submitFinalQuery(meta.getAccessToken(), finalQuery);
    }
}
