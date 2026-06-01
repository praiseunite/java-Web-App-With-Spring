# ⚡ Session 06 — Working with WebFlux & Reactive Programming
### *"Traditional programming is a factory with 100 workers who each do one job and then wait. Reactive programming is one chef who never stops moving."*

---

> ⏱️ **Session Duration:** 2 Hours
> 📖 **Book Reference:** Spring and Spring Boot with Jakarta EE Web Applications — Session 4
> 🔗 **Builds On:** Session 02 (Spring MVC), Session 04 (Spring Data)
> 🎯 **Session Goal:** Understand WHY reactive programming exists, WHAT Spring WebFlux is, HOW it compares to Spring MVC, and build your first asynchronous program.
> ⚠️ **Honest Warning:** This is the most conceptually challenging session so far. Do not worry if it doesn't click immediately. By the end, you will understand it well enough to write the code.

---

## 📍 Table of Contents
1. [The Big Problem: Why Blocking is Bad](#-part-1-the-big-problem-why-blocking-is-bad-20-mins)
2. [What is Reactive Programming?](#-part-2-what-is-reactive-programming-20-mins)
3. [Spring WebFlux — The Non-Blocking Web Layer](#-part-3-spring-webflux-20-mins)
4. [Mono and Flux — The Two Building Blocks](#-part-4-mono-and-flux---the-two-building-blocks-20-mins)
5. [Spring MVC vs Spring WebFlux — Side by Side](#-part-5-spring-mvc-vs-spring-webflux-15-mins)
6. [Building Your First WebFlux App — Step by Step](#-part-6-building-your-first-webflux-app-25-mins)
7. [Session Summary](#-session-summary)

---

## 💥 PART 1: The Big Problem — Why Blocking is Bad (20 mins)

### 🎬 A Story: The Bank Teller

Imagine you walk into a bank with 1,000 people waiting in a single line.

There is only **one teller** at the counter.

- **Person 1** walks up and asks for a money transfer.
- The teller starts the process, but the banking system is slow — it takes 5 seconds.
- So the teller **just stands there. Doing absolutely nothing.** Staring at the screen. Frozen.
- For 5 whole seconds, the teller helps no one else.
- The 999 people behind Person 1 are all waiting.

That is **blocking**. And that is exactly what Spring MVC (and traditional web servers) do.

---

### 🧵 How Traditional Spring MVC Works (The Thread-Per-Request Model)

When a request comes into your Spring MVC app:
1. Spring grabs one **thread** from a pool of threads (think of threads as workers).
2. That thread handles the request.
3. If the request needs to **query a database** (which takes time), the thread **sits and waits**. It does nothing. It is completely frozen. This is called **blocking I/O**.
4. Only when the database responds does the thread continue.
5. Only then is the thread freed up to handle a new request.

```
Thread 1: [→ Request A starts] [... WAITING for DB ...] [→ Sends response] [FREE]
Thread 2: [→ Request B starts] [... WAITING for DB ...] [→ Sends response] [FREE]
Thread 3: [→ Request C starts] [... WAITING for DB ...] [→ Sends response] [FREE]
...
Thread 200: [→ Last thread] [... WAITING for DB ...]
New Request: ❌ NO THREADS AVAILABLE. USER MUST WAIT OR GET AN ERROR.
```

**What happens when 10,000 users visit your app at the same time?**
You'd need 10,000 threads. Each thread uses memory. You run out of memory. Your server crashes.

---

### 🏭 The Analogy: The Frozen Factory Worker

Think of a thread like a factory worker on an assembly line.

**Old Way (Blocking):**
The worker picks up a part, puts it in a machine, and then **stands completely still with arms folded** waiting for the machine to finish (10 seconds). Only then does the worker take out the finished part and move to the next task.

For 10 seconds: **Zero productivity. Complete waste of human time.**

**New Way (Non-Blocking / Reactive):**
The worker puts the part in the machine, **immediately turns around and starts working on the next part** while the machine runs in the background. When the machine beeps (signals it's done), the worker comes back and collects the finished part.

**This is reactive programming.** The worker (thread) is never idle.

![Blocking vs Reactive](./Assets/reactive_vs_blocking.png)

---

## 🔄 PART 2: What is Reactive Programming? (20 mins)

### The Official Definition (Simplified)

> **Reactive Programming** is a style of programming where you describe **what should happen** when data becomes available, rather than **waiting** for the data right now.

Instead of:
```
"Go to the database, WAIT for data, then do something with it."
```

You say:
```
"When data arrives from the database, THEN do this with it. In the meantime, go handle other things."
```

---

### 🔔 The Real-World Analogy: Notifications

Think about how you order food on a delivery app.

**Old Way (Blocking):** You stand outside the restaurant door, watching the kitchen through a window, not moving until your food appears. You cannot do anything else.

**Reactive Way (Event-driven):** You place the order and go sit at your desk and do your work. When the delivery arrives, your phone **sends you a notification** and you go collect it.

- You are **not blocked**. You are free to do other things.
- When the food is ready (the **event** happens), you **react** to it.

This is exactly how reactive programming works:
- **Event:** "Database query is complete."
- **React:** "Now process the data and send a response to the browser."

---

### The Reactive Manifesto (4 Core Principles)

The Reactive Manifesto is a document signed by thousands of engineers that defines what reactive systems must be. Spring WebFlux is built on all 4 principles:

| Principle | What It Means |
|---|---|
| **Responsive** | The system responds quickly, even under heavy load |
| **Resilient** | If one part fails, the whole system doesn't crash |
| **Elastic** | Can scale up (more traffic) or scale down (less traffic) |
| **Message-Driven** | Components communicate through asynchronous messages (events) |

---

### Project Reactor — The Engine Under WebFlux

Spring WebFlux is built on top of a library called **Project Reactor**.
Project Reactor gives us two classes that are the foundation of everything reactive in Spring:

1. **`Mono<T>`** — Represents a single item that will arrive later (0 or 1 result)
2. **`Flux<T>`** — Represents a stream of items that will arrive later (0 to N results)

We will cover these deeply in Part 4.

---

## 🌊 PART 3: Spring WebFlux (20 mins)

### What is Spring WebFlux?

**Spring WebFlux** is Spring's **reactive web framework**. It is the non-blocking alternative to Spring MVC.

- Spring MVC was released in 2003.
- Spring WebFlux was added in Spring 5 (2017) to handle modern high-traffic use cases.
- Both can exist in the same Spring Boot project (just on different endpoints).

![WebFlux Architecture](./Assets/webflux_architecture.png)

---

### The Key Architecture Differences

#### Spring MVC uses Tomcat with a Thread Pool:
```
[Requests come in]
     ↓
[Thread Pool: 200 threads max]
     ↓ (each request gets ONE thread)
[Thread handles request, BLOCKS waiting for DB]
     ↓
[Thread returns to pool when done]
```
**Problem:** If 200 requests are all waiting for their databases at the same time, the 201st request gets no thread and fails.

#### Spring WebFlux uses Netty with an Event Loop:
```
[Requests come in — thousands of them]
     ↓
[Small fixed set of Event Loop threads — e.g., 8 threads]
     ↓ (thread registers callback: "tell me when data arrives")
[Thread is IMMEDIATELY free to take the next request]
     ↓
[When DB responds, Event Loop fires the callback]
     ↓
[Thread processes the result and sends response]
```
**Result:** 8 threads can handle 10,000 concurrent connections. No blocking. No waiting.

---

### Two Ways to Write WebFlux Code

Spring WebFlux gives you two programming styles:

**Style 1: Annotation-Based (Familiar — looks just like Spring MVC!)**
```java
@RestController
public class StudentController {

    @GetMapping("/students")
    public Flux<Student> getAllStudents() {  // Returns Flux, not List!
        return studentRepository.findAll();
    }
    
    @GetMapping("/students/{id}")
    public Mono<Student> getStudentById(@PathVariable int id) {  // Returns Mono, not Optional!
        return studentRepository.findById(id);
    }
}
```

**Style 2: Functional (Advanced — for complex routing logic)**
```java
@Configuration
public class StudentRouter {
    @Bean
    public RouterFunction<ServerResponse> routes(StudentHandler handler) {
        return RouterFunctions
            .route(GET("/students"), handler::getAll)
            .andRoute(GET("/students/{id}"), handler::getById);
    }
}
```

> 📌 **For this session, we use Style 1 (Annotation-Based)** — because it looks almost identical to what you already know from Spring MVC. The only difference is the return type!

---

## 🧪 PART 4: Mono and Flux — The Two Building Blocks (20 mins)

These are the two most important classes in reactive Spring. You must understand them before writing any WebFlux code.

---

### 🔵 Mono\<T\> — "I will give you exactly 0 or 1 thing, but not right now."

Think of `Mono` like an **online order confirmation email**.
- You placed one order.
- You don't have the item yet.
- At some point in the future, you will get exactly **one** item (or nothing if the order fails).

```java
// TRADITIONAL (Blocking) — returns the data RIGHT NOW
Student student = repository.findById(1);  // Waits. Blocks.

// REACTIVE (Non-Blocking) — returns a PROMISE of data
Mono<Student> studentMono = repository.findById(1);  // Returns immediately! No waiting.
// "When the database eventually gives you the student, DO THIS with them:"
studentMono.map(student -> student.getName()); // Defines what to do WHEN data arrives
```

**Mono is used when you expect:** Zero or one result.
- Finding a single record by ID
- Saving one record (returns the saved record)
- Deleting one record

---

### 🟢 Flux\<T\> — "I will give you 0 to N things, as a continuous stream."

Think of `Flux` like a **live news ticker on a TV screen**.
- Items (news headlines) appear one by one, over time.
- There might be 5 headlines or 500. You don't know upfront.
- You react to each one as it arrives.

```java
// TRADITIONAL (Blocking) — loads ALL students into memory at once
List<Student> allStudents = repository.findAll();  // Downloads everything. Blocks.

// REACTIVE (Non-Blocking) — streams students one by one as they come
Flux<Student> studentFlux = repository.findAll();  // Returns immediately!
// As each student arrives from the database, DO THIS:
studentFlux.filter(s -> s.getGrade().equals("A")); // Only show A-grade students
```

**Flux is used when you expect:** A collection/stream of results.
- Getting all records from a table
- Getting search results
- Real-time event streams (stock prices, chat messages, sensor data)

---

### The Subscribe / Publish Pattern (The Push Model)

In traditional (blocking) Java, you **PULL** data:
```java
Student s = findById(1);  // YOU pull the data from the database
System.out.println(s.getName()); // Then YOU process it
```

In reactive Java, you **SUBSCRIBE** and data is **PUSHED** to you:
```java
Mono<Student> mono = findById(1);  // Nothing happens yet! The database wasn't even called.

// Only when you subscribe does the database query actually run.
// Spring WebFlux calls subscribe() automatically when an HTTP request comes in.
mono.subscribe(
    student -> System.out.println("Got: " + student.getName()), // onNext: data arrived
    error   -> System.out.println("Error: " + error.getMessage()), // onError: something went wrong
    ()      -> System.out.println("Done!")                          // onComplete: no more data
);
```

> 💡 **Key Insight:** In Spring WebFlux controllers, you **never call `.subscribe()` yourself**. You just **return the `Mono` or `Flux`**, and the framework subscribes for you when an HTTP request arrives. This is the magic.

---

## ⚖️ PART 5: Spring MVC vs Spring WebFlux (15 mins)

![MVC vs WebFlux Comparison](./Assets/mvc_vs_webflux_comparison.png)

### When Should You Choose Each?

**Choose Spring MVC when:**
- ✅ You are building a standard CRUD web application
- ✅ Your team is junior or learning Spring
- ✅ You are using a traditional database (MySQL via JDBC)
- ✅ Traffic is moderate (thousands, not millions of users)
- ✅ You need Thymeleaf for server-side HTML rendering

**Choose Spring WebFlux when:**
- ✅ You expect extremely high traffic (millions of concurrent users)
- ✅ You are building a real-time streaming feature (live chat, live sports scores)
- ✅ Your app mostly calls external APIs (waiting for other services)
- ✅ You are using a reactive database driver (R2DBC for MySQL, MongoDB reactive)
- ✅ You are building microservices that call many other microservices

> 🛑 **Important Gotcha:** If you mix a WebFlux controller with a blocking JDBC call, you completely destroy the benefit of WebFlux. You must use reactive all the way from the HTTP layer down to the database layer (using R2DBC instead of JDBC).

---

## 💻 PART 6: Building Your First WebFlux App — Step by Step (25 mins)

> 🖐️ **Hand-Holding Mode ON** — We do every step together.

For this session, we will keep it simple. We will build a **reactive API** that serves student data — **without a database** (we use in-memory data so we can focus on the WebFlux concepts, not R2DBC setup).

---

### Step 6.1: Create a New Project on start.spring.io

Go to `https://start.spring.io/` and fill in:

| Field | Value |
|---|---|
| Project | Maven |
| Language | Java |
| Spring Boot | 3.2.x |
| Group | com.aptech |
| Artifact | `webflux-demo` |
| Package name | `com.aptech.webflux` |
| Packaging | Jar |
| Java | 17 |

**Dependencies to add:**
| Dependency | Why |
|---|---|
| **Spring Reactive Web** | This is WebFlux — the non-blocking web layer |
| **Spring Boot DevTools** | Auto-restart when you save a file |

> ⚠️ **Do NOT add Spring Web.** Adding both Spring Web and Spring Reactive Web causes a conflict. Choose one. Today we choose Reactive Web.

Click **Generate**, unzip, and open in IntelliJ.

---

### Step 6.2: Notice What's Different in pom.xml

Open `pom.xml`. You will see:
```xml
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-webflux</artifactId>
</dependency>
```

Instead of `spring-boot-starter-web`. That single word — `webflux` — switches the entire web stack from Tomcat (blocking) to Netty (non-blocking).

Also look at `application.properties` and add just this line:
```properties
server.port=8080
```

---

### Step 6.3: Create the Student Model

Create package `com.aptech.webflux.model` and file `Student.java`:

```java
package com.aptech.webflux.model;

public class Student {
    private int id;
    private String name;
    private String course;
    private String grade;

    // Constructor, Getters, Setters
    public Student() {}
    public Student(int id, String name, String course, String grade) {
        this.id = id; this.name = name;
        this.course = course; this.grade = grade;
    }
    // (add all getters and setters)
}
```

---

### Step 6.4: Create the Reactive Controller

Create package `com.aptech.webflux.controller` and file `StudentController.java`.

**Study the return types carefully — this is the big difference from Spring MVC!**

```java
package com.aptech.webflux.controller;

import com.aptech.webflux.model.Student;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.Duration;
import java.util.List;

@RestController
@RequestMapping("/students")
public class StudentController {

    // Our in-memory "database"
    private static final List<Student> students = List.of(
        new Student(1, "Alice Johnson",  "Spring MVC",     "A"),
        new Student(2, "Bob Martins",    "Spring Boot",    "B"),
        new Student(3, "Charlie Okafor", "Spring Security","A"),
        new Student(4, "Diana Adeyemi",  "WebFlux",        "B"),
        new Student(5, "Emeka Chukwu",   "Microservices",  "C")
    );

    // ── GET ALL: Returns Flux (many items) ──────────────────
    // Traditional MVC would return: List<Student>
    // WebFlux returns:              Flux<Student>
    @GetMapping
    public Flux<Student> getAllStudents() {
        return Flux.fromIterable(students);
        // Flux.fromIterable() wraps a regular List into a reactive Flux
    }

    // ── GET ONE: Returns Mono (one item) ───────────────────
    // Traditional MVC would return: Student (or Optional<Student>)
    // WebFlux returns:              Mono<Student>
    @GetMapping("/{id}")
    public Mono<Student> getStudentById(@PathVariable int id) {
        return Mono.justOrEmpty(
            students.stream().filter(s -> s.getId() == id).findFirst()
        );
        // Mono.justOrEmpty() wraps an Optional into a reactive Mono
        // If the student doesn't exist, it completes empty (no 404 error automatically —
        // we'll handle 404 properly in Step 6.5)
    }

    // ── STREAMING: The POWER FEATURE of WebFlux ────────────
    // This sends one student every second as a live stream
    // Your browser will see them appear one by one, not all at once!
    @GetMapping(value = "/stream", produces = "text/event-stream")
    public Flux<Student> streamStudents() {
        return Flux.fromIterable(students)
                   .delayElements(Duration.ofSeconds(1));
        // delayElements(1 second) — emit one item every 1 second
        // produces = "text/event-stream" — Server-Sent Events (SSE) format
        // This is something Spring MVC CANNOT do!
    }
}
```

---

### Step 6.5: Handle 404 (Not Found) with Mono

When an ID doesn't exist, we must return a proper HTTP 404 Not Found. Here's the reactive way:

```java
@GetMapping("/{id}")
public Mono<ResponseEntity<Student>> getStudentById(@PathVariable int id) {
    return Mono.justOrEmpty(
        students.stream().filter(s -> s.getId() == id).findFirst()
    )
    .map(student -> ResponseEntity.ok(student))        // Found → 200 OK
    .defaultIfEmpty(ResponseEntity.notFound().build()); // Not found → 404
}
```

---

### Step 6.6: Run and Test the App

1. Click the green Play button. 
2. In the IntelliJ console, look for: **`Netty started on port 8080`** ← This confirms WebFlux (not Tomcat) is running!
3. Open your browser and test these URLs:

| URL | What You See |
|---|---|
| `http://localhost:8080/students` | All 5 students as JSON |
| `http://localhost:8080/students/1` | Just Alice's data |
| `http://localhost:8080/students/99` | Empty response (404) |
| `http://localhost:8080/students/stream` | Students appear one by one, every second! ← This is reactive streaming! |

---

## 📝 SESSION SUMMARY

### Key Takeaways

| Concept | Plain English |
|---|---|
| **Blocking I/O** | Thread freezes while waiting for data. Cannot serve other users. |
| **Non-Blocking I/O** | Thread registers a callback and immediately handles other requests. |
| **Reactive Programming** | A style where you say "what to do WHEN data arrives" rather than "wait for data now." |
| **Spring WebFlux** | Spring's non-blocking web framework. Runs on Netty, not Tomcat. |
| **Project Reactor** | The reactive library WebFlux is built on. Provides `Mono` and `Flux`. |
| **`Mono<T>`** | A reactive type for 0 or 1 result (like `Optional` but non-blocking). |
| **`Flux<T>`** | A reactive type for 0 to N results (like a `List` but streamed non-blocking). |
| **Event Loop** | Netty's model — a small number of threads handle thousands of requests by never waiting. |
| **SSE (Server-Sent Events)** | A protocol for streaming data to a browser in real-time. Only possible with WebFlux. |

---

### ❓ Check Your Understanding

1. You have 200 threads in Tomcat. 200 users all make requests that query a slow database taking 5 seconds each. What happens to the 201st user?
2. In your own words, what is the difference between `Mono` and `Flux`? Give a real-life example of when you'd use each.
3. Why can't you just use a regular JDBC database driver with WebFlux?
4. What single word in `pom.xml` switches the server from Tomcat to Netty?
5. What does `produces = "text/event-stream"` do on a controller method?

---

> 👉 **Next Step:** [02_In_Class_Task.md](./02_In_Class_Task.md)
