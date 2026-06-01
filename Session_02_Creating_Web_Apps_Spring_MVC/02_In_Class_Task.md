# ✏️ Session 02 — In-Class Task
### *"Let's build a real student portal — together, one line at a time."*

---

> ⏱️ **Estimated Time:** 40–50 minutes
> 📌 **Rule:** Type every line yourself. Do not copy-paste. Your fingers need to remember this.
> 💬 **If stuck at ANY step:** Raise your hand immediately. There are no wrong questions.
> 🎯 **What You Will Build:** A student list page that displays real data on an actual HTML page

---

## 🎯 What We're Building

By the end of this task, visiting `http://localhost:8080/students` will show:

```
╔══════════════════════════════════════════╗
║         🎓 Our Students                  ║
║         Total enrolled: 3                ║
║  ┌──────┬──────────────┬──────────────┐  ║
║  │  ID  │     Name     │    Course    │  ║
║  ├──────┼──────────────┼──────────────┤  ║
║  │  1   │ Alice Johnson│  Spring MVC  │  ║
║  │  2   │ Bob Martins  │ Spring Boot  │  ║
║  │  3   │ Charlie O.   │  Security    │  ║
║  └──────┴──────────────┴──────────────┘  ║
╚══════════════════════════════════════════╝
```

A real web page. Real data. Real Spring MVC.

---

## ✅ Pre-Check

Before starting, confirm:
- [ ] My project from Session 1 (`spring-intro`) is open in IntelliJ
- [ ] Running the project shows "Tomcat started on port 8080"
- [ ] I have added the Thymeleaf dependency to my `pom.xml` (see Step 1 below)

---

## 🔧 Step 1: Add Thymeleaf Dependency

Open your `pom.xml`. Find the `<dependencies>` section. Add this block **after** the existing `spring-boot-starter-web` dependency:

```xml
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-thymeleaf</artifactId>
</dependency>
```

After saving, IntelliJ will show a small notification at the top right: **"Maven projects need to be imported"** or a small M icon. Click it to download Thymeleaf. Wait for the loading bar at the bottom to finish.

> ✅ **How to confirm it worked:** No red errors in the pom.xml file.

---

## 📄 Step 2: Create the Student Model Class

We need a class that represents a Student — their ID, name, and course.

1. In the Project panel, **right-click** on `com.aptech.springintro`
2. Click **New → Java Class**
3. Name it exactly: `Student`
4. Press Enter

Now type this code into the file (understand each line as you type):

```java
package com.aptech.springintro;

public class Student {

    // These are the fields — the pieces of information a Student has
    private int id;
    private String name;
    private String course;

    // Constructor — used to create a new Student in one line
    // Example: new Student(1, "Alice", "Spring MVC")
    public Student(int id, String name, String course) {
        this.id = id;
        this.name = name;
        this.course = course;
    }

    // Getters — Thymeleaf uses these to READ the values
    // Without getters, ${student.name} in Thymeleaf will fail!
    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getCourse() {
        return course;
    }
}
```

> **What just happened?**
> You created a blueprint for a Student object. Every time you write `new Student(...)`, Java creates an object matching this blueprint.

---

## 🎮 Step 3: Create the StudentController

1. Right-click on `com.aptech.springintro`
2. **New → Java Class**
3. Name it: `StudentController`

Type this code:

```java
package com.aptech.springintro;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.ArrayList;
import java.util.List;

@Controller   // ← Notice: @Controller, NOT @RestController (we return views!)
public class StudentController {

    @GetMapping("/students")
    public String showStudents(Model model) {

        // Create a list of students (pretend this came from a database)
        List<Student> students = new ArrayList<>();
        students.add(new Student(1, "Alice Johnson",  "Spring MVC"));
        students.add(new Student(2, "Bob Martins",    "Spring Boot"));
        students.add(new Student(3, "Charlie Okafor", "Spring Security"));

        // Put the data on the "tray" (the Model)
        model.addAttribute("students", students);
        model.addAttribute("pageTitle", "Our Students");
        model.addAttribute("totalCount", students.size());

        // Tell Spring: "Go find templates/students.html and render it"
        return "students";
    }
}
```

> **Checkpoint:** Does IntelliJ show any red underlines? If yes, hover over them — it may be a missing import. Press `Alt+Enter` to auto-import.

---

## 🌿 Step 4: Create the Thymeleaf Template

This is where we create the actual HTML page.

**Important:** The file must go in a VERY specific location.

1. In the Project panel, navigate to: `src → main → resources → templates`
2. **Right-click** on `templates`
3. Click **New → File**
4. Name it exactly: `students.html`

Now type this HTML:

```html
<!DOCTYPE html>
<html xmlns:th="http://www.thymeleaf.org">
<!--         ↑ Always add this. It enables Thymeleaf's th: attributes -->

<head>
    <meta charset="UTF-8">
    <title th:text="${pageTitle}">Students</title>
    <!--        ↑ th:text replaces "Students" with the actual pageTitle from Model -->
    
    <!-- Basic styling — we'll make it prettier in a moment -->
    <style>
        body {
            font-family: Arial, sans-serif;
            max-width: 800px;
            margin: 40px auto;
            padding: 0 20px;
            background-color: #f5f5f5;
        }
        h1 {
            color: #2c3e50;
            border-bottom: 3px solid #27ae60;
            padding-bottom: 10px;
        }
        .count-badge {
            background-color: #27ae60;
            color: white;
            padding: 4px 12px;
            border-radius: 20px;
            font-size: 14px;
        }
        table {
            width: 100%;
            border-collapse: collapse;
            background-color: white;
            box-shadow: 0 2px 8px rgba(0,0,0,0.1);
            border-radius: 8px;
            overflow: hidden;
        }
        th {
            background-color: #2c3e50;
            color: white;
            padding: 12px 16px;
            text-align: left;
        }
        td {
            padding: 12px 16px;
            border-bottom: 1px solid #ecf0f1;
        }
        tr:hover {
            background-color: #f8f9fa;
        }
        .empty-message {
            color: #e67e22;
            font-style: italic;
        }
    </style>
</head>

<body>

    <!-- Page Title — filled from model's "pageTitle" attribute -->
    <h1>
        🎓 <span th:text="${pageTitle}">Students</span>
        <span class="count-badge" th:text="${totalCount} + ' enrolled'">0 enrolled</span>
    </h1>

    <!-- Show this message ONLY if the list is empty -->
    <p class="empty-message" th:if="${students.isEmpty()}">
        No students are registered yet. Check back later!
    </p>

    <!-- Show the table ONLY if there are students -->
    <table th:if="${!students.isEmpty()}">
        <thead>
            <tr>
                <th>ID</th>
                <th>Name</th>
                <th>Course</th>
            </tr>
        </thead>
        <tbody>
            <!-- th:each loops through every student in the list -->
            <!-- For each student, it creates one <tr> row -->
            <tr th:each="student : ${students}">
                <td th:text="${student.id}">1</td>
                <td th:text="${student.name}">Name here</td>
                <td th:text="${student.course}">Course here</td>
            </tr>
        </tbody>
    </table>

    <br>
    <p><a href="/">← Back to Home</a></p>

</body>
</html>
```

---

## ▶️ Step 5: Run and Test

1. **Stop** the running application (if it's running) — red stop button ⬛ in IntelliJ
2. **Restart** it — click the green play ▶ button on `SpringIntroApplication`
3. Wait for **"Tomcat started on port 8080"** in the console
4. Open browser and go to: `http://localhost:8080/students`

**You should see a styled table with 3 students.** If you do — you have just built your first real Spring MVC web page! 🎉

---

## 🤔 Step 6: Experiment — Understand by Breaking Things

Now that it works, let's understand it deeper by making changes:

**Experiment A:** Add a 4th student in the Controller:
```java
students.add(new Student(4, "Diana Eze", "Spring Data"));
```
Restart and see it appear automatically in the table.

**Experiment B:** Clear the list completely:
```java
List<Student> students = new ArrayList<>();
// Don't add any students
```
What message should appear? Does the empty message show? Does the table disappear?

**Experiment C:** Change the page title in the Controller:
```java
model.addAttribute("pageTitle", "Aptech Spring Class 2024");
```
Does both the browser tab title AND the `<h1>` update?

> ✅ If your answers match what happens: you truly understand how Model → View works.

---

## 🚀 Bonus: Add a Home Page

Create a new Controller method AND a new HTML template for the home page:

**In `StudentController.java`, add:**
```java
@GetMapping("/")
public String homePage(Model model) {
    model.addAttribute("welcomeMessage", "Welcome to the Aptech Spring Portal!");
    model.addAttribute("sessionNumber", 2);
    return "home";
}
```

**Create `src/main/resources/templates/home.html`:**
```html
<!DOCTYPE html>
<html xmlns:th="http://www.thymeleaf.org">
<head>
    <title>Home</title>
</head>
<body>
    <h1 th:text="${welcomeMessage}">Welcome!</h1>
    <p>You are viewing Session <strong th:text="${sessionNumber}">?</strong></p>
    <a href="/students">View All Students →</a>
</body>
</html>
```

Now visit `http://localhost:8080/` — you should have a working home page that links to the students page!

---

## 💬 Reflection Questions

Answer in your own words before next session:

1. What would happen if you changed `@Controller` to `@RestController` in StudentController? Try it!
2. What does `th:each="student : ${students}"` do in plain English?
3. Why did we put students in `model.addAttribute()` instead of just returning the list directly?
4. The `Student` class has `getId()`, `getName()`, `getCourse()` methods. What would happen in Thymeleaf if you removed them?

---

> ✅ Show your instructor `http://localhost:8080/students` with your student table displaying.
>
> 👉 **Next Step:** [03_Assignment.md](./03_Assignment.md)
