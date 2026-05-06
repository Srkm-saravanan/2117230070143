package com.assessment.service;

import com.assessment.util.LoggerUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.*;

@Service
public class VehicleSchedulerService {

    @Autowired
    private LoggerUtil logger;

    public List<String> solveKnapsack(int capacity, List<Map<String, Object>> vehicles) {
        int n = vehicles.size();
        int[][] dp = new int[n + 1][capacity + 1];

        // DP Table building
        for (int i = 1; i <= n; i++) {
            Map<String, Object> v = vehicles.get(i - 1);
            int duration = (int) v.get("Duration");
            int impact = (int) v.get("Impact");

            for (int w = 0; w <= capacity; w++) {
                if (duration <= w) {
                    dp[i][w] = Math.max(impact + dp[i - 1][w - duration], dp[i - 1][w]);
                } else {
                    dp[i][w] = dp[i - 1][w];
                }
            }
        }

        // Backtrack to find selected TaskIDs
        List<String> selectedTasks = new ArrayList<>();
        int res = dp[n][capacity];
        int w = capacity;
        for (int i = n; i > 0 && res > 0; i--) {
            if (res != dp[i - 1][w]) {
                Map<String, Object> v = vehicles.get(i - 1);
                selectedTasks.add((String) v.get("TaskID"));
                res -= (int) v.get("Impact");
                w -= (int) v.get("Duration");
            }
        }

        logger.log("backend", "info", "service", "Optimized scheduling for depot with capacity: " + capacity);
        return selectedTasks;
    }
}