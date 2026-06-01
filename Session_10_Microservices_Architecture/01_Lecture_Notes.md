# 🧩 Session 10 — Creating Microservices with Spring Boot
### *"Don't put all your eggs in one basket. Don't put all your code in one server."*

---

> ⏱️ **Session Duration:** 2 Hours
> 📖 **Book Reference:** Spring and Spring Boot with Jakarta EE Web Applications — Session 6
> 🔗 **Builds On:** Session 08 (Cloud-Native & Deployment)
> 🎯 **Session Goal:** Deeply understand the Microservices Architecture pattern, why it replaced the Monolith, and how to make two independent Spring Boot applications talk to each other over the network.

---

## 📍 Table of Contents
1. [The Monolith vs. Microservices](#-part-1-the-monolith-vs-microservices)
2. [Why Microservices? The Scaling Problem](#-part-2-why-microservices-the-scaling-problem)
3. [The Golden Rule: Database per Service](#-part-3-the-golden-rule-database-per-service)
4. [How Services Talk: Synchronous vs Asynchronous](#-part-4-how-services-talk-synchronous-vs-asynchronous)
5. [Spring Cloud OpenFeign (The Magic Connector)](#-part-5-spring-cloud-openfeign-the-magic-connector)
6. [Session Summary](#-session-summary)

---

## 🏛️ PART 1: The Monolith vs. Microservices

Up until this point, your `spring-intro` Student Portal has been a **Monolith** (from Greek: *monos* = single, *lithos* = stone). 

A monolith means:
- The Student management code
- The Course management code
- The User authentication code
- The HTML UI (Thymeleaf)
...are all compiled into **one single `.jar` file** and run inside **one single JVM**.

### The Analogy: The Multi-Tool vs The Toolbox
A Monolith is like a Swiss Army Knife. It has a knife, a screwdriver, a corkscrew, and scissors all connected together. It's great for camping! But if the scissors break, you have to throw the whole tool away (or send the whole thing in for repair).

Microservices are like a Toolbox. You have a separate, dedicated hammer, a separate screwdriver, and a separate saw. If the saw breaks, you just replace the saw. The hammer still works perfectly.

> **Microservices Architecture** is a design pattern where a large application is built as a suite of small, independent services. Each service runs in its own process and communicates with lightweight mechanisms (usually HTTP REST APIs).

---

## ⚖️ PART 2: Why Microservices? The Scaling Problem

If Monoliths are easier to build (which they are), why did companies like Netflix, Amazon, and Uber invent Microservices?

**Because of Scaling and Teams.**

Look at the diagram below. Imagine a massive E-Commerce app. On Black Friday, the "Orders" module is getting hit with 10,000 requests per second. The "Users" module (login) is only getting 100 requests per second.

![Monolith vs Microservices Scaling](./Assets/monolith_vs_microservices_scaling.png)

**In a Monolith:** To handle the Orders traffic, you must copy the ENTIRE giant application to 10 new servers. You are wasting massive amounts of RAM and CPU copying the "Users" and "Inventory" code when they don't need it.

**In Microservices:** You simply tell the cloud (like Railway or Kubernetes) to spin up 10 copies of the **Orders Service**. The Users and Inventory services stay at 1 copy. It is highly efficient.

---

## 🗄️ PART 3: The Golden Rule: Database per Service

If you split your code into microservices, but they all still connect to the exact same MySQL database, **you have failed.** You built a "Distributed Monolith" (the worst of both worlds).

In true microservices architecture, **every service must own its own database.**

![Database per Service](./Assets/database_per_service.png)

Why?
1. **No hidden breaking changes:** If the Student team renames a column in their database, it doesn't accidentally crash the Course service.
2. **Polyglot Persistence:** The Student service can use MySQL (good for relations). The Logging service can use MongoDB (good for massive unstructured data). The Search service can use ElasticSearch.
3. **Resilience:** If the Course database goes offline, the Student database is still online. Students can still log in and view their profiles.

---

## 🗣️ PART 4: How Services Talk: Synchronous vs Asynchronous

If the Course Service doesn't have access to the Student Database, how does it know if a student exists?

**It has to ask.**

Services communicate over the network. There are two main ways:

### 1. Synchronous (HTTP / REST) — "A Phone Call"
- The Course service calls the Student service's REST API (`GET /api/students/5`).
- The Course service **waits (blocks)** until the Student service replies.
- **Pros:** Simple, real-time, easy to debug.
- **Cons:** If the Student service is down, the Course service request fails. It creates a chain of dependency.

### 2. Asynchronous (Messaging / Kafka / RabbitMQ) — "A Text Message"
- The Student service broadcasts: *"Hey world, Student 5 was just created."*
- It puts this message on a Message Broker (like Kafka) and goes back to work. It doesn't care who is listening.
- The Course service reads the message from the broker later and updates its own local records.
- **Pros:** Extremely fast, highly resilient (if Course service is down, the message waits in the queue until it comes back online).
- **Cons:** Complex to set up and debug.

*In this course, we will focus on Synchronous HTTP REST communication.*

---

## 🔌 PART 5: Spring Cloud OpenFeign (The Magic Connector)

If Service A needs to call Service B's REST API, how do you write that code in Java?

**The Old Way: `RestTemplate`**
```java
// Cumbersome, repetitive, hard to read
RestTemplate restTemplate = new RestTemplate();
String url = "http://student-service/api/students/5";
StudentDTO student = restTemplate.getForObject(url, StudentDTO.class);
```

**The Modern Spring Cloud Way: `OpenFeign`**
OpenFeign (originally built by Netflix) allows you to write API clients just by creating an Interface. Spring automatically writes the implementation for you!

**Step 1:** Define the Interface in Course Service
```java
@FeignClient(name = "student-service", url = "http://localhost:8081")
public interface StudentClient {
    
    @GetMapping("/api/students/{id}")
    StudentDTO getStudentById(@PathVariable("id") int id);
}
```

**Step 2:** Use it like a normal Java method
```java
@Autowired
private StudentClient studentClient;

public void enroll() {
    // Looks like a local method call, but it's making an HTTP network request!
    StudentDTO student = studentClient.getStudentById(5); 
}
```

This is the magic of Spring Cloud. It abstracts away all the complex networking code so you can focus on business logic.

---

## 📝 SESSION SUMMARY

### What We Covered

| Topic | Key Takeaway |
|---|---|
| **Monolith** | All code and modules bundled into a single application and single database. |
| **Microservices** | Independent, small applications that talk over a network. |
| **Scaling** | Microservices allow you to scale only the heavily-used parts of the system, saving money and server resources. |
| **Database per Service** | Services must never share a database. If they need data, they ask the other service via API. |
| **Synchronous Comm.** | Calling an API and waiting for the response (like a phone call). Easy, but creates tight coupling. |
| **Asynchronous Comm.** | Sending a message to a broker (Kafka/RabbitMQ) (like a text message). Resilient and fast. |
| **Spring Cloud OpenFeign** | The easiest way to make HTTP calls between Spring Boot microservices using just an Interface. |

---

> 👉 **Next Step:** [02_In_Class_Task.md](./02_In_Class_Task.md)
