# 🛠️ Session 09 — Try It Yourself: The Cloud-Native Reactive Service
### *"Knowledge is measured by what you can build without a tutorial."*

---

> ⏱️ **Session Duration:** 2 Hours
> 📖 **Book Reference:** Spring and Spring Boot with Jakarta EE Web Applications — Try It Yourself (Sessions 4 & 5)
> 🎯 **Session Goal:** Combine your knowledge of WebFlux (Reactive Programming) and Spring Cloud/Deployment to build and deploy a blazing-fast, non-blocking microservice.

---

## 🚀 Welcome to the Mini-Hackathon!

In the past few sessions, you've learned some of the most advanced concepts in modern software engineering:
- **Session 4:** Reactive Programming (WebFlux, `Mono`, `Flux`, non-blocking I/O)
- **Session 5 (Our Session 8):** Cloud-Native Deployment (12-Factor App, Railway, Docker)

Today is a **"Try It Yourself"** session. Instead of a traditional lecture, you are going to participate in a Mini-Hackathon. Your goal is to build a brand new microservice from scratch, write reactive code, make it cloud-ready, and deploy it live to the internet.

![Hackathon Flow](./Assets/hackathon_architecture.png)

---

## 🧠 Briefing: The Challenge

You have been hired by **FastNews Inc.**, a company that provides real-time news alerts to thousands of mobile apps simultaneously.

Because they have so much traffic, a traditional blocking Spring MVC app will crash (it will run out of threads). They specifically requested that you build a **Reactive API using Spring WebFlux**.

Furthermore, they want this API **deployed to the cloud** immediately so their mobile team can start connecting to it.

### Your Mission Requirements:
1. **The Tech Stack:** Spring Boot + Spring WebFlux + Spring Actuator.
2. **The Data:** A reactive streaming endpoint that returns a `Flux` of news headlines.
3. **The Infrastructure:** Cloud-ready configuration (Environment variables for the port, Actuator enabled).
4. **The Deployment:** A `Dockerfile` and a live deployment on Railway.

---

## 🚦 The Rules of the Hackathon

1. **Start from Scratch:** Do NOT modify your existing Student Portal. Go to `start.spring.io` and generate a brand new project called `fastnews-service`.
2. **No Databases (For Now):** To keep the focus on Reactive WebFlux and Deployment, we will use hardcoded lists or generated data streams. Do not add JPA or MySQL dependencies.
3. **Use the Docs:** If you forget how to write a `Flux`, look back at the **Session 4** materials. If you forget how to write a `Dockerfile`, look back at the **Session 8** materials.
4. **Deploy Early:** Don't wait until the end of the class to deploy. Write one simple endpoint, deploy it, and then update it using CI/CD.

---

## 🤔 Review: WebFlux vs Cloud Concepts

Before you start, let's quickly review the two concepts you are combining today.

### Concept 1: The Reactive `Flux` (Session 4 Recap)
In WebFlux, you don't return a `List<String>`. You return a `Flux<String>`.
A `List` blocks until all items are ready. A `Flux` streams items one by one as they become available.

```java
// Traditional MVC (Blocking)
public List<String> getNews() {
    return List.of("Breaking: Market is up", "Tech: AI takes over");
}

// Reactive WebFlux (Non-Blocking)
public Flux<String> getNewsStream() {
    return Flux.just("Breaking: Market is up", "Tech: AI takes over");
}
```

### Concept 2: The 12-Factor Port Binding (Session 8 Recap)
In the cloud, you cannot force the server to use port `8080`. The cloud provider (Railway) assigns a port dynamically and sets an environment variable named `PORT`.

```properties
# application.properties
server.port=${PORT:8080}
```
This tells Spring: *"Use the cloud's PORT if it exists, otherwise use 8080 on my laptop."*

---

> 👉 **Ready? Move to [02_In_Class_Task.md](./02_In_Class_Task.md) to start the Hackathon!**
