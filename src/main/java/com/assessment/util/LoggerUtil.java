package com.assessment.util;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;
import java.util.HashMap;
import java.util.Map;

@Component
public class LoggerUtil {

    private final RestTemplate restTemplate = new RestTemplate();
    private final String LOG_URL = "http://20.207.122.201/evaluation-service/logs";

    // This pulls the token from application.properties
    @Value("${affordmed.auth.token}")
    private String authToken;

    public void log(String stack, String level, String pkg, String message) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        // Ensure the token is not null before sending
        if (authToken != null && !authToken.isEmpty()) {
            headers.setBearerAuth(authToken);
        }

        Map<String, String> body = new HashMap<>();
        body.put("stack", stack);
        body.put("level", level);
        body.put("package", pkg);
        body.put("message", message);

        HttpEntity<Map<String, String>> request = new HttpEntity<>(body, headers);

        try {
            restTemplate.postForEntity(LOG_URL, request, String.class);
        } catch (Exception e) {
            // Prevents logging failure from affecting the main flow
            System.err.println("Logging API failed: " + e.getMessage());
        }
    }
}