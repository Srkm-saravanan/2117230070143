# Campus Notifications Microservice
This module handles the fetching and prioritization of student notifications based on weight and recency.

**Implementation Details:**
- **Priority Logic:** Placement (3) > Result (2) > Event (1)
- **Controller:** `src/main/java/com/assessment/controller/NotificationController.java`
- **Service:** `src/main/java/com/assessment/service/NotificationService.java`

**Evidence:**
See `priority-notifications.png` for the successful Postman API response showing the top 10 prioritized notifications.