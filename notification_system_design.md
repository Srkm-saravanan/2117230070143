# Campus Notifications Microservice - Design Document

## Stage 1: REST API Design
- **Action:** Fetch Unread Notifications.
- **Endpoint:** `GET /notifications`
- **Request Structure:** Header with `Authorization: Bearer <token>`.
- **Response Structure:** JSON array of notification objects (ID, Type, Message, Timestamp).
- **Real-time Mechanism:** I recommend using **WebSockets** (Socket.io) to push notifications to the frontend immediately without requiring the user to refresh the page.

## Stage 2: Storage Strategy
I suggest using a **Relational Database (MariaDB)**. Notifications are highly structured data, and we need the ACID compliance of a relational DB to ensure that when a notification is marked "read," it stays consistent across the system.

## Stage 3: Query Optimization
The slow query: `SELECT * FROM notifications WHERE studentID = 1042 AND isRead = false ORDER BY createdAt DESC;`
- **The Problem:** 5,000,000 rows cause a full table scan.
- **The Solution:** Add a **Composite Index**.
- **SQL Query:**
  `CREATE INDEX idx_student_unread_date ON notifications (studentID, isRead, createdAt DESC);`
- **Benefit:** This allows the DB to find the student and unread status in $O(\log N)$ time and avoids a manual "Filesort" for the date.

## Stage 4: Scaling Performance
To handle peak traffic (like result day):
1. **Read Replicas:** Use multiple read-only database instances to handle the GET requests.
2. **Caching:** Use **Redis** to store the latest 10 notifications for each active student.

## Stage 5: Reliable Mass Notifications
- **Shortcoming:** The provided loop is synchronous; one slow email service response or failure stops the whole process.
- **Redesign:** Use an **Asynchronous Message Queue** (like RabbitMQ).
- **Process:** The HR click just adds 50,000 messages to the queue. Background worker services pick them up and send them. If one fails, it is retried without affecting others.