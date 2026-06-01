# 📚 Session 09 — Assignment
### *"Challenge yourself to master the non-blocking stream."*

---

> ⏱️ **Estimated Time:** 1 – 1.5 hours
> 📅 **Due:** Before Session 10 begins
> 📤 **Submission:** Share your **live Railway URL** to your FastNews service
> 🎯 **Goal:** Expand your reactive WebFlux service with dynamic data generation and more complex streams.

---

## 📤 SUBMISSION

Send your instructor the live link to your `/api/news/live` endpoint.

---

## 📋 The Challenge

Right now, your `/api/news/stream` endpoint returns exactly three hardcoded strings, waits 2 seconds between each, and then stops.

Your challenge is to build a **never-ending stream** of news alerts. It should generate a new random news alert every 1 second, indefinitely, until the client closes the browser.

### Task 1: Add a "Live" News Stream Endpoint

1. In your `NewsController`, add a new method:

```java
@GetMapping(value = "/api/news/live", produces = org.springframework.http.MediaType.TEXT_EVENT_STREAM_VALUE)
public Flux<String> getLiveInfiniteNews() {
    // TODO: Build an infinite Flux
    return null;
}
```

2. **How to build an infinite stream:**
In WebFlux, you can use `Flux.interval(Duration.ofSeconds(1))` to create a stream that emits a tick (0, 1, 2, 3...) every second. You can then `.map()` that tick into a string.

Use this structure:
```java
String[] companies = {"Apple", "Google", "Tesla", "Microsoft"};
String[] events = {"stock drops 5%", "announces new product", "hires new CEO", "reports record profits"};

return Flux.interval(Duration.ofSeconds(1))
    .map(tick -> {
        // Randomly pick a company and an event
        // Return a string like: "Alert 1: Tesla announces new product"
        return "Alert " + tick + ": " + company + " " + event;
    });
```

*(Hint: Use `java.util.Random` to pick random elements from the arrays).*

### Task 2: Deploy and Test

1. Commit and push your code to GitHub.
2. Wait for Railway to finish deploying (watch the logs!).
3. Open your browser and go to `https://your-app.up.railway.app/api/news/live`.

**Expected Result:**
The browser should show a blank screen initially. Then, every 1 second, a new random headline should appear on the screen. It should continue running forever as long as you leave the browser tab open.

### Task 3: Reflection

Create a file named `Session_09_Reflection.md` in your GitHub repository and answer these two questions based on what you just built:

1. **The Blocking Question:** If you built this same infinite stream using traditional Spring MVC (a blocking `while(true)` loop), what would happen to the server if 100 users visited the URL at the same time?
2. **The Reactive Answer:** How does Spring WebFlux handle 100 users hitting the `/api/news/live` endpoint differently? (Think about the Netty event loop from Session 4).

---

## 🏆 BONUS — Reactive Zip

WebFlux has a powerful operator called `.zip()`. It takes two different `Flux` streams and zips them together into one.

Create a third endpoint `/api/news/weather`.
Create two streams:
- `Flux<String> cities = Flux.just("London", "New York", "Tokyo", "Lagos");`
- `Flux<Integer> temps = Flux.just(15, 22, 28, 33);`

Research how to use `Flux.zip()` to combine them so the endpoint outputs:
```
"London: 15°C"
"New York: 22°C"
...
```

---

*Session 09 Assignment | Building Java Web Applications with Spring Framework*
*© 2024 Aptech Limited*
