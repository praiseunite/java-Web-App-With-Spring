# 📝 Aptech Spring & Jakarta EE: Final Assessment
### *Comprehensive Course Examination*

**Instructions:** Choose the *most correct* answer for each question. Some questions contain intentionally confusing distractors based on common misconceptions. You must rely purely on the specific architecture, analogies, and code configurations taught in this course.

---

### Part 1: Core Spring & MVC Architecture

**1. Based on the course material, what is the fundamental difference between Jakarta EE and the Spring Framework?**
A) Jakarta EE is exclusively for databases, while Spring is exclusively for frontend web views.
B) Jakarta EE provides the specifications (the blueprints), while Spring provides the actual implementations and Inversion of Control.
C) Spring Framework is officially maintained by Oracle, while Jakarta EE is open-source.
D) Jakarta EE uses Maven, while Spring Framework requires Gradle.

**2. In the "Restaurant Analogy" used to explain the Spring MVC request flow, which component does the *Waiter* represent?**
A) The DispatcherServlet
B) The Model
C) The Controller
D) The ViewResolver

**3. In Thymeleaf, what is the correct syntax to conditionally hide an HTML `<button>` if the current logged-in user does NOT have the "ADMIN" role?**
A) `<button th:if="${role == 'ADMIN'}">Delete</button>`
B) `<button sec:authorize="hasRole('ADMIN')">Delete</button>`
C) `<button th:authorize="hasAuthority('ADMIN')">Delete</button>`
D) `<button spring:role="ADMIN">Delete</button>`

### Part 2: Persistence & Validation (JPA)

**4. When building a JPA Entity, what is the critical difference between the `@NotEmpty` and `@NotBlank` validation annotations?**
A) `@NotEmpty` checks if the database column is null; `@NotBlank` checks if the HTML form is empty.
B) They are identical; `@NotBlank` is just the newer Spring Boot 3 syntax.
C) `@NotEmpty` allows a string containing only white spaces (e.g., "   "); `@NotBlank` will reject a string if it only contains spaces.
D) `@NotBlank` is used for Integers; `@NotEmpty` is used for Strings.

**5. A student submits a web form. The data violates the `@Size(min=5)` rule on the Entity, but instead of showing a friendly error on the webpage, the server crashes with a 500 error and a `ConstraintViolationException`. What did the developer forget?**
A) The `@Entity` annotation on the Model.
B) The `@Valid` annotation next to the `@ModelAttribute` in the Controller method signature.
C) The `th:object` attribute in the HTML form.
D) The `@Transactional` annotation on the Repository.

### Part 3: Spring Security

**6. Applying the "Airport Security Analogy" taught in Session 7, which of the following accurately describes *Authorization (AuthZ)*?**
A) Showing your Passport at the front door to prove who you are.
B) Scanning your luggage for dangerous items.
C) The gate agent checking your boarding pass to ensure you are legally allowed to enter that specific plane.
D) The system checking your password against the BCrypt hash in the database.

**7. Look at the following `SecurityFilterChain` snippet. What is the fatal flaw in this configuration?**
```java
http.authorizeHttpRequests(auth -> auth
    .anyRequest().authenticated()
    .requestMatchers("/").permitAll()
);
```
A) The `permitAll()` method does not exist in Spring Security 6.
B) The rules are read top-to-bottom. `.anyRequest().authenticated()` locks the entire application first, meaning the `.requestMatchers("/")` rule is ignored and the home page is locked.
C) You cannot use lambda syntax `auth -> auth` for authorization.
D) The snippet is perfectly valid and will allow public access to the home page.

### Part 4: Reactive Programming (WebFlux)

**8. You are building an infinite Server-Sent Event (SSE) stream in WebFlux using `Flux.interval()`. You test it in the browser, but the browser just shows a loading spinner forever and nothing appears on the screen. What did you likely forget in the `@GetMapping`?**
A) `produces = MediaType.APPLICATION_JSON_VALUE`
B) `@ResponseBody`
C) `produces = MediaType.TEXT_EVENT_STREAM_VALUE`
D) You forgot to call `.subscribe()` in the controller.

**9. Why is writing a standard blocking `Thread.sleep(5000)` or a `while(true)` loop catastrophic inside a Spring WebFlux controller?**
A) WebFlux is not allowed to use standard Java `java.lang` classes.
B) WebFlux runs on Tomcat, which strictly limits requests to 2 seconds.
C) WebFlux runs on a Netty Event Loop with very few threads (e.g., 4). Blocking even one of these threads permanently halts a massive portion of the server's ability to process other users.
D) It is not catastrophic; WebFlux automatically spins up a new background thread to handle blocking code.

### Part 5: Cloud Native & 12-Factor Apps

**10. According to the 12-Factor App methodology taught for cloud deployments, how must database credentials be handled?**
A) Hardcoded in `application.properties` and pushed to a private GitHub repo.
B) Stored in a separate `secrets.xml` file inside the `.jar`.
C) Provided dynamically by the cloud host via Environment Variables (e.g., `${DATABASE_PASSWORD}`).
D) Fetched dynamically from the Spring Security context at runtime.

**11. Why is exposing the `/actuator/health` endpoint absolutely critical when deploying a Spring Boot application to a cloud platform like Railway or Kubernetes?**
A) It prevents hackers from executing SQL injection attacks.
B) It allows the cloud platform's load balancer to verify if the application has finished starting up and is ready to receive live user traffic.
C) It automatically restarts the database if the connection drops.
D) It compresses the HTTP responses to save cloud bandwidth.

**12. You write a multi-stage Dockerfile containing a `build` stage (using eclipse-temurin:17-jdk) and a final stage (using eclipse-temurin:17-jre). What is the primary architectural benefit of this?**
A) It makes the application run twice as fast in the cloud.
B) It allows the application to use both Java 11 and Java 17 simultaneously.
C) It drastically reduces the final Docker image size by completely discarding the Maven source code and build tools, keeping only the compiled `.jar`.
D) It bypasses Spring Security during the build phase.

### Part 6: Microservices Architecture & Orchestration

**13. What is the "Golden Rule" of Microservices Architecture that prevents a system from becoming a "Distributed Monolith"?**
A) Every microservice must be written in a different programming language.
B) Every microservice must exclusively own its own database; services must never share the same database.
C) Microservices must communicate using XML instead of JSON.
D) All microservices must be deployed on the exact same physical server.

**14. In the Cloud Orchestration task, what is the severe danger of leaving this code: `@FeignClient(name = "student", url = "http://localhost:8080")` when deploying the Course Service to Railway?**
A) `localhost` is banned by Railway and will cause a deployment failure.
B) In a cloud Docker container, `localhost` points to the inside of the *Course Service's own container*. It will try to call itself and fail with a Connection Refused error.
C) `localhost` exposes the API to the public internet, creating a massive security vulnerability.
D) OpenFeign automatically changes `localhost` to the correct cloud IP, so there is no danger.

**15. What is the correct `application.properties` syntax to dynamically read an environment variable called `STUDENT_URL`, but fall back to `http://localhost:8080` if the variable does not exist (e.g., when testing on your laptop)?**
A) `student.url=$STUDENT_URL || http://localhost:8080`
B) `student.url=${STUDENT_URL:http://localhost:8080}`
C) `student.url=ENV['STUDENT_URL'] ? ENV['STUDENT_URL'] : 'http://localhost:8080'`
D) `student.url={STUDENT_URL, http://localhost:8080}`

**16. Your Student Service is a pure backend API that only supplies data to your Course Service. According to cloud security best practices taught in Session 11, what should you do in the Railway dashboard?**
A) Enable CORS for `*`.
B) Completely delete the public domain for the Student Service, forcing the Course Service to communicate via the private `.railway.internal` network.
C) Add a CAPTCHA to the Student Service JSON endpoints.
D) Change the port from 8080 to 443.

**17. If your Course Service uses OpenFeign to call the Student Service, and the Student Service returns a `404 Not Found`, what happens if you do NOT wrap the Feign call in a `try-catch` block?**
A) OpenFeign quietly returns `null`.
B) OpenFeign returns an empty `StudentDTO` object.
C) OpenFeign throws a `FeignException$NotFound`, causing the Course Service method to crash and return a 500 Error to its own caller.
D) The Course Service automatically retries the request 3 times before failing.

**18. What is the primary architectural difference between using `OpenFeign` and using `WebClient`?**
A) OpenFeign can only connect to MySQL; WebClient can only connect to PostgreSQL.
B) OpenFeign is used by Monoliths; WebClient is used by Microservices.
C) OpenFeign is designed for synchronous, blocking REST calls; WebClient is designed to consume asynchronous, non-blocking reactive streams (`Flux`).
D) OpenFeign requires Eureka; WebClient does not.

### Part 7: Decoupled Full-Stack Integration

**19. You have deployed your Vanilla JS frontend to Vercel, and your Spring Boot REST API to Railway. When you click a button on the Vercel site, the browser console shows a red "Blocked by CORS policy" error. How do you fix this in Spring Boot?**
A) Add the `@CrossOrigin(origins = "*")` annotation to your REST Controller.
B) Change the `server.port` to 80.
C) Disable Spring Security entirely.
D) Add the Vercel URL to your `pom.xml`.

**20. In a truly decoupled architecture (like the TechMeetup project), how does the Frontend receive the HTML structure for the data it fetches?**
A) Spring Boot generates the HTML using Thymeleaf and sends it to the Frontend.
B) The Frontend does not use HTML; it uses raw JSON to draw pixels on the screen.
C) The Spring Boot backend only sends raw JSON data; the Vanilla Javascript on the Frontend iterates over the JSON and dynamically creates the HTML DOM elements (e.g., `document.createElement`).
D) Vercel automatically converts the Java objects into React components.
