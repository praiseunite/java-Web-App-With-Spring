# ✏️ Session 11 — In-Class Task: Cloud Orchestration
### *"Connecting the dots in the cloud."*

---

> ⏱️ **Estimated Time:** 60 minutes
> 🎯 **Goal:** Modify your Course Service to use environment variables for OpenFeign, deploy it to Railway alongside your Student Service, and successfully execute a cross-service network call in the cloud.

---

## 🛠️ Phase 1: Prepare the Course Service (10 mins)

Right now, your Course Service's Feign Client has a hardcoded `url`. We must make it cloud-ready.

1. Open your `course-service` project in IntelliJ.
2. Open your `StudentClient` interface.
3. Change the `@FeignClient` annotation to use an environment variable with a localhost fallback:

```java
// BEFORE:
// @FeignClient(name = "student-service", url = "http://localhost:8080")

// AFTER:
@FeignClient(
    name = "student-service", 
    url = "${STUDENT_SERVICE_URL:http://localhost:8080}"
)
```

4. Create the standard `Dockerfile` in the root of your `course-service` project:
```dockerfile
FROM eclipse-temurin:17-jdk-alpine AS build
WORKDIR /app
COPY mvnw .
COPY .mvn .mvn
COPY pom.xml .
RUN ./mvnw dependency:go-offline -B
COPY src src
RUN ./mvnw package -DskipTests

FROM eclipse-temurin:17-jre-alpine
WORKDIR /app
COPY --from=build /app/target/*.jar app.jar
EXPOSE 8082
ENTRYPOINT ["java", "-jar", "app.jar"]
```

5. Push these changes to your `course-service` GitHub repository.

---

## ☁️ Phase 2: Deploy Course Service to Railway (10 mins)

You already have `student-service` running on Railway (from Session 8). Let's add the Course Service to the **same Railway project**.

1. Open your existing Railway project dashboard (the one containing your student portal and its MySQL database).
2. Click **"+ New"** → **"GitHub Repo"**.
3. Select your `course-service` repository.
4. Click **"Deploy Now"**.
5. Wait for the initial build to finish.

*(If you completed the Session 10 assignment and added a database to the Course Service, you must also add a second MySQL database in Railway and provide the `DATABASE_URL` environment variables to the Course Service now!)*

---

## 🔌 Phase 3: The Cloud Connection (15 mins)

The Course Service is deployed, but it doesn't know where the Student Service is. If you test it now, it will try to call `http://localhost:8080` inside its own container and fail.

We need to tell it the **Internal Railway URL** of the Student Service.

1. Look at your Railway dashboard. Look at the name of your Student Service block (e.g., `java-web-app-with-spring` or `student-service`).
2. Construct the internal URL. The format is:
   `http://[SERVICE_NAME].railway.internal:8080`
   *(Example: `http://java-web-app-with-spring.railway.internal:8080`)*

3. Click on your deployed **Course Service** block in Railway.
4. Go to the **"Variables"** tab.
5. Click **"New Variable"**.
6. Set the Variable Name: `STUDENT_SERVICE_URL`
7. Set the Value: Your constructed internal URL (from step 2).
8. Click **"Add"**. Railway will automatically redeploy the Course Service.

---

## 🧪 Phase 4: The Validation Test (10 mins)

Let's prove that the two services are talking to each other inside the cloud.

1. In Railway, click on the **Course Service**.
2. Go to **Settings → Domains** and click **"Generate Domain"** to get a public URL for the Course Service.
3. Open a new browser tab and go to:
   `https://[YOUR_COURSE_SERVICE_URL]/course/verify-student/1`
   *(Assuming student ID 1 exists in your student database!)*

**Expected Result:**
You should see: *"Success! Found student: Alice who is enrolled in Spring Boot."*

**What just happened?**
1. Your browser hit the public URL of the Course Service.
2. The Course Service read the `STUDENT_SERVICE_URL` environment variable.
3. It used OpenFeign to make an internal HTTP request across Railway's private network to the Student Service.
4. The Student Service queried its MySQL database, built a JSON response, and sent it back to the Course Service.
5. The Course Service formatted the success string and returned it to your browser.

You have successfully orchestrated a cloud microservices architecture! 🎉

---

> ✅ **Show your instructor:** The successful success message in your browser running on the live Railway URL.
>
> 👉 **Next:** [03_Assignment.md](./03_Assignment.md)
