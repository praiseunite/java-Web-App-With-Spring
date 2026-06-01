# ✏️ Session 03 — In-Class Task
### *"Let's put a bouncer on the door of our student form."*

---

> ⏱️ **Estimated Time:** 40–50 minutes
> 📌 **Rule:** Type every line. When you see an error, don't panic — read it first.
> 🎯 **What You Will Build:** The Session 2 student form, now with full validation.
>
> When a user submits bad data, the form stays open, shows clear red error messages, and keeps everything they typed. When data is correct, it goes through.

---

## 🎯 Before We Start — What We're Upgrading

In Session 2 you built a form that accepts anything. Today we add the "bouncer":

```
BEFORE (Session 2):           AFTER (Today):
Empty name? ✅ accepted        Empty name? ❌ "Name cannot be empty"
notanemail? ✅ accepted        notanemail? ❌ "Enter a valid email"
Grade "ZZ"? ✅ accepted        Grade "ZZ"? ❌ "Must be A, B, C, D, or F"
```

---

## ✅ Pre-Check

- [ ] `spring-intro` project is open in IntelliJ
- [ ] Project runs and `/students/add` form is working from Session 2
- [ ] I've added `spring-boot-starter-validation` to `pom.xml` (Step 1)

---

## 🔧 Step 1: Add the Validation Dependency

Open `pom.xml`. In the `<dependencies>` section, add:

```xml
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-validation</artifactId>
</dependency>
```

Save the file. When IntelliJ asks to reload Maven, click **"Load Maven Changes"** (or the M icon). Wait for the download to finish.

> ✅ Check: No red underlines in pom.xml = dependency loaded correctly.

---

## 📄 Step 2: Add Validation Rules to the Student Class

Open `Student.java`. We will add annotations to each field.

**Replace your current Student class completely with this version:**

```java
package com.aptech.springintro;

import jakarta.validation.constraints.*;

public class Student {

    private int id;

    // ── Name: required, 2 to 80 characters ──────────────────
    @NotBlank(message = "Name is required — please enter the student's full name")
    @Size(min = 2, max = 80, message = "Name must be between 2 and 80 characters")
    private String name;

    // ── Course: required ─────────────────────────────────────
    @NotBlank(message = "Please select or enter a course")
    private String course;

    // ── Email: required, valid format ────────────────────────
    @NotBlank(message = "Email address is required")
    @Email(message = "Please enter a valid email address (e.g. alice@school.com)")
    private String email;

    // ── Grade: required, must be A/B/C/D/F ──────────────────
    @NotBlank(message = "Please select a grade")
    @Pattern(regexp = "^[ABCDF]$", message = "Grade must be one of: A, B, C, D, or F")
    private String grade;

    // ── Default (no-arg) constructor ─────────────────────────
    // IMPORTANT: Thymeleaf's th:object needs this to create an empty Student
    public Student() {}

    // ── Full constructor ─────────────────────────────────────
    public Student(int id, String name, String course,
                   String email, String grade) {
        this.id     = id;
        this.name   = name;
        this.course = course;
        this.email  = email;
        this.grade  = grade;
    }

    // ── Getters ───────────────────────────────────────────────
    public int    getId()     { return id; }
    public String getName()   { return name; }
    public String getCourse() { return course; }
    public String getEmail()  { return email; }
    public String getGrade()  { return grade; }

    // ── Setters (needed by Thymeleaf to map form fields) ──────
    public void setId(int id)          { this.id = id; }
    public void setName(String name)   { this.name = name; }
    public void setCourse(String c)    { this.course = c; }
    public void setEmail(String e)     { this.email = e; }
    public void setGrade(String g)     { this.grade = g; }
}
```

> **Why did we add setters?**
> When Thymeleaf processes `th:field="*{name}"`, it needs to both READ the value (getter) and WRITE to it (setter). Without setters, Spring cannot map the submitted form data back to the Student object.

---

## 🎮 Step 3: Update the Controller

Open `StudentController.java`. Update the `showForm` and `processForm` methods:

```java
import jakarta.validation.Valid;
import org.springframework.validation.BindingResult;

// ── Step 3a: Update the GET method — add empty Student to Model ──
@GetMapping("/students/add")
public String showForm(Model model) {
    model.addAttribute("student", new Student()); // ← empty object for th:object
    return "add-student";
}

// ── Step 3b: Update the POST method — add @Valid and BindingResult ──
@PostMapping("/students/add")
public String processForm(
        @Valid @ModelAttribute("student") Student student,
        //↑                                       ↑
        // @Valid  → triggers all the annotations on Student fields
        // @ModelAttribute("student") → maps form fields to student object
        //                              key name "student" must match model.addAttribute key
        BindingResult result,
        //↑ MUST come immediately after the @Valid parameter — no exceptions!
        Model model) {

    // Check if any validation rules were broken
    if (result.hasErrors()) {
        // Tell the instructor which errors were found (for learning purposes)
        System.out.println("Validation failed! Errors: " + result.getErrorCount());
        result.getAllErrors().forEach(e -> System.out.println("  → " + e.getDefaultMessage()));

        // Return to the form — Thymeleaf will show the errors
        // The 'student' object is automatically re-added to the model
        return "add-student";
    }

    // All rules passed — safe to process
    System.out.println("Validation passed! Saving student: " + student.getName());

    int newId = students.isEmpty() ? 1 : students.get(students.size() - 1).getId() + 1;
    student.setId(newId);
    students.add(student);

    return "redirect:/students";
}
```

> ✋ **Stop and read the console output** when you test this. You will see validation messages printed clearly — this helps you understand what's happening behind the scenes.

---

## 🌿 Step 4: Update the HTML Form

This is where you'll type the most. Open `add-student.html` and **replace its entire content** with this validated version:

```html
<!DOCTYPE html>
<html xmlns:th="http://www.thymeleaf.org">
<head>
    <meta charset="UTF-8">
    <title>Add Student</title>
    <style>
        * { box-sizing: border-box; }
        body {
            font-family: Arial, sans-serif;
            max-width: 550px;
            margin: 40px auto;
            padding: 0 20px;
            background: #f0f4f8;
        }
        h1 { color: #2c3e50; }
        .card {
            background: white;
            padding: 28px;
            border-radius: 10px;
            box-shadow: 0 2px 12px rgba(0,0,0,0.08);
        }
        .form-group { margin-bottom: 20px; }
        label {
            display: block;
            margin-bottom: 6px;
            font-weight: bold;
            color: #444;
        }
        input, select {
            width: 100%;
            padding: 10px 14px;
            border: 1px solid #ccc;
            border-radius: 6px;
            font-size: 15px;
            transition: border-color 0.2s;
        }
        input:focus, select:focus {
            outline: none;
            border-color: #27ae60;
        }
        /* Error state — field turns red-bordered when invalid */
        .field-error {
            border-color: #e74c3c !important;
            background-color: #fff8f8;
        }
        /* The error message text below the field */
        .error-msg {
            color: #e74c3c;
            font-size: 12px;
            margin-top: 5px;
            display: block;
            padding: 4px 8px;
            background: #fdf0ef;
            border-left: 3px solid #e74c3c;
            border-radius: 0 4px 4px 0;
        }
        button {
            width: 100%;
            padding: 13px;
            background: #27ae60;
            color: white;
            border: none;
            border-radius: 6px;
            font-size: 16px;
            cursor: pointer;
            transition: background 0.2s;
        }
        button:hover { background: #219a52; }
        .back-link { display: block; margin-top: 16px; color: #666; text-align: center; }
    </style>
</head>
<body>
    <h1>➕ Add New Student</h1>

    <!--
        th:action  → where the form submits (as a Thymeleaf URL)
        th:object  → binds this form to the "student" object from the Model
        method     → POST request (sending data to the server)
    -->
    <div class="card">
        <form th:action="@{/students/add}" th:object="${student}" method="post">

            <!-- ── Name Field ── -->
            <div class="form-group">
                <label for="name">Full Name <span style="color:red">*</span></label>
                <!--
                    th:field="*{name}" does THREE things automatically:
                    1. Sets id="name" on the input
                    2. Sets name="name" on the input
                    3. Sets value="${student.name}" (keeps user's input on error!)
                -->
                <input type="text"
                       th:field="*{name}"
                       th:class="${#fields.hasErrors('name')} ? 'field-error' : ''"
                       placeholder="e.g. Alice Johnson">
                <!--
                    th:class — if 'name' has errors, add 'field-error' CSS class
                               (turns the input border red)
                               Otherwise, no class (normal appearance)
                -->

                <!-- Error message — only shows if 'name' has a validation error -->
                <span class="error-msg"
                      th:if="${#fields.hasErrors('name')}"
                      th:errors="*{name}">
                    Name error message goes here
                </span>
            </div>

            <!-- ── Course Field ── -->
            <div class="form-group">
                <label for="course">Course <span style="color:red">*</span></label>
                <input type="text"
                       th:field="*{course}"
                       th:class="${#fields.hasErrors('course')} ? 'field-error' : ''"
                       placeholder="e.g. Spring MVC">
                <span class="error-msg"
                      th:if="${#fields.hasErrors('course')}"
                      th:errors="*{course}">
                    Course error message
                </span>
            </div>

            <!-- ── Email Field ── -->
            <div class="form-group">
                <label for="email">Email Address <span style="color:red">*</span></label>
                <input type="text"
                       th:field="*{email}"
                       th:class="${#fields.hasErrors('email')} ? 'field-error' : ''"
                       placeholder="e.g. alice@school.com">
                <span class="error-msg"
                      th:if="${#fields.hasErrors('email')}"
                      th:errors="*{email}">
                    Email error message
                </span>
            </div>

            <!-- ── Grade Field ── -->
            <div class="form-group">
                <label for="grade">Grade <span style="color:red">*</span></label>
                <select th:field="*{grade}"
                        th:class="${#fields.hasErrors('grade')} ? 'field-error' : ''">
                    <option value="">-- Select a Grade --</option>
                    <option value="A">A — Excellent</option>
                    <option value="B">B — Good</option>
                    <option value="C">C — Average</option>
                    <option value="D">D — Below Average</option>
                    <option value="F">F — Fail</option>
                </select>
                <span class="error-msg"
                      th:if="${#fields.hasErrors('grade')}"
                      th:errors="*{grade}">
                    Grade error message
                </span>
            </div>

            <button type="submit">➕ Add Student</button>
        </form>
    </div>

    <a class="back-link" href="/students">← Back to Student List</a>
</body>
</html>
```

---

## ▶️ Step 5: Run and Test Systematically

Restart the application and test these exact scenarios in order:

### Test 1 — Submit completely empty form
1. Go to `http://localhost:8080/students/add`
2. Click "Add Student" without filling anything in
3. **Expected:** Form stays open. 4 red error messages appear. All fields are empty.

### Test 2 — Submit with invalid email
1. Type a name: `Alice Johnson`
2. Type a course: `Spring MVC`
3. Type email: `notanemail`
4. Select grade: `A`
5. Click Submit
6. **Expected:** Form stays open. Only the email error shows. Name, course, and grade fields keep their values.

### Test 3 — Submit with name too short
1. Type name: `A` (just one letter)
2. Fill everything else correctly
3. Click Submit
4. **Expected:** Name error: "Name must be between 2 and 80 characters"

### Test 4 — Submit everything correctly
1. Fill all fields with valid data
2. Click Submit
3. **Expected:** Redirected to `/students`. New student appears in the table.

---

## 🔍 Step 6: Inspect the Console Output

During your tests, look at the IntelliJ console (the panel at the bottom).

After a failed validation, you should see something like:
```
Validation failed! Errors: 2
  → Name is required — please enter the student's full name
  → Please enter a valid email address (e.g. alice@school.com)
```

After a successful submission:
```
Validation passed! Saving student: Alice Johnson
```

This is your proof that `@Valid` and `BindingResult` are working correctly.

---

## 🤔 Reflection Questions

Answer these before the next session:

1. You wrote `@NotBlank` on the `name` field. What would happen if you used `@NotNull` instead? Would submitting an empty name still fail?
2. In Step 3, why is `BindingResult result` placed immediately after `@Valid Student student` and not after `Model model`?
3. What does `th:field="*{name}"` do that a regular `<input name="name">` does NOT?
4. Why do we add `new Student()` to the model in the GET method (`showForm`)? What breaks if we don't?

---

> ✅ Show your instructor: submit an empty form and see all 4 red error messages.
>
> 👉 **Next Step:** [03_Assignment.md](./03_Assignment.md)
