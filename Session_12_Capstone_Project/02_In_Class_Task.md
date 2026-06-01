# 🛠️ Session 12 — In-Class Task: Building the Ecosystem
### *"Putting the pieces together."*

---

> ⏱️ **Estimated Time:** 90 minutes
> 🎯 **Goal:** Connect your three independent projects into a single microservices ecosystem.
> 📌 **Rule:** Start locally on your laptop first. Only push to Railway when all three services talk to each other correctly on `localhost`.

---

## 🏗️ Phase 1: Connect Student Portal to Course Service

Currently, the Course Service asks the Student Portal for data. We are going to reverse this. We want the Student Portal's web interface to display the list of courses fetched from the Course Service.

### Step 1: Course Service (Port 8082)
1. Ensure your Course Service has a `@GetMapping("/api/courses")` that returns a `List<Course>`.
2. Ensure it is connected to its own database.

### Step 2: Student Portal (`spring-intro`, Port 8080)
1. Add OpenFeign to the Student Portal's `pom.xml`:
```xml
<dependency>
    <groupId>org.springframework.cloud</groupId>
    <artifactId>spring-cloud-starter-openfeign</artifactId>
</dependency>
```
*(Don't forget the Spring Cloud BOM dependency management block!)*

2. Add `@EnableFeignClients` to the main `SpringIntroApplication` class.

3. Create the Feign Client:
```java
package com.aptech.springintro.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import java.util.List;

// Use an environment variable for the URL!
@FeignClient(name = "course-service", url = "${COURSE_SERVICE_URL:http://localhost:8082}")
public interface CourseClient {
    @GetMapping("/api/courses")
    List<CourseDTO> getAllCourses();
}
```

4. **Update the UI:** In your `StudentController`, call the `CourseClient`, add the list of courses to the `Model`, and display them in a table on `students.html`.

---

## ⚡ Phase 2: Connect Course Service to FastNews

Now we want the Course Service to listen to the infinite stream of news coming from the FastNews service.

### Step 1: FastNews Service (Port 8081)
1. Ensure your FastNews service is running on port 8081.
2. Ensure it has the `/api/news/live` endpoint returning a `Flux<String>` every second.

### Step 2: Course Service (Port 8082)
1. Add the WebFlux dependency to the Course Service so we can use `WebClient`.
```xml
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-webflux</artifactId>
</dependency>
```

2. Create a class called `NewsListenerService` in the Course Service:

```java
package com.aptech.courseservice.service;

import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

@Service
public class NewsListenerService {

    @Value("${FASTNEWS_SERVICE_URL:http://localhost:8081}")
    private String newsUrl;

    // @PostConstruct means this method runs automatically as soon as the app starts!
    @PostConstruct
    public void listenToNews() {
        System.out.println("🎧 Subscribing to FastNews stream at: " + newsUrl);

        WebClient client = WebClient.create(newsUrl);

        client.get()
              .uri("/api/news/live")
              .retrieve()
              .bodyToFlux(String.class)
              // Subscribe processes the stream in the background without blocking the server
              .subscribe(
                  news -> System.out.println("🚨 Received News: " + news),
                  error -> System.err.println("❌ Stream Error: " + error.getMessage())
              );
    }
}
```

---

## 💻 Phase 3: The Local Test

You must now run **ALL THREE** applications simultaneously in IntelliJ.

1. Start `fastnews-service` (Port 8081)
2. Start `course-service` (Port 8082)
3. Start `spring-intro` (Port 8080)

**What you should see:**
- Look at the console for `course-service`. You should see `🚨 Received News:` printing every second. It is successfully consuming the reactive stream!
- Open your browser to `http://localhost:8080`. Log in. You should see the list of courses fetched synchronously from the Course Service!

If both of these work locally, you are ready for the final step.

---

## ☁️ Phase 4: The Final Cloud Deployment

1. Push all three repositories to GitHub.
2. Open Railway. You should have all three services deployed in the same project.
3. Configure the environment variables so they can find each other inside the Railway internal network:

**In Student Service Variables:**
- `COURSE_SERVICE_URL` = `http://course-service.railway.internal:8082`

**In Course Service Variables:**
- `FASTNEWS_SERVICE_URL` = `http://fastnews-service.railway.internal:8081`

4. Restart all services.

---

> ✅ **Show your instructor:**
> 1. Your public Student Portal URL showing the courses on the screen.
> 2. Your Railway logs for the Course Service showing the News stream arriving every second in the cloud.
>
> 👉 **Next:** [03_Assignment.md](./03_Assignment.md)
