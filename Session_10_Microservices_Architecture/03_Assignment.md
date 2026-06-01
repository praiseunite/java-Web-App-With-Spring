# 📚 Session 10 — Assignment
### *"Handling the reality of distributed systems: things fail."*

---

> ⏱️ **Estimated Time:** 1.5 – 2 hours
> 📅 **Due:** Before Session 11 begins
> 📤 **Submission:** Push the `course-service` repository to GitHub and share the link.
> 🎯 **Goal:** Expand your Course Service to use its own database, and implement error handling for when network communication fails.

---

## 📤 SUBMISSION
Push your `course-service` project to GitHub (create a new repository for it). Send the link to your instructor.

---

## 📋 The Challenge

### Task 1: Give the Course Service its own Database (Database per Service pattern)

Currently, the Course Service just asks the Student Service for data. Let's make it a true microservice by giving it its own database.

1. In your `course-service` project, add the **Spring Data JPA** and **MySQL Driver** dependencies to your `pom.xml`.
2. Configure `application.properties` to connect to a **different** database (e.g., `jdbc:mysql://localhost:3306/aptech_courses_db`). You will need to create this database in MySQL Workbench first!
3. Create a `Course` Entity:
   - `id` (Primary Key, Auto-increment)
   - `title` (String)
   - `instructor` (String)
   - `durationMonths` (int)
4. Create a `CourseRepository`.
5. Create a `CourseController` with a `@PostMapping` to add new courses, and a `@GetMapping` to list all courses.

*You now have two completely independent databases. The monolith is officially broken!*

---

### Task 2: Advanced Feign — Handling 404s gracefully

In the In-Class Task, if you requested a student ID that didn't exist in the database (e.g., ID 999), the Student Service returned a `404 Not Found`.

OpenFeign receives this 404 and throws a massive, ugly `FeignException$NotFound` stack trace, crashing your request.

**Your task is to fix this using a `try-catch` block.**

Update your `EnrollmentController`:
1. Use a `try-catch` block to catch `feign.FeignException.NotFound`.
2. If caught, return a clean, user-friendly message: *"Error: No student exists with ID 999."*
3. If the server is completely down (Connection Refused), catch that and say: *"Error: Student Service is currently offline. Please try again later."*

*(Hint: To test the second error, stop the `spring-intro` application in IntelliJ and try the request).*

---

### Task 3: Research Event-Driven Architecture (Preview of advanced topics)

What happens if the Student Service is offline for 3 days? The Course Service Enrollment endpoint will be completely broken for 3 days because they are synchronously tied together.

Research **"Asynchronous Microservices using Apache Kafka"**.

Create a file `Session_10_Reflection.md` and answer:
1. Explain the difference between a Synchronous HTTP call (what we did today) and an Asynchronous Message Queue (like Kafka).
2. If we used an asynchronous approach, how would the Course Service know when a new student was created, without making an HTTP call?

---

## 🏆 BONUS — Eureka Service Discovery

If you successfully completed the Eureka bonus in Session 8, try this:

Instead of hardcoding `url = "http://localhost:8080"` in your Feign Client, can you configure your Feign Client to ask Eureka where the `student-service` is?

1. You will need a Eureka Server running.
2. Both Student Service and Course Service must be Eureka Clients.
3. Change the Feign Client to: `@FeignClient(name = "student-service")` (remove the `url` parameter!).

If you get this working, you have built an enterprise-grade cloud architecture.

---

*Session 10 Assignment | Building Java Web Applications with Spring Framework*
*© 2024 Aptech Limited*
