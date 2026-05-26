# ✏️ Session 01 — In-Class Task
### *"Let's do this together, step by step."*

---

> ⏱️ **Estimated Time:** 30–40 minutes (Do this with your instructor present)
> 📌 **Rule:** Do NOT rush. Do NOT copy-paste. Type every line yourself.
> 💬 **If you get stuck:** Raise your hand immediately. No silent suffering!

---

## 🎯 What You Will Build Today

By the end of this task, you will have created a Spring application that displays a **"Hello, World!"** message in the browser when you visit `http://localhost:8080/hello`.

This is your **first working Spring web page**. Small? Yes. Powerful? Also yes — because you are learning the **same pattern** that powers billion-dollar apps.

---

## ✅ Pre-Check: Make Sure Your Setup Works

Before we start, quickly confirm:

- [ ] I can open IntelliJ IDEA
- [ ] I have a project open (from the lecture — `spring-intro`)
- [ ] When I run the project, I see "Tomcat started on port 8080" in the console

If any of these are not checked, tell your instructor NOW.

---

## 🚶 Step-by-Step Task

---

### 📁 Step 1: Find the Right Folder

In IntelliJ, look at the **Project panel on the left side**.

Navigate to:
```
src → main → java → com → aptech → springintro
```

You should see `SpringIntroApplication.java` there already.

**We are going to create a new file in that same folder.**

---

### 📄 Step 2: Create a New Java File

1. **Right-click** on the `springintro` folder (in the project panel)
2. Click **New** → **Java Class**
3. Name it exactly: `HelloController`
4. Make sure it says **Class** (not Interface or Enum)
5. Press **Enter**

A new file `HelloController.java` will open. It should look like this:
```java
package com.aptech.springintro;

public class HelloController {
    
}
```

---

### ✍️ Step 3: Add the Code — One Line at a Time

We will now turn this empty class into a working web controller. Type (do not paste) each addition as explained.

#### Addition 1: Tell Spring "This is a web controller"

Add `@RestController` just above the word `public`:

```java
package com.aptech.springintro;

import org.springframework.web.bind.annotation.RestController;

@RestController                          // ← ADD THIS LINE
public class HelloController {
    
}
```

> **What did we just do?**
> `@RestController` is an **annotation** — think of it as a sticky note you put on the class.
> It tells Spring: *"Hey! This class handles web requests. Pay attention to it."*
> The `import` line on top tells Java where to find the `@RestController` definition.

---

#### Addition 2: Create a Method That Handles a URL

Now, inside the curly braces `{ }` of the class, add this:

```java
package com.aptech.springintro;

import org.springframework.web.bind.annotation.GetMapping;     // ← NEW import
import org.springframework.web.bind.annotation.RestController;

@RestController
public class HelloController {

    @GetMapping("/hello")                // ← ADD THIS
    public String sayHello() {           // ← ADD THIS
        return "Hello, World! 🌍";       // ← ADD THIS
    }                                    // ← ADD THIS

}
```

> **What did we just do?**
>
> - `@GetMapping("/hello")` — This is another sticky note. It says: *"When someone visits the URL `/hello`, run the method below me."*
> - `public String sayHello()` — This is a **method** (a function). It has a job: return text.
> - `return "Hello, World! 🌍"` — This is the text we send back to the browser.
>
> **The flow in plain English:**
> *Browser asks for `/hello` → Spring sees `@GetMapping("/hello")` → Spring calls `sayHello()` → `sayHello()` returns the text → Browser shows the text*

---

### ▶️ Step 4: Run the Application

1. Find `SpringIntroApplication.java` in the project panel
2. Click the **green play button** ▶ next to `public static void main`
3. Watch the console at the bottom

You should see:
```
  .   ____          _            __ _ _
 /\\ / ___'_ __ _ _(_)_ __  __ _ \ \ \ \
...
Started SpringIntroApplication in 1.234 seconds (JVM running for 1.567)
```

---

### 🌐 Step 5: See It in the Browser

1. Open your browser (Chrome, Firefox, Edge — any is fine)
2. In the address bar, type: `http://localhost:8080/hello`
3. Press Enter

**You should see:**
```
Hello, World! 🌍
```

### 🎉 YOU DID IT!

You just built your first Spring web endpoint. A real browser just asked your Java code a question, and your Java code answered back. That is web development.

---

## 🤔 Understanding What Happened (The Full Picture)

Let's trace exactly what happened when you typed `http://localhost:8080/hello`:

```
1. Your browser sent an HTTP GET request to port 8080

2. Spring Boot's embedded Tomcat server received the request

3. Spring's Dispatcher Servlet (the traffic police) looked at the URL "/hello"

4. It found your @GetMapping("/hello") annotation in HelloController

5. It called the sayHello() method

6. sayHello() returned the String "Hello, World! 🌍"

7. Spring sent that String back as an HTTP response

8. Your browser displayed it
```

**The beautiful thing?** You only wrote 3 lines of code. Spring handled steps 2, 3, 4, and 7 automatically.

---

## 🚀 Bonus Challenge (If you finish early)

Try adding a **second endpoint**. Make it respond to `/greet` and return your own name:

```java
@GetMapping("/greet")
public String greetMe() {
    return "Welcome, [Your Name]! You are a Spring developer now! 🚀";
}
```

Then visit `http://localhost:8080/greet` in your browser.

---

## 💬 Reflection Questions

Answer these in your own words (no googling — just think):

1. What would happen if you changed `/hello` to `/goodbye` in `@GetMapping`?
2. What if you changed the text inside `return "..."` to your name?
3. What is the difference between `@RestController` and just `public class`?

---

> ✅ When you are done, show your instructor the browser with "Hello, World!" displayed.
>
> 👉 **Next Step:** [03_Assignment.md](./03_Assignment.md)
