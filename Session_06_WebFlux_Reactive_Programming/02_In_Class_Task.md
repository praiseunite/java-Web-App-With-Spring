# ✏️ Session 06 — In-Class Task
### *"First, we translate. Then we create."*

---

> ⏱️ **Estimated Time:** 50 minutes
> 🎯 **Goal:** You will take the WebFlux app we built together in the lecture and **extend it** in three ways:
> 1. Add reactive filtering and transformation with Reactor operators.
> 2. Create a live-streaming news-ticker style endpoint.
> 3. Understand what your Spring MVC code looks like converted to WebFlux.

---

## ✅ Pre-Check
- [ ] My `webflux-demo` project is open in IntelliJ.
- [ ] The app runs and I can see students at `http://localhost:8080/students`.
- [ ] IntelliJ console says `Netty started on port 8080`.

---

## 🔧 Task 1: Reactor Operators — Transforming a Flux (15 mins)

Reactor (the library behind WebFlux) has powerful **operators** — small chainable methods that let you transform, filter, and map reactive streams.

Think of them like **cooking instructions**: "Take the raw ingredients (Flux), peel them (filter), chop them (map), then serve (return to client)."

Open `StudentController.java` and add these new endpoints:

### Endpoint 1: Filter students by grade
```java
// GET /students/grade/A  → Returns only A-grade students
@GetMapping("/grade/{grade}")
public Flux<Student> getStudentsByGrade(@PathVariable String grade) {
    return Flux.fromIterable(students)
               .filter(s -> s.getGrade().equalsIgnoreCase(grade));
    // .filter() is like a sieve — only items that pass the test come through
}
```

### Endpoint 2: Return only names (map transformation)
```java
// GET /students/names  → Returns just the names, not the full Student objects
@GetMapping("/names")
public Flux<String> getAllStudentNames() {
    return Flux.fromIterable(students)
               .map(s -> s.getName()); // .map() transforms each Student into just their name
}
```

### Endpoint 3: Count students (aggregation)
```java
// GET /students/count  → Returns the total count as a Mono<Long>
@GetMapping("/count")
public Mono<Long> countStudents() {
    return Flux.fromIterable(students)
               .count(); // .count() reduces a Flux into a single Mono<Long>
}
```

**Test each in your browser:**
- `http://localhost:8080/students/grade/A` → Should show only Alice and Charlie
- `http://localhost:8080/students/names` → Should show just a list of names
- `http://localhost:8080/students/count` → Should show `5`

---

## ⚡ Task 2: Build a Live Data Stream (15 mins)

This is what makes WebFlux special. You will create an endpoint that streams data to your browser in **real time**, one item at a time, with a delay between each one — just like a live news ticker, stock price feed, or sports score update.

### Step 1: Add this endpoint to the Controller:
```java
import java.time.Duration;
import org.springframework.http.MediaType;

// GET /students/live-feed
// This streams students one every 2 seconds as Server-Sent Events (SSE)
@GetMapping(value = "/live-feed", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
public Flux<Student> liveFeed() {
    return Flux.fromIterable(students)
               .delayElements(Duration.ofSeconds(2))
               .log(); // .log() prints each reactive event to the IntelliJ console
}
```

### Step 2: Test the live stream
1. Open your browser and navigate to `http://localhost:8080/students/live-feed`.
2. **Watch carefully.** The page should not load all data at once.
3. After 2 seconds: First student appears.
4. After 4 seconds: Second student appears.
5. After 6 seconds: Third student appears... and so on.

This is **live streaming**. The browser stays connected to your server, and data is **pushed** to it as it becomes available. This is **impossible** in traditional Spring MVC.

### Step 3: Watch the IntelliJ console
Because we added `.log()`, you should see messages like:
```
[main] INFO reactor.Flux.PeekFuseable.1 - | onSubscribe
[main] INFO reactor.Flux.PeekFuseable.1 - | request(unbounded)
[parallel-1] INFO reactor.Flux.PeekFuseable.1 - | onNext(Student{name='Alice Johnson'})
[parallel-1] INFO reactor.Flux.PeekFuseable.1 - | onNext(Student{name='Bob Martins'})
...
[parallel-1] INFO reactor.Flux.PeekFuseable.1 - | onComplete()
```
See those `onNext`, `onComplete` events? That is the **Reactive Streams protocol** in action.

---

## 🔁 Task 3: Translate MVC to WebFlux (20 mins)

Here is a traditional Spring MVC controller (similar to what you've written in Session 2):

```java
// --- SPRING MVC VERSION (what you KNOW) ---
@Controller
public class OldStudentController {

    @GetMapping("/students")
    public String list(Model model) {
        List<Student> all = studentRepo.findAll();  // blocks and waits
        model.addAttribute("students", all);
        return "students";  // returns HTML page name
    }

    @GetMapping("/students/{id}")
    public String detail(@PathVariable int id, Model model) {
        Student s = studentRepo.findById(id).orElse(null);
        model.addAttribute("student", s);
        return "student-detail";  // returns HTML page name
    }
}
```

**Your Task:** Translate the above into a WebFlux `@RestController`.

Rules for translating:
1. Change `@Controller` → `@RestController`
2. Change return types: `List<Student>` → `Flux<Student>`, `Student` → `Mono<Student>`
3. Remove the `Model` parameter (REST APIs don't render HTML — they return JSON directly)
4. Remove the return String (view names). Return the reactive type directly.
5. Use `Flux.fromIterable()` to wrap your List.
6. Use `Mono.justOrEmpty()` to wrap an Optional.

Write your translated version in the space below and show your instructor:

```java
// --- YOUR SPRING WEBFLUX VERSION ---
@RestController
public class NewStudentController {

    @GetMapping("/students")
    // Your code here...

    @GetMapping("/students/{id}")
    // Your code here...
}
```

---

## 🤔 Reflection Questions

Answer these before leaving:

1. In Task 2, why did you have to add `produces = MediaType.TEXT_EVENT_STREAM_VALUE` for the live feed? What would happen if you removed it?
2. Look at the `.log()` output in the IntelliJ console. What is the difference between `onNext`, `onComplete`, and `onError`?
3. In your translated controller (Task 3), you returned `Flux<Student>`. Who actually calls `.subscribe()` on that Flux? You didn't call it yourself!
4. If your app has **100 concurrent live-feed subscribers**, how many threads is Netty using? (Hint: check your console for `ioWorkerCount` or look at how many `parallel-X` thread names you see)

---

> ✅ Show your instructor: the browser displaying the live stream (students appearing one by one).
>
> 👉 **Next:** [03_Assignment.md](./03_Assignment.md)
