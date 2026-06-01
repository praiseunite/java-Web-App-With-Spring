# 🏆 Session 12 — Capstone Project: The Aptech Microservices Ecosystem
### *"A developer is not someone who writes code. A developer is someone who solves problems."*

---

> ⏱️ **Session Duration:** 2 Hours
> 📖 **Book Reference:** Try It Yourself (Sessions 1-6 Compilation)
> 🎯 **Session Goal:** Bring together MVC, JPA, Security, WebFlux, and Cloud Microservices into one massive, interconnected final project.

---

## 🎉 Welcome to the Grand Finale

For the past 11 sessions, you have been learning how to use individual tools in the Spring Boot toolbox. You learned how to render HTML (MVC), how to save data (JPA), how to lock doors (Security), how to stream data without blocking (WebFlux), and how to connect servers in the cloud (Microservices).

Today, you are no longer learning tools. Today, you are **building a system.**

---

## 🏛️ The Architecture

You will combine all three of your previous projects into a single, cohesive ecosystem deployed on Railway.

1. **Student Portal (`spring-intro`):** The public-facing Monolith. Students log in here to view their profiles and enroll in courses.
2. **Course Service (`course-service`):** The backend Microservice. It manages the course catalog in its own isolated database.
3. **FastNews Service (`fastnews-service`):** The Reactive stream. It pushes real-time notifications.

![Capstone Architecture](./Assets/capstone_architecture.png)

---

## 🔗 The New Missing Link: `WebClient`

In Session 10, you used **OpenFeign** to make the Course Service talk to the Student Service. OpenFeign is excellent for *synchronous, blocking* requests (like fetching a single JSON object).

But in this Capstone, the Course Service needs to listen to the FastNews Service. The FastNews service returns a `Flux` (an infinite reactive stream). **OpenFeign cannot read infinite streams.**

To read a `Flux` from another microservice, we must use Spring WebFlux's **`WebClient`**.

### What is `WebClient`?
It is the modern, reactive, non-blocking alternative to the old `RestTemplate`. It is specifically designed to consume streams of data.

```java
// How to use WebClient to read a stream from another service:

WebClient client = WebClient.create("http://fastnews-service.railway.internal:8080");

Flux<String> newsStream = client.get()
    .uri("/api/news/stream")
    .retrieve()
    .bodyToFlux(String.class); // Converts the incoming stream back into a Flux

// Subscribe to the stream (listen to it in the background)
newsStream.subscribe(news -> {
    System.out.println("Received news from network: " + news);
});
```

With this final piece of knowledge, you now have everything you need to build the ecosystem.

---

## 📜 The Capstone Requirements

To pass this course, your final deployment must meet these criteria:

### 1. Security & UI (The Monolith)
- Must have a custom styled login page.
- Must have Role-Based Access Control (Admin vs Student).
- The UI must hide the "Delete" buttons from non-admin users using `sec:authorize`.

### 2. Data Persistence (JPA)
- Must use MySQL databases deployed on Railway.
- The Student Service and the Course Service must use **separate** databases.

### 3. Microservice Orchestration (OpenFeign)
- The Student Portal must use OpenFeign to fetch the list of available courses from the Course Service and display them on the HTML page.

### 4. Reactive Streaming (WebFlux & WebClient)
- The FastNews service must generate a live stream of events.
- The Course Service must use `WebClient` to subscribe to the FastNews stream and log the events to the console as they arrive.

### 5. Cloud-Native Deployment (12-Factor App)
- All three services must be deployed to a single Railway project.
- No hardcoded `localhost` URLs or passwords anywhere in the code.
- Must use `${ENV_VAR}` routing for all network communication.

---

> 👉 **Ready to build? Move to [02_In_Class_Task.md](./02_In_Class_Task.md) to start the Capstone!**
