# 🛠️ Session 09 — In-Class Task: FastNews Hackathon
### *"Build, Stream, Deploy."*

---

> ⏱️ **Estimated Time:** 90 minutes
> 🎯 **Goal:** Build a Reactive WebFlux API, make it cloud-ready, and deploy it to Railway.
> 📌 **Rule:** Work through these steps in order. Ask for help if you get stuck on the deployment!

---

## 🏗️ Phase 1: Project Generation

1. Go to `https://start.spring.io`
2. Set up a new project:
   - **Project:** Maven
   - **Language:** Java
   - **Spring Boot:** 3.x.x
   - **Group:** `com.aptech`
   - **Artifact:** `fastnews-service`
   - **Packaging:** Jar
   - **Java:** 17
3. Add **only these two** dependencies:
   - **Spring Reactive Web** (This is WebFlux, NOT traditional Spring Web!)
   - **Spring Boot Actuator** (For cloud health checks)
4. Generate, download, extract, and open in IntelliJ.

---

## ☁️ Phase 2: Cloud Configuration

Before writing any Java code, let's make the app cloud-ready.

1. Open `src/main/resources/application.properties`.
2. Add these three lines:
```properties
# Listen on the cloud-provided PORT, fallback to 8080 locally
server.port=${PORT:8080}

# Expose health endpoints for the cloud provider
management.endpoints.web.exposure.include=health,info

# Name your app for the Actuator info endpoint
info.app.name=FastNews Reactive API
```

3. Create your `Dockerfile`. In the root of the project (same level as `pom.xml`), create a file named `Dockerfile` and paste the multi-stage build recipe:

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
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
```

---

## ⚡ Phase 3: The Reactive Controller

Now for the Java code. We need an API that streams news headlines.

1. Create a package `com.aptech.fastnewsservice.controller`.
2. Create a class `NewsController`.
3. Annotate it with `@RestController`.
4. Create a `GET` endpoint at `/api/news`.
5. The method MUST return a `Flux<String>`.

Here is the starter code. Complete it:

```java
package com.aptech.fastnewsservice.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;

@RestController
public class NewsController {

    @GetMapping("/api/news")
    public Flux<String> getBreakingNews() {
        // TODO: Return a Flux containing at least 3 news headlines.
        // Hint: Use Flux.just("Headline 1", "Headline 2", "Headline 3");
        return null; // Replace this!
    }
}
```

6. Run your app locally. Open your browser to `http://localhost:8080/api/news`. You should see a JSON array of your strings.

---

## 📤 Phase 4: Git and GitHub

1. Initialize Git in your project root:
```bash
git init
```
2. Make sure you have a `.gitignore` (Spring Initializr creates one automatically).
3. Commit your code:
```bash
git add .
git commit -m "Initial commit: Reactive News API with Dockerfile"
```
4. Create a new repository on GitHub named `fastnews-service`.
5. Push your code to GitHub.

---

## 🚀 Phase 5: Live Deployment

1. Go to `https://railway.app` and log in.
2. Click **"+ New"** → **"GitHub Repo"**.
3. Select your `fastnews-service` repository.
4. Click **"Deploy Now"**.
5. Wait for the build to finish (watch the logs!).
6. Go to **Settings → Domains → Generate Domain**.
7. Click your live URL.
8. Append `/api/news` to the end of the URL (e.g., `https://fastnews-service.up.railway.app/api/news`).

**If you see your headlines on the live URL, you have successfully built and deployed a reactive cloud microservice!** 🎉

---

## 🧪 Phase 6: The Streaming Delay Test (CI/CD)

Right now, `Flux.just()` returns all data instantly, so it looks just like a blocking `List`. Let's prove it's reactive by adding a delay.

1. Go back to your IntelliJ.
2. Update your `NewsController` method:

```java
import java.time.Duration;

@GetMapping(value = "/api/news/stream", produces = org.springframework.http.MediaType.TEXT_EVENT_STREAM_VALUE)
public Flux<String> streamBreakingNews() {
    return Flux.just(
            "🔴 BREAKING: Market hits all-time high!",
            "🟡 UPDATE: New framework released for Java.",
            "🟢 TECH: AI writes code faster than humans."
    )
    .delayElements(Duration.ofSeconds(2)); // Adds a 2-second delay between items
}
```
*Note the `produces = MediaType.TEXT_EVENT_STREAM_VALUE` — this tells the browser to expect a stream, not a single chunk of data.*

3. Push the change:
```bash
git add .
git commit -m "Add delayed event stream endpoint"
git push
```

4. **Watch the magic:** Go to Railway. You will see a new deployment starting automatically.
5. When it finishes, go to your live URL: `https://your-app.up.railway.app/api/news/stream`.

**What happens?** 
The browser page loads immediately. Then, every 2 seconds, a new headline appears on the screen. The server is pushing data to the client non-blocking!

---

> ✅ **Show your instructor:** Open your live `/api/news/stream` URL on your phone and show the delayed streaming effect.
>
> 👉 **Next:** [03_Assignment.md](./03_Assignment.md)
