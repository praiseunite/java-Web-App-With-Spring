# 🌐 Session 02 — Creating Web Applications Using Spring MVC
### *"Now we build real web pages — not just plain text in a browser."*

---

> ⏱️ **Session Duration:** 2 Hours
> 📖 **Book Reference:** Spring and Spring Boot with Jakarta EE Web Applications — Chapter 2
> 🔗 **Builds On:** Session 01 (Spring basics, IoC, first running app)
> 🎯 **Session Goal:** Understand the MVC pattern deeply, build a real web page with dynamic data, and handle both GET and POST requests like a professional.

---

## 📍 Table of Contents
1. [Quick Recap of Session 1](#-part-0-quick-recap--bridge-to-today-10-mins)
2. [What is MVC and Why Does It Exist?](#-part-1-what-is-mvc-and-why-does-it-exist-20-mins)
3. [Spring MVC Architecture & Key Components](#-part-2-spring-mvc-architecture--key-components-25-mins)
4. [Creating Controllers](#-part-3-creating-controllers-20-mins)
5. [Creating Views with Thymeleaf](#-part-4-creating-views-with-thymeleaf-20-mins)
6. [The Model — Passing Data to Your View](#-part-5-the-model--passing-data-to-your-view-15-mins)
7. [Handling HTTP Requests and Responses](#-part-6-handling-http-requests-and-responses-20-mins)
8. [Session Summary](#-session-summary)

---

## 🔁 PART 0: Quick Recap & Bridge to Today (10 mins)

### What we built last time:
In Session 1, you built a Spring app that returned plain text:
```
http://localhost:8080/hello → "Hello, World! 🌍"
```

That was impressive for a start. But here is a problem — **real websites don't show plain text.** They show beautiful pages with headers, buttons, tables, images, and forms.

### The gap we are filling today:

```
Session 1 Result:         Session 2 Result:
┌─────────────────┐       ┌──────────────────────────────┐
│                 │       │  🌐 Student Portal           │
│  Hello, World!  │  →→→  │  ┌────────────────────────┐  │
│                 │       │  │ Name    | Course        │  │
└─────────────────┘       │  │ John    | Spring MVC    │  │
  (plain text)            │  │ Mary    | Spring Boot   │  │
                          │  └────────────────────────┘  │
                          └──────────────────────────────┘
                             (a REAL dynamic web page)
```

Today we bridge that gap completely.

---

## 🍽️ PART 1: What is MVC and Why Does It Exist? (20 mins)

### 🤔 First, the problem it solves

Imagine you are building a student portal website. Without any structure, a junior developer might write code that looks like this — everything jumbled together:

```java
// ❌ The MESSY way — no structure, all in one place
public String handleStudentRequest() {
    // Fetch data from database
    List<Student> students = database.getAllStudents();
    
    // Build the HTML manually (nightmare!)
    String html = "<html><body><table>";
    for (Student s : students) {
        html += "<tr><td>" + s.getName() + "</td></tr>";
    }
    html += "</table></body></html>";
    
    // Handle business rules mixed in
    if (students.size() > 100) {
        sendAlertEmail();
    }
    
    return html;
}
```

**What's wrong with this?**
- The database code, HTML, and business logic are all mixed together
- If the designer wants to change how the page looks → they must touch Java code
- If the database changes → the HTML might break
- Testing any one piece means dealing with all the others
- It becomes impossible to manage as the app grows

**MVC is the solution.** It enforces a clean separation.

---

### 🍽️ The Restaurant Analogy (Deep Dive)

![MVC as a Restaurant](./Assets/mvc_restaurant_analogy.png)

Think of a full-service restaurant:

**The CUSTOMER (Browser):**
> Sits at the table. Says: *"I want jollof rice with chicken."*
> The customer does NOT go into the kitchen. They don't care HOW the food is made. They just want their order.

**The WAITER (Controller):**
> Receives the order. Writes it down.
> Goes to the kitchen and relays it: *"One jollof rice with chicken, table 5!"*
> When food is ready, brings it back to the customer on a nicely presented plate.
> The waiter is the **coordinator** — they talk to both the customer AND the kitchen.

**The KITCHEN — CHEF (Model):**
> The chef doesn't interact with customers directly.
> The chef's job is: **prepare the food (process the data).**
> Gets the raw ingredients (database records), cooks them (applies business logic), and hands the final dish to the waiter.

**The PRESENTATION — PLATE ARRANGEMENT (View):**
> The same jollof rice can be served on a plastic plate or fine china.
> The VIEW is how the data is **presented** — the HTML template, the colours, the layout.
> Changing the plate doesn't change the food. Changing the View doesn't change the data.

**The magic:** If the kitchen burns down, the restaurant still has waiters and menus. Each piece can change independently without breaking the others. This is the entire point of MVC.

---

### 📖 MVC — The Definition

| Letter | Stands For | In Spring | In Plain English |
|---|---|---|---|
| **M** | Model | Java objects / data | The food being prepared |
| **V** | View | Thymeleaf HTML templates | The plate — how it's presented |
| **C** | Controller | `@Controller` classes | The waiter — the coordinator |

---

## 🏗️ PART 2: Spring MVC Architecture & Key Components (25 mins)

![Spring MVC Architecture](./Assets/spring_mvc_architecture.png)

Let's trace exactly what happens from the moment a user types a URL to the moment they see a web page. This is the **most important thing to understand** in this session.

---

### The 7-Step Journey of a Web Request

```
User types: http://localhost:8080/students
```

#### STEP 1️⃣ — The Browser sends an HTTP Request
The browser packages up your request and sends it over the internet (or locally) to port 8080 on your machine.

> **Analogy:** The customer walks into the restaurant and sits down.

---

#### STEP 2️⃣ — The Dispatcher Servlet catches everything
**This is Spring MVC's secret weapon.**

The `DispatcherServlet` is a special component that Spring registers automatically. It sits at the front door of your application and **catches every single incoming request** — no exceptions.

> **Analogy:** Think of it as the restaurant's head waiter or maitre d'. Every customer who walks in must go through them first.

```
Every request → DispatcherServlet → (then decides where to send it)
```

You never write this class. Spring Boot sets it up automatically the moment you add `spring-boot-starter-web` to your pom.xml.

---

#### STEP 3️⃣ — Handler Mapping finds the right Controller
The `DispatcherServlet` asks the **HandlerMapping**: *"Hey, someone is asking for `/students`. Which Controller handles that?"*

The HandlerMapping scans all your `@Controller` classes and their `@GetMapping`/`@PostMapping` annotations to find the match.

> **Analogy:** The maitre d' checks the table assignments chart to see which waiter covers which section.

---

#### STEP 4️⃣ — The Controller runs YOUR code
The right `@Controller` method is called. This is where **your** code executes:
- It may fetch data from a database
- It may run some business logic
- It puts data into the **Model**
- It returns the name of the **View** to display

> **Analogy:** The assigned waiter takes the order, goes to the kitchen, and coordinates everything.

---

#### STEP 5️⃣ — The Model is filled with data
The Controller adds data to the `Model` object — a simple container like a tray. This data will be available in the HTML template later.

> **Analogy:** The kitchen prepares the jollof rice and puts it on a tray ready for serving.

---

#### STEP 6️⃣ — View Resolver finds the HTML template
The Controller returns a view name — a simple string like `"students"`. The **ViewResolver** translates this into an actual file path:

```
"students"  →  src/main/resources/templates/students.html
```

> **Analogy:** The waiter knows "table 5 ordered rice" means go to the kitchen station, not the bar.

---

#### STEP 7️⃣ — Thymeleaf merges data into the template
Thymeleaf takes your HTML file and the Model data, merges them together, and produces the final complete HTML page.

> **Analogy:** The chef plates the food beautifully, garnishes it, and hands it to the waiter. The waiter brings the finished plate to the customer.

The browser receives the final HTML and renders it as the web page you see.

---

### 🧩 Key Components — Summary Table

| Component | What it does | Analogy | Do you write it? |
|---|---|---|---|
| **DispatcherServlet** | Receives ALL requests, coordinates everything | Maitre d' at restaurant entrance | ❌ Spring writes it |
| **HandlerMapping** | Matches URL to the right Controller | Table assignment chart | ❌ Spring writes it |
| **Controller** | Your code — handles request, fills Model, picks View | Your waiter | ✅ YOU write it |
| **Model** | Container holding data for the View | The serving tray | ✅ YOU fill it |
| **ViewResolver** | Converts view name → actual file path | Kitchen station map | ❌ Spring writes it |
| **View (Thymeleaf)** | HTML template that displays data | The plated dish | ✅ YOU write it |

---

## 🎮 PART 3: Creating Controllers (20 mins)

### 🆚 @Controller vs @RestController — Which Do I Use?

This confuses a lot of beginners. Here is the definitive explanation:

| | `@RestController` | `@Controller` |
|---|---|---|
| **Returns** | Raw data (text, JSON) | A VIEW name (HTML page) |
| **Used for** | REST APIs (mobile apps, JSON) | Web pages (HTML for browser) |
| **Session 1** | ✅ We used this | — |
| **Session 2** | — | ✅ We use this now |

> **The rule of thumb:**
> - Building a **web page** humans will see? → `@Controller`
> - Building an **API** that another program talks to? → `@RestController`

---

### ✍️ Creating Your First Real Controller

```java
// Step 1: The annotation changes — @Controller not @RestController
@Controller
public class StudentController {

    // Step 2: @GetMapping still works the same way
    @GetMapping("/students")
    public String showStudentsPage(Model model) {
        //                         ↑
        // NEW! The Model parameter is automatically injected by Spring.
        // It's the "tray" you load data onto for the View.
        
        // Step 3: Put data INTO the model
        model.addAttribute("pageTitle", "Our Students");
        model.addAttribute("studentCount", 42);
        
        // Step 4: Return the VIEW NAME (not the data!)
        // Spring will look for: src/main/resources/templates/students.html
        return "students";
        //      ↑ This is the filename WITHOUT .html
    }
}
```

**The critical difference from Session 1:**
- Session 1: `return "Hello, World!"` → sent directly to browser as text
- Session 2: `return "students"` → Spring finds `students.html` and renders it

---

### 🗺️ URL Parameters — Reading Data FROM the URL

Sometimes the URL itself contains data. For example:
```
/students/1   ← the "1" is the student ID
/students/42  ← the "42" is a different student ID
```

**Using `@PathVariable`** to capture that data:

```java
@GetMapping("/students/{id}")
//                    ↑
// The curly braces { } mark a VARIABLE part of the URL
public String showOneStudent(@PathVariable int id, Model model) {
    //                        ↑
    // @PathVariable tells Spring: "get the {id} from the URL and put it here"
    
    // Now you can use 'id' in your code
    model.addAttribute("studentId", id);
    model.addAttribute("message", "Showing details for student #" + id);
    
    return "student-detail";
}
// Visiting /students/5  → id = 5
// Visiting /students/99 → id = 99
```

---

### 🔍 Query Parameters — Reading Data AFTER the `?`

Sometimes data comes after a `?` in the URL:
```
/search?name=John        ← ?name=John is a query parameter
/search?name=Mary&age=20 ← two query parameters
```

**Using `@RequestParam`** to read them:

```java
@GetMapping("/search")
public String searchStudents(
        @RequestParam String name,
        //             ↑ reads the "name" from ?name=...
        @RequestParam(required = false, defaultValue = "0") int minAge,
        //             ↑ optional parameter — won't crash if missing
        Model model) {
    
    model.addAttribute("searchName", name);
    model.addAttribute("results", "Searching for: " + name);
    
    return "search-results";
}
// Visiting /search?name=John       → name="John", minAge=0 (default)
// Visiting /search?name=Mary&age=20 → name="Mary", minAge=0 (age not mapped here)
```

---

## 🎨 PART 4: Creating Views with Thymeleaf (20 mins)

### 🤔 What is a Template Engine?

**The Problem it solves:**

Imagine you run a hotel and you want to send personalised emails to 500 guests. You don't write 500 different emails. You write ONE template:

```
Dear [GUEST_NAME],
Your booking for [ROOM_TYPE] on [CHECK_IN_DATE] is confirmed.
Thank you for choosing [HOTEL_NAME]!
```

Then you fill in the `[PLACEHOLDERS]` for each guest automatically. That's a template engine.

**Thymeleaf does the exact same thing for HTML:**

```html
<!-- Your Thymeleaf template (the blueprint) -->
<h1>Welcome, <span th:text="${studentName}">Placeholder Name</span>!</h1>
```

```
At runtime, Spring + Thymeleaf fills it in:
→ <h1>Welcome, John Doe!</h1>
```

---

### 📁 Where Do Template Files Go?

This is very important. Thymeleaf templates **must** go in this exact folder:

```
src/
└── main/
    └── resources/
        └── templates/       ← ALL your .html files go HERE
            ├── students.html
            ├── student-detail.html
            └── home.html
```

If you put them anywhere else, Spring will not find them. Remember this folder.

---

### 📝 Adding Thymeleaf to Your Project

First, add the dependency to `pom.xml`:

```xml
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-thymeleaf</artifactId>
</dependency>
```

That's all. Spring Boot auto-configures everything else.

---

### 🌿 Thymeleaf Syntax — The Essentials

Thymeleaf adds special `th:` attributes to normal HTML. The great thing: **it's still valid HTML** — your file opens fine in a browser even without Spring running.

#### 1. `th:text` — Display data from the Model

```html
<!-- In your Controller: model.addAttribute("greeting", "Hello, John!") -->

<!-- In your HTML template: -->
<h1 th:text="${greeting}">This text is a placeholder</h1>

<!-- What the browser sees after Thymeleaf processes it: -->
<h1>Hello, John!</h1>
```

> The `${}` is how you access Model data. Think of it as "grab this from the tray."

---

#### 2. `th:each` — Loop through a list (like a for-loop in HTML)

```html
<!-- In your Controller: -->
<!-- model.addAttribute("students", List.of("Alice", "Bob", "Charlie")) -->

<!-- In your HTML template: -->
<ul>
    <li th:each="student : ${students}" th:text="${student}">
        Placeholder student name
    </li>
</ul>

<!-- What the browser sees: -->
<ul>
    <li>Alice</li>
    <li>Bob</li>
    <li>Charlie</li>
</ul>
```

> `th:each="student : ${students}"` means:
> *"For each item in the 'students' list, call it 'student' and repeat this `<li>` tag."*

---

#### 3. `th:if` — Show something only if a condition is true

```html
<!-- Show a warning only if count is zero -->
<p th:if="${studentCount == 0}" style="color: red;">
    No students found!
</p>

<!-- Show the table only if there ARE students -->
<table th:if="${studentCount > 0}">
    ...
</table>
```

---

#### 4. `th:href` — Dynamic links

```html
<!-- Build a link that includes a variable ID -->
<a th:href="@{/students/{id}(id=${student.id})}">
    View Details
</a>

<!-- If student.id = 5, this becomes: -->
<a href="/students/5">View Details</a>
```

---

#### 5. A Complete Template Example

```html
<!DOCTYPE html>
<html xmlns:th="http://www.thymeleaf.org">
<!--         ↑ Always add this namespace declaration -->
<head>
    <title th:text="${pageTitle}">Students</title>
</head>
<body>

    <h1 th:text="${pageTitle}">Student List</h1>
    
    <p>Total students: <strong th:text="${students.size()}">0</strong></p>
    
    <!-- Show message if no students -->
    <p th:if="${students.isEmpty()}" style="color: orange;">
        No students registered yet.
    </p>
    
    <!-- Show table if students exist -->
    <table th:if="${!students.isEmpty()}" border="1">
        <thead>
            <tr>
                <th>ID</th>
                <th>Name</th>
                <th>Course</th>
                <th>Action</th>
            </tr>
        </thead>
        <tbody>
            <!-- th:each loops through every student in the list -->
            <tr th:each="student : ${students}">
                <td th:text="${student.id}">1</td>
                <td th:text="${student.name}">Name</td>
                <td th:text="${student.course}">Course</td>
                <td>
                    <a th:href="@{/students/{id}(id=${student.id})}">View</a>
                </td>
            </tr>
        </tbody>
    </table>

</body>
</html>
```

---

### 📂 The MVC Package Structure (Best Practice)
Before we write code, we need to organize our folders. In professional Spring Boot applications, we do not throw all our Java files into one folder. We organize them by the MVC pattern!

Inside your IntelliJ project, right-click your main package (`com.aptech.springintro`) and create three new packages (folders):
1. `model` (This is where `Student.java` will go)
2. `controller` (This is where `StudentController.java` will go)
3. `repository` (We will use this in Session 4 for databases)

```
src/main/java/com/aptech/springintro/
├── model/           <-- Data structures
├── controller/      <-- Traffic cops
├── repository/      <-- Database connectors
└── SpringIntroApplication.java  <-- Main launcher
```

---

## 📦 PART 5: The Model — Passing Data to Your View (15 mins)

### 🍱 The Tray Analogy — Deeply Explained

Imagine your controller is a waiter. After taking the customer's order and going to the kitchen, they come back with a **tray**.

On that tray they place multiple dishes:
- The main course (your list of students)
- A side dish (a count of total students)
- A sauce (a status message like "Loaded successfully")

The `Model` is that tray. You load it up in the Controller, and the View (Thymeleaf template) picks what it needs from the tray.

---

### Three Ways to Pass Data (All valid — pick your style)

#### Method 1: Using `Model` directly (simplest)

```java
@GetMapping("/students")
public String showStudents(Model model) {
    
    // Create some data
    List<String> names = List.of("Alice", "Bob", "Charlie");
    
    // Put it on the "tray" with a name label
    model.addAttribute("students", names);        // key: "students"
    model.addAttribute("pageTitle", "Students");  // key: "pageTitle"
    model.addAttribute("count", names.size());    // key: "count"
    
    return "students"; // go find templates/students.html
}
// In Thymeleaf: ${students}, ${pageTitle}, ${count}
```

---

#### Method 2: Using `ModelAndView` (combines view name + model)

```java
@GetMapping("/students")
public ModelAndView showStudents() {
    
    ModelAndView mav = new ModelAndView();
    
    mav.setViewName("students");  // the view to render
    mav.addObject("pageTitle", "Students");
    mav.addObject("students", List.of("Alice", "Bob"));
    
    return mav;  // returns BOTH the view name AND the data together
}
```

---

#### Method 3: Using a Model Class (the professional way)

Instead of using raw Strings, create a proper Java class to represent your data:

```java
// Create a Student class (a blueprint for student data)
public class Student {
    private int id;
    private String name;
    private String course;
    
    // Constructor — used to create a new Student object
    public Student(int id, String name, String course) {
        this.id = id;
        this.name = name;
        this.course = course;
    }
    
    // Getters — Thymeleaf uses these to read the data
    public int getId()     { return id; }
    public String getName()   { return name; }
    public String getCourse() { return course; }
}

// In the Controller:
@GetMapping("/students")
public String showStudents(Model model) {
    
    List<Student> students = List.of(
        new Student(1, "Alice Johnson", "Spring MVC"),
        new Student(2, "Bob Martins",   "Spring Boot"),
        new Student(3, "Charlie Okafor", "Spring Security")
    );
    
    model.addAttribute("students", students);
    model.addAttribute("pageTitle", "Our Students");
    
    return "students";
}
// In Thymeleaf: ${student.id}, ${student.name}, ${student.course}
```

---

## 🌐 PART 6: Handling HTTP Requests and Responses (20 mins)

### 📬 What is HTTP?

HTTP = HyperText Transfer Protocol. It is the **language** browsers and web servers use to talk to each other.

**The Analogy:** Imagine HTTP is like the postal system.
- Every time you visit a URL, you are **sending a letter** (a Request) to a server.
- The server reads your letter and **sends a reply** (a Response) back.

Every HTTP conversation has exactly two parts:
1. **Request** (browser → server) — "Please give me the students page"
2. **Response** (server → browser) — "Here is the students page" + the HTML

---

### 📮 GET vs POST — The Most Important Distinction

![GET vs POST](./Assets/http_get_vs_post.png)

#### GET Request — "I just want to look"

```
Browser asks: GET /students HTTP/1.1
```

- Used for **reading** data — just looking, not changing anything
- Data (if any) goes IN the URL: `/search?name=John&city=Lagos`
- Can be bookmarked — the URL captures everything
- Safe to refresh the page
- **Examples:** viewing a page, searching, clicking a link

```java
@GetMapping("/students")          // handles GET requests to /students
public String viewStudents(Model model) {
    // Just reading — no changes to any data
    model.addAttribute("students", studentList);
    return "students";
}
```

---

#### POST Request — "I want to submit something"

```
Browser asks: POST /students/add HTTP/1.1
Body: name=Alice&course=Spring
```

- Used for **submitting** data — creating, updating
- Data goes in the **request body** (hidden, not in URL)
- **Cannot** be bookmarked (no data in URL)
- Refreshing shows a "Resubmit form?" warning (because it sends data again)
- **Examples:** login form, registration form, adding a student

```java
@PostMapping("/students/add")     // handles POST requests to /students/add
public String addStudent(@RequestParam String name,
                         @RequestParam String course,
                         Model model) {
    // Process the submitted data
    model.addAttribute("message", "Student " + name + " added successfully!");
    return "confirmation";
}
```

---

### 📋 HTML Forms — How POST Requests Are Made

When a user fills in a form and clicks "Submit", their browser sends a POST request. Here's the HTML that does that:

```html
<!-- This form sends a POST request to /students/add -->
<form action="/students/add" method="post">
<!--         ↑ where to send   ↑ use POST not GET -->

    <label for="name">Student Name:</label>
    <input type="text" id="name" name="name" placeholder="Enter name">
    <!--                               ↑ 'name' matches @RequestParam String name -->
    
    <label for="course">Course:</label>
    <input type="text" id="course" name="course" placeholder="Enter course">
    <!--                                  ↑ matches @RequestParam String course -->
    
    <button type="submit">Add Student</button>
</form>
```

> The `name` attribute on each `<input>` must **exactly match** the parameter name in your Controller's `@RequestParam`.

---

### 📊 HTTP Response Status Codes — What They Mean

When the server responds, it sends a **status code** that tells the browser what happened:

| Code | Name | Meaning | Analogy |
|---|---|---|---|
| `200` | OK | Everything worked perfectly | Order delivered successfully |
| `201` | Created | New resource was created | New student added |
| `301` | Moved Permanently | Page moved to new URL | Restaurant relocated permanently |
| `302` | Found (Redirect) | Temporarily redirected | "Wait at the bar, your table is being set" |
| `400` | Bad Request | You sent bad data | "I can't understand this order" |
| `404` | Not Found | Page doesn't exist | "We don't have that dish" |
| `500` | Internal Server Error | Server crashed | Kitchen caught fire |

---

### 🔀 Redirect After POST — The Professional Pattern

There is an important pattern called **POST → Redirect → GET**. Here's why it matters:

**The problem:** If a user submits a form (POST) and then refreshes the browser, the browser will submit the form again! This could add the same student twice.

**The solution:** After processing a POST, **redirect** the user to a GET page:

```java
@PostMapping("/students/add")
public String addStudent(@RequestParam String name,
                         @RequestParam String course) {
    
    // Process: save the student
    System.out.println("Saving student: " + name);
    
    // Redirect to the students list page (a GET request)
    return "redirect:/students";
    //      ↑ "redirect:" is a special prefix
    //        Instead of rendering a template,
    //        Spring tells the browser: "Go to /students"
    //        The browser makes a fresh GET request to /students
    //        Now refreshing the page just reloads the list — safe!
}
```

---

## 📝 SESSION SUMMARY

Today we went from plain text to a fully working web application. Let's consolidate:

### The MVC Pattern — Burned Into Memory

```
REQUEST COMES IN
       ↓
DispatcherServlet  ← catches everything (you don't write this)
       ↓
HandlerMapping     ← finds the right @Controller method (you don't write this)
       ↓
@Controller        ← YOUR code runs here
  ├── Fetch data
  ├── model.addAttribute("key", value)  ← load the tray
  └── return "viewName"                 ← pick the plate
       ↓
ViewResolver       ← "viewName" → templates/viewName.html (you don't write this)
       ↓
Thymeleaf          ← merges HTML template + Model data
       ↓
RESPONSE SENT      ← complete HTML page sent to browser
```

---

### 🔑 Key Terms to Remember

| Term | Plain English Meaning |
|---|---|
| **MVC** | Model-View-Controller — a pattern for organising web app code |
| **DispatcherServlet** | Spring's traffic police — handles all incoming requests |
| **@Controller** | Marks a class as a web page handler (returns view names) |
| **@RestController** | Marks a class as an API handler (returns data directly) |
| **Model** | The data container passed from Controller to View (the tray) |
| **Thymeleaf** | The HTML template engine that merges data into HTML |
| **@GetMapping** | Maps a method to handle GET requests for a URL |
| **@PostMapping** | Maps a method to handle POST requests (form submissions) |
| **@PathVariable** | Reads a variable from inside the URL path `/students/{id}` |
| **@RequestParam** | Reads a query parameter from the URL `/search?name=John` |
| **ViewResolver** | Translates a view name string to an actual file path |
| **th:text** | Thymeleaf: replaces element text with Model data |
| **th:each** | Thymeleaf: loops through a list |
| **redirect:** | Prefix that makes Spring redirect browser to a different URL |

---

### ❓ Check Your Understanding

Before leaving today, can you answer these?

1. What is the difference between `@Controller` and `@RestController`? When do you use each?
2. Draw the request flow from browser to final HTML page — all 7 steps — from memory.
3. In Thymeleaf, what is the difference between `th:text` and `th:each`?
4. Why do we use POST → Redirect → GET instead of just POST → rendering a template?
5. If your Controller does `return "dashboard"`, what file does Spring look for and where?
6. What is `@PathVariable` and how is it different from `@RequestParam`?

---

> 👉 **Next Step:** [02_In_Class_Task.md](./02_In_Class_Task.md)
