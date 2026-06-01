# ⚙️ Part 2: The Backend API Specification
### *"Building the engine."*

You must build a Spring Boot project from scratch (using Spring Initializr) that perfectly matches this specification. If your API does not match these exact URLs and JSON structures, the provided Frontend will crash.

---

## 1. Project Setup
- **Dependencies:** Spring Web, Spring Data JPA, MySQL Driver.
- **Port:** `8080` (or dynamic `$PORT` for Railway).
- **Database:** Connect it to a live MySQL database hosted on Railway.

---

## 2. The Database Entity (`Event`)
Create a JPA Entity named `Event` with the following fields:
- `Long id` (Primary Key, Auto-increment)
- `String title` (e.g., "Java Developers Meetup")
- `String date` (e.g., "Oct 25, 2024")
- `String location` (e.g., "Lagos Tech Hub")
- `int availableTickets` (e.g., 50)

*Note: You will need to manually insert 2 or 3 events directly into your MySQL database using a tool like MySQL Workbench so the API has data to return!*

---

## 3. The REST Endpoints

You must create an `EventController` annotated with `@RestController` and `@RequestMapping("/api/events")`.

### Endpoint A: Fetch All Events
- **Method:** `GET`
- **Path:** `/api/events`
- **Action:** Return a list of all events in the database.
- **Expected JSON Response Format:**
```json
[
  {
    "id": 1,
    "title": "Java Developers Meetup",
    "date": "Oct 25, 2024",
    "location": "Lagos Tech Hub",
    "availableTickets": 50
  }
]
```

### Endpoint B: Register for an Event
- **Method:** `POST`
- **Path:** `/api/events/{id}/register`
- **Action:** 
  1. Find the event by ID.
  2. If `availableTickets` > 0, subtract 1 from the tickets and save to the database.
  3. Return a success message.
  4. If `availableTickets` == 0, return an error message (HTTP 400 Bad Request).

---

## 4. 🚨 CRITICAL: Enable CORS

Because your Frontend will be hosted on `vercel.app` and your Backend on `railway.app`, the browser will automatically block the connection. This is a security feature called **CORS (Cross-Origin Resource Sharing)**.

You must explicitly tell your Spring Boot backend to accept traffic from anywhere.

Add this annotation directly above your `EventController` class:
```java
@CrossOrigin(origins = "*") // Allows any frontend to call this API
@RestController
@RequestMapping("/api/events")
public class EventController { ... }
```

---

## 5. Deploy to Railway

1. Push your Spring Boot code to GitHub.
2. Deploy it to Railway.
3. Attach a MySQL Database.
4. Test it! Open your browser and go to: `https://your-backend-app.up.railway.app/api/events`. You should see your JSON data!

> 👉 **When your backend is live and returning JSON, move to [03_Frontend_Deployment_Guide.md](./03_Frontend_Deployment_Guide.md)**
