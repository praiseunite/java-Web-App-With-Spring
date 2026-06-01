# 📚 Session 06 — Assignment
### *"Now you know the theory. Go find the problem it solves."*

---

> ⏱️ **Estimated Time:** 1.5 – 2 hours
> 📅 **Due:** Before Session 07 begins
> 📤 **Submission:** Push to GitHub and share your repo link
> 🎯 **Goal:** Build a standalone reactive WebFlux app that demonstrates real-world async patterns.

---

## 📤 SUBMISSION
```bash
git add .
git commit -m "Session 06 Assignment: WebFlux Reactive App"
git push
```

---

## 📋 PART A — The Reactive Course Catalogue API

You will build a small reactive REST API for a **Course Catalogue** — a list of courses offered at Aptech.

### A1: Create the Data Model

Create `Course.java` in `com.aptech.webflux.model`:

| Field | Type | Description |
|---|---|---|
| `id` | `int` | Course ID |
| `title` | `String` | Course title (e.g., "Spring Boot") |
| `instructor` | `String` | Instructor name |
| `duration` | `int` | Duration in hours |
| `level` | `String` | "Beginner", "Intermediate", or "Advanced" |

### A2: Build the Reactive Controller

Create `CourseController.java` in `com.aptech.webflux.controller` with **all of these endpoints**:

| HTTP Method | URL | Return Type | Description |
|---|---|---|---|
| GET | `/courses` | `Flux<Course>` | Return all courses |
| GET | `/courses/{id}` | `Mono<ResponseEntity<Course>>` | Return one course (404 if not found) |
| GET | `/courses/level/{level}` | `Flux<Course>` | Return courses filtered by level |
| GET | `/courses/count` | `Mono<Long>` | Return total number of courses |
| GET | `/courses/stream` | `Flux<Course>` | Stream all courses, 1 per second, as SSE |

### A3: Add Reactor Operators

Use at least **3 different Reactor operators** in your controller. Here is your reference list:

| Operator | What It Does | Example |
|---|---|---|
| `.filter(predicate)` | Keep only items that pass the test | `.filter(c -> c.getDuration() > 10)` |
| `.map(function)` | Transform each item into something else | `.map(c -> c.getTitle().toUpperCase())` |
| `.sort(comparator)` | Sort items | `.sort(Comparator.comparing(Course::getTitle))` |
| `.take(n)` | Only take the first N items | `.take(3)` |
| `.skip(n)` | Skip the first N items | `.skip(2)` |
| `.count()` | Reduces Flux to Mono<Long> | `.count()` |
| `.distinct()` | Remove duplicate items | `.distinct()` |
| `.log()` | Print reactive events to console | `.log()` |

---

## 🔭 PART B — Preview of Session 7 (Read & Research)

> **Session 7 covers: Spring Security — Authentication & Authorization**
>
> Right now, our app is completely open. Anyone who knows the URL can access our student list, add students, or delete students. That is a very serious security problem.

### Think Before Session 7:

1. Open your browser and go to any of your endpoints. You can access them without logging in. Is this acceptable for a real HR system?
2. Research what **HTTP 401 Unauthorized** and **HTTP 403 Forbidden** mean. What is the difference?
3. Research: What does "Authentication" mean vs "Authorization"? They are different things that are often confused.
   - Hint: **Authentication** = "Who are you?" (Login check)
   - Hint: **Authorization** = "What are you allowed to do?" (Permission check)

### Tools to Look Up:
- What is **Basic Auth**? (Username + Password sent with every HTTP request)
- What is a **JWT Token**? (A small string that proves you are logged in)
- In Spring Security, what does `@PreAuthorize("hasRole('ADMIN')")` do?

---

## 🏆 BONUS: Understand `WebClient` (The Reactive HTTP Client)

In Spring MVC, if you wanted to call an external REST API from your server, you used `RestTemplate`. In WebFlux, `RestTemplate` is **deprecated**. The reactive replacement is `WebClient`.

**The Scenario:** The Aptech Portal wants to display the current time from a public API.

Write a new controller method using `WebClient`:

```java
// Add this bean to your main class or a @Configuration class:
@Bean
public WebClient webClient() {
    return WebClient.builder()
                    .baseUrl("http://worldtimeapi.org/api")
                    .build();
}

// Then inject it in your controller:
@Autowired
private WebClient webClient;

// GET /time → Calls an external API reactively and returns the result
@GetMapping("/time")
public Mono<String> getCurrentTime() {
    return webClient.get()
                    .uri("/timezone/Africa/Lagos")
                    .retrieve()
                    .bodyToMono(String.class);
    // This entire chain is NON-BLOCKING.
    // While waiting for worldtimeapi.org to respond,
    // the thread handles other requests!
}
```

Test it: `http://localhost:8080/time` should return the current time in Lagos from an external API — all reactively!

---

## 📝 Concept Questions (Answer in comments in your code or as a README)

1. You have a `Flux<Course>` of 50 courses. You apply `.filter(...)` and only 5 match. Then you apply `.take(3)`. How many items does the final subscriber receive?
2. Why is `RestTemplate` deprecated in a WebFlux application?
3. What happens if you try to use a blocking JDBC call inside a WebFlux controller? Why is this dangerous?

---

> 💡 **Professor's Note:** Don't be discouraged if reactive thinking feels "backwards." Every experienced developer who learned reactive programming found it confusing at first. The click moment usually comes at session 7 or 8 when you see it all working together. Keep going.

---

*Session 06 Assignment | Building Java Web Applications with Spring Framework*
*© 2024 Aptech Limited*
