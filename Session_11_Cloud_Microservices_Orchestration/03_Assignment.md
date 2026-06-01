# 📚 Session 11 — Assignment
### *"Breaking the monolith requires discipline. Connecting it requires precision."*

---

> ⏱️ **Estimated Time:** 1 – 1.5 hours
> 📅 **Due:** Before Session 12 begins
> 📤 **Submission:** Share your **Live Course Service URL** pointing to a successful verification.
> 🎯 **Goal:** Secure your microservices so they cannot be accessed illegally from the public internet.

---

## 📤 SUBMISSION

Send your instructor the live link to your Course Service verifying a student:
`https://your-course-service.up.railway.app/course/verify-student/1`

---

## 📋 The Challenge: The Public Bypass Problem

Right now, your Course Service talks to your Student Service using Railway's internal network. This is great.

**However**, your Student Service's JSON API (`/api/students/**`) is still exposed to the PUBLIC internet. Anyone in the world can open Postman, hit `https://your-student-app.up.railway.app/api/students/1`, and download your students' data.

This is a massive security flaw.

### Task 1: Lock down the Student API

Your task is to protect the `/api/students/**` endpoint on the Student Service so that **only the Course Service is allowed to call it.**

There are several ways to do this in enterprise systems (OAuth2, mTLS, JWTs). For this assignment, we will implement a lightweight **API Key** approach.

**Step 1: Update the Student Service (`spring-intro`)**
1. Open your Student Service code.
2. In `StudentApiController`, check for a custom HTTP header called `X-API-KEY`.
3. If the header is missing, or does not match a secret value, return a `401 Unauthorized` or `403 Forbidden` response instead of the student data.
4. *Important:* Read the expected API Key from `application.properties` (e.g., `@Value("${API_SECRET_KEY}")`), do not hardcode it in the controller!

**Step 2: Update the Course Service (`course-service`)**
Now that the Student Service requires an API Key, the Course Service's Feign Client will receive 401 Unauthorized errors because it isn't sending the key.

You must configure OpenFeign to inject the `X-API-KEY` header into every request it makes.

*Research:* "Spring Cloud OpenFeign RequestInterceptor". Write a configuration class that intercepts the outgoing Feign request and adds the header.

**Step 3: Deploy and Configure**
1. Push both services to GitHub.
2. In Railway, add the `API_SECRET_KEY` environment variable to BOTH the Student Service and the Course Service. Make sure the values match exactly!
3. Test your Course Service's public URL. It should successfully fetch the data (because it sends the header).
4. Try to access the Student Service API directly in your browser. It should be blocked.

---

## 🏆 BONUS — Remove the Public Domain entirely

If the Student Service only provides APIs to other backend services, and you have built a separate frontend application (e.g., an Angular or React app) that is hosted elsewhere, does the Student Service even need a public URL?

In Railway, go to the Student Service settings and completely **delete the public domain** (`your-student-app.up.railway.app`).

Does your Course Service still work? Why or why not? Write your answer in `Session_11_Reflection.md`.

---

*Session 11 Assignment | Building Java Web Applications with Spring Framework*
*© 2024 Aptech Limited*
