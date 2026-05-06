package com.assessment.service;

import com.assessment.util.LoggerUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class NotificationService {

    @Autowired
    private LoggerUtil logger;

    // Weights: Placement (3) > Result (2) > Event (1)
    private final Map<String, Integer> weights = Map.of(
            "Placement", 3,
            "Result", 2,
            "Event", 1
    );

    public List<Map<String, Object>> getPriorityInbox(List<Map<String, Object>> notifications) {
        if (notifications == null) {
            return new ArrayList<>();
        }

        return notifications.stream()
                .sorted((n1, n2) -> {
                    // Safe weight extraction - prevents NullPointerException
                    int w1 = weights.getOrDefault(String.valueOf(n1.get("Type")), 0);
                    int w2 = weights.getOrDefault(String.valueOf(n2.get("Type")), 0);

                    if (w1 != w2) {
                        return Integer.compare(w2, w1); // Higher priority (weight) first
                    }

                    // Safe timestamp comparison for recency
                    String t1 = String.valueOf(n1.getOrDefault("Timestamp", ""));
                    String t2 = String.valueOf(n2.getOrDefault("Timestamp", ""));

                    return t2.compareTo(t1); // Newer timestamps first
                })
                .limit(10) // Strictly top 10 as per requirement
                .collect(Collectors.toList());
    }
}