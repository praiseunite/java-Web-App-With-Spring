# 📚 Session 08 — Assignment
### *"The code you write tonight could be used by someone in another country tomorrow."*

---

> ⏱️ **Estimated Time:** 1.5 – 2 hours
> 📅 **Due:** Before Session 09 begins
> 📤 **Submission:** Share your **live Railway URL** + your GitHub repo link
> 🎯 **Goal:** Harden your cloud deployment, explore Spring Cloud concepts hands-on, and reflect on the architecture decisions you have made.

---

## 📤 SUBMISSION

Two things are required:
1. Your live Railway URL: `https://your-app.up.railway.app`
2. Your GitHub repo with all Session 08 files: `https://github.com/your-username/java-Web-App-With-Spring`

Send both in a single message to your instructor.

---

## 📋 PART A — Cloud Hardening

### Task A1: Add an Application Info Endpoint

Spring Actuator's `/actuator/info` endpoint can display custom app information. Add these to `application.properties`:

```properties
info.app.name=Aptech Student Portal
info.app.description=A full-stack Spring Boot application with security and database
info.app.version=1.0.0
info.app.author=Your Name Here
```

Then visit `https://your-app.up.railway.app/actuator/info` and confirm your info appears.

Push the change. Railway re-deploys automatically. Verify the new info is live.

### Task A2: Add a Custom Error Page

Right now, if someone visits a URL that doesn't exist (like `/xyz`), they see Spring's default white error page. Add a custom one:

1. Create `src/main/resources/templates/error.html`:
```html
<!DOCTYPE html>
<html xmlns:th="http://www.thymeleaf.org">
<head><title>Page Not Found</title></head>
<body style="font-family:Arial; text-align:center; padding:60px;">
    <h1 style="font-size:80px; color:#e53e3e;">404</h1>
    <h2>Oops! Page Not Found</h2>
    <p th:text="'Error: ' + ${status} + ' - ' + ${error}"></p>
    <a href="/students" style="color:#3182ce;">← Go Back to Students</a>
</body>
</html>
```
Spring Boot detects `error.html` automatically. Push and test on the live URL.

### Task A3: Test Your Deployment's Resilience

On Railway, go to your app service and click **"Restart"**. Time how long it takes for your app to come back online. During the restart:
- Your URL returns a temporary error
- Railway automatically boots your app back up
- Within 60–90 seconds, your app is fully operational again

Document: How long did it take to restart? What HTTP status code did you see during the restart? This is what cloud resilience looks like — automatic recovery without human intervention.

---

## 🔭 PART B — Spring Cloud Concepts (Research & Reflection)

### B1: Draw Your Own Eureka Architecture

Imagine you have been asked to split your Student Portal into **three separate microservices**:
1. `student-service` — manages students (CRUD)
2. `auth-service` — manages login and users
3. `api-gateway` — the front door for all traffic

On paper or in a drawing app, draw:
- Where Eureka Server sits
- How each of the three services registers with Eureka
- How `api-gateway` routes `/students/**` to `student-service`
- How `api-gateway` routes `/login` to `auth-service`

Take a photo of your drawing and add it to your GitHub repo as `Session_08/my_architecture_design.png`. This is design thinking — an essential engineering skill.

### B2: Explore Spring Cloud Dependencies (Read-Only)

Go to `https://start.spring.io` and click "ADD DEPENDENCIES". Search for each of the following. **Do not create a project** — just read the description of each:

| Spring Cloud Component | What it says it does |
|---|---|
| Eureka Server | ? |
| Eureka Discovery Client | ? |
| Spring Cloud Gateway | ? |
| Config Server | ? |
| Config Client | ? |

Write a one-sentence plain-English description of each in a `Session_08/cloud_research.md` file in your repo.

---

## 🏆 BONUS — Deploy a Second Microservice

Create a completely NEW and SEPARATE Spring Boot project called `course-service`:
- Use Spring Initializr with: Spring Web, Spring Data JPA, MySQL Driver, Actuator
- Create a `Course` entity with: `id`, `title`, `instructor`, `duration`
- Create a basic REST endpoint: `GET /courses` that returns all courses as JSON
- Deploy it to Railway as a SECOND service (alongside your student portal)
- Get its live URL: e.g., `https://course-service.up.railway.app/courses`

Now you have two independent microservices running in the cloud simultaneously. This is the beginning of a real microservices architecture.

---

*Session 08 Assignment | Building Java Web Applications with Spring Framework*
*© 2024 Aptech Limited*
