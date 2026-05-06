package com.assessment.controller;

import com.assessment.service.NotificationService;
import com.assessment.util.LoggerUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestTemplate;
import java.util.*;

@RestController
public class NotificationController {

    @Autowired
    private NotificationService notificationService;

    @Autowired
    private LoggerUtil logger;

    @Value("${affordmed.auth.token}")
    private String authToken;

    private final String NOTIF_URL = "http://20.207.122.201/evaluation-service/notifications";
    private final RestTemplate restTemplate = new RestTemplate();

    @GetMapping("/priority-notifications")
    public ResponseEntity<List<Map<String, Object>>> getPriorityNotifs() {
        try {
            // 1. Set up Auth Headers
            HttpHeaders headers = new HttpHeaders();
            headers.setBearerAuth(authToken);
            HttpEntity<String> entity = new HttpEntity<>(headers);

            // 2. Fetch Notifications from Test Server
            ResponseEntity<Map> response = restTemplate.exchange(NOTIF_URL, HttpMethod.GET, entity, Map.class);
            Map<String, Object> body = response.getBody();

            // 3. Defensive check for response body and nested list
            if (body != null && body.containsKey("notifications")) {
                Object notificationsObj = body.get("notifications");
                if (notificationsObj instanceof List) {
                    List<Map<String, Object>> rawNotifications = (List<Map<String, Object>>) notificationsObj;

                    // 4. Sort by Priority and Recency using Service
                    List<Map<String, Object>> sortedNotifs = notificationService.getPriorityInbox(rawNotifications);

                    logger.log("backend", "info", "controller", "Fetched and sorted top 10 notifications");
                    return ResponseEntity.ok(sortedNotifs);
                }
            }

            logger.log("backend", "warn", "controller", "Received empty or malformed notification data");
            return ResponseEntity.ok(new ArrayList<>());

        } catch (Exception e) {
            // This captures issues like 401 Unauthorized or Connection Timeouts
            logger.log("backend", "error", "controller", "Notification fetch failed: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
}