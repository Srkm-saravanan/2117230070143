package com.assessment.controller;

import com.assessment.service.VehicleSchedulerService;
import com.assessment.util.LoggerUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestTemplate;

import java.util.*;

@RestController
public class VehicleController {

    @Autowired
    private VehicleSchedulerService schedulerService;

    @Autowired
    private LoggerUtil logger;

    @Value("${affordmed.auth.token}")
    private String authToken;

    private final String BASE_URL = "http://20.207.122.201/evaluation-service";
    private final RestTemplate restTemplate = new RestTemplate();

    @GetMapping("/vehicle-scheduling")
    public ResponseEntity<List<Map<String, Object>>> getVehicleSchedule() {
        try {
            // 1. Set up Auth Headers
            HttpHeaders headers = new HttpHeaders();
            headers.setBearerAuth(authToken);
            HttpEntity<String> entity = new HttpEntity<>(headers);

            // 2. Fetch Depots
            ResponseEntity<Map> depotResponse = restTemplate.exchange(
                    BASE_URL + "/depots", HttpMethod.GET, entity, Map.class);
            List<Map<String, Object>> depots = (List<Map<String, Object>>) depotResponse.getBody().get("depots");

            // 3. Fetch Vehicles
            ResponseEntity<Map> vehicleResponse = restTemplate.exchange(
                    BASE_URL + "/vehicles", HttpMethod.GET, entity, Map.class);
            List<Map<String, Object>> vehicles = (List<Map<String, Object>>) vehicleResponse.getBody().get("vehicles");

            // 4. Process each depot
            List<Map<String, Object>> finalResult = new ArrayList<>();
            for (Map<String, Object> depot : depots) {
                int capacity = (int) depot.get("MechanicHours");
                int depotId = (int) depot.get("ID");

                List<String> optimalTasks = schedulerService.solveKnapsack(capacity, vehicles);

                Map<String, Object> resultEntry = new HashMap<>();
                resultEntry.put("DepotID", depotId);
                resultEntry.put("Tasks", optimalTasks);
                finalResult.add(resultEntry);
            }

            logger.log("backend", "info", "controller", "Successfully generated vehicle schedule for all depots");
            return ResponseEntity.ok(finalResult);

        } catch (Exception e) {
            logger.log("backend", "error", "controller", "Error in vehicle scheduling: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
}