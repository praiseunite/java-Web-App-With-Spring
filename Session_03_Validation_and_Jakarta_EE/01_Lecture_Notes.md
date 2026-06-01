# 🛡️ Session 03 — Validation & Jakarta EE Integration
### *"Never trust what a user types. Always check it yourself."*

---

> ⏱️ **Session Duration:** 2 Hours
> 📖 **Book Reference:** Spring and Spring Boot with Jakarta EE Web Applications — Chapter 2 (continued)
> 🔗 **Builds On:** Session 02 (Spring MVC, Controllers, Views, Forms)
> 🎯 **Session Goal:** Protect your application from bad data using Spring Validation, AND understand how Spring MVC connects to the Jakarta EE web environment.

---

## 📍 Table of Contents
1. [The Problem — Why Validation Exists](#-part-1-the-problem--why-validation-exists-10-mins)
2. [Bean Validation — The Standard](#-part-2-bean-validation--the-standard-15-mins)
3. [All the Validation Annotations](#-part-3-all-the-validation-annotations-25-mins)
4. [Adding Validation to Your Controller](#-part-4-adding-validation-to-your-controller-20-mins)
5. [Showing Errors in Thymeleaf](#-part-5-showing-errors-in-thymeleaf-20-mins)
6. [What is Jakarta EE?](#-part-6-what-is-jakarta-ee-15-mins)
7. [Integrating Spring MVC with Jakarta EE](#-part-7-integrating-spring-mvc-with-jakarta-ee-15-mins)
8. [Session Summary](#-session-summary)

---

## 💥 PART 1: The Problem — Why Validation Exists (10 mins)

### 🎬 The Scene

Remember the "Add Student" form you built in Session 2?

Let's look at what a mischievous user could do to your app right now — with **zero validation**:

| What they type | What your app does | The Problem |
|---|---|---|
| Name: *(empty)* | Creates a student with no name | Useless record in your system |
| Email: `notanemail` | Saves `notanemail` as email | You can never contact them |
| Email: `alice@school.com` → submitted 50 times | Creates 50 duplicate students | Your database fills with garbage |
| Name: `<script>alert('hacked')</script>` | Could execute malicious code | **Security vulnerability!** |
| Grade: `Z` | Saves an invalid grade | Your grade reports are broken |

**Validation is your application's immune system.** Without it, your app is an open door to bad, broken, and dangerous data.

---

### 🏥 The Hospital Analogy

Imagine a hospital registration desk. When a patient walks in, the receptionist:

1. Checks that their name is **not blank**
2. Verifies that their **date of birth is in the past** (you can't be born tomorrow)
3. Confirms their **phone number has the right format**
4. Ensures their **national ID is exactly 11 digits**

The receptionist is the **Validator**. They check everything **before** the patient's information goes into the hospital's database. Bad data in = wrong treatment prescribed. Same principle applies in software.

---

### The Two Levels of Validation

You will hear people talk about two places to validate:

```
LEVEL 1: CLIENT-SIDE (Browser)          LEVEL 2: SERVER-SIDE (Spring)
─────────────────────────────          ──────────────────────────────
Using HTML attributes:                  Using Spring annotations:
  required, minlength, type="email"       @NotBlank, @Email, @Size

FAST — happens instantly in browser     RELIABLE — cannot be bypassed
But: CAN be bypassed!                   Essential — the last line of defence

A user can open browser DevTools,
delete the 'required' attribute,
and submit empty fields. Game over.
```

> **The Rule:** Always do BOTH, but NEVER skip server-side validation. Client-side is for user experience. Server-side is for security and data integrity.

---

## 📜 PART 2: Bean Validation — The Standard (15 mins)

### What is Bean Validation?

**Bean Validation (JSR-380)** is a Java standard — a set of rules that defines how to validate Java objects using annotations.

Think of it as the government's standard for driving licences: every country may have slightly different forms, but they all check the same things — name, age, photo, expiry.

> **JSR** = Java Specification Request. Think of it as the Java community agreeing on a standard way to do something.

Spring uses **Hibernate Validator** as the actual implementation of this standard — it's the code that does the real checking under the hood. When you use `@NotBlank` in Spring, it's Hibernate Validator running the actual check.

---

### Step 1: Add the Dependency

To use validation, add ONE dependency to your `pom.xml`:

```xml
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-validation</artifactId>
</dependency>
```

That single line brings in:
- Hibernate Validator (the checking engine)
- Jakarta Bean Validation API (the standard annotations like `@NotBlank`, `@Email`)
- Spring's integration so it works seamlessly with `@Controller`

---

### How It Works — The Big Picture

![Validation Flow](./Assets/validation_flow_diagram.png)

The process is simple once you see it:

```
1. Student submits form
2. Spring calls Bean Validator on the object
3. Validator checks every annotation you put on the fields
4. If ANY rule fails → BindingResult holds the errors
5. Your Controller checks: "Are there errors?"
   YES → Send user back to the form with error messages
   NO  → Process the data. 
```

Three things you need to make validation work:
- **Annotations on the Model class** — the rules (`@NotBlank`, `@Email`, etc.)
- **`@Valid` in the Controller** — the trigger that runs the rules
- **`BindingResult` in the Controller** — the container that holds errors

Let's build each one.

---

## 🏷️ PART 3: All the Validation Annotations (25 mins)

![Validation Annotations Cheatsheet](./Assets/validation_annotations_cheatsheet.png)

> All these annotations go on the **fields of your Model class** (e.g., `Student.java`).

---

### The "Emptiness" Annotations — Understanding the Differences

These three look similar but behave very differently. This confuses almost every beginner:

```java
@NotNull   String name = null;        // ❌ FAILS  — null is not allowed
@NotNull   String name = "";          // ✅ PASSES — empty string is NOT null
@NotNull   String name = "  ";        // ✅ PASSES — whitespace is NOT null

@NotEmpty  String name = null;        // ❌ FAILS  — null not allowed
@NotEmpty  String name = "";          // ❌ FAILS  — empty string not allowed
@NotEmpty  String name = "  ";        // ✅ PASSES — whitespace counts as content!

@NotBlank  String name = null;        // ❌ FAILS  — null not allowed
@NotBlank  String name = "";          // ❌ FAILS  — empty string not allowed
@NotBlank  String name = "  ";        // ❌ FAILS  — whitespace-only not allowed
@NotBlank  String name = "Alice";     // ✅ PASSES — has real content
```

**The rule for text fields like name, email, username:** Always use `@NotBlank`. It is the strictest and most sensible for user input.

---

### @NotBlank — For required text fields

```java
@NotBlank
private String name;

// Customise the error message:
@NotBlank(message = "Student name is required. Please enter a name.")
private String name;

// What it checks:
// ❌ null
// ❌ "" (empty string)
// ❌ "   " (spaces only)
// ✅ "Alice" (any real text)
```

---

### @Size — For length limits

```java
// String: checks number of characters
@Size(min = 2, max = 50, message = "Name must be between 2 and 50 characters")
private String name;

// Collection: checks number of items
@Size(min = 1, max = 10, message = "Must select 1 to 10 courses")
private List<String> selectedCourses;

// Examples for String:
// ❌ "A"           → only 1 character — fails min=2
// ✅ "Alice"       → 5 characters — passes
// ❌ "A very very very very very very very very long name..." → fails max=50
```

---

### @Email — For email addresses

```java
@Email(message = "Please enter a valid email address (e.g. alice@school.com)")
private String email;

// ✅ alice@school.com
// ✅ bob.martins@aptech.edu
// ❌ notanemail
// ❌ missing@
// ❌ @nodomain.com
```

---

### @Min and @Max — For number boundaries

```java
@Min(value = 1,   message = "Student ID must be at least 1")
@Max(value = 9999, message = "Student ID cannot exceed 9999")
private int id;

@Min(value = 0,   message = "Age cannot be negative")
@Max(value = 120, message = "Age seems unrealistic")
private int age;

// These work on: int, long, short, byte, and their wrapper types
```

---

### @Positive and @Negative — Quick sign checks

```java
@Positive(message = "Price must be a positive number")
private double price;
// ✅ 100.0, 0.01
// ❌ 0.0 (zero is not positive!)
// ❌ -5.0

@PositiveOrZero   // allows zero too
private int quantity;
// ✅ 0, 1, 50
// ❌ -1

@Negative         // must be less than zero
@NegativeOrZero   // must be zero or less
```

---

### @Pattern — For exact format matching (using Regex)

```java
// Phone number: must be 11 digits starting with 0
@Pattern(
    regexp  = "^0[0-9]{10}$",
    message = "Phone number must be 11 digits and start with 0 (e.g. 08012345678)"
)
private String phone;

// Grade: must be one of A, B, C, D, F
@Pattern(
    regexp  = "^[ABCDF]$",
    message = "Grade must be A, B, C, D, or F"
)
private String grade;

// Nigerian NIN: exactly 11 digits
@Pattern(
    regexp  = "^[0-9]{11}$",
    message = "NIN must be exactly 11 digits"
)
private String nin;
```

> **What is Regex?** A regular expression (regex) is a pattern language for matching text.
> - `^` = start of text
> - `[0-9]` = any digit 0 through 9
> - `{10}` = exactly 10 times
> - `$` = end of text
> 
> So `^0[0-9]{10}$` = "starts with 0, followed by exactly 10 digits, nothing else".
> Regex is its own subject — for now, just know you can use it here and look up patterns online.

---

### @Past and @Future — For dates

```java
import java.time.LocalDate;

// Date of birth must be in the past (cannot be born in the future!)
@Past(message = "Date of birth must be a date in the past")
private LocalDate dateOfBirth;

// Exam date must be in the future (cannot schedule an exam in the past)
@Future(message = "Exam date must be a future date")
private LocalDate examDate;

// @PastOrPresent — today or any past date
// @FutureOrPresent — today or any future date
```

---

### Putting It All Together — Annotated Student Class

```java
public class Student {

    private int id; // ID is set by the system, user doesn't provide it

    @NotBlank(message = "Name cannot be empty")
    @Size(min = 2, max = 80, message = "Name must be 2 to 80 characters")
    private String name;

    @NotBlank(message = "Please select a course")
    private String course;

    @NotBlank(message = "Email address is required")
    @Email(message = "Please enter a valid email (e.g. you@domain.com)")
    private String email;

    @NotBlank(message = "Grade is required")
    @Pattern(regexp = "^[ABCDF]$", message = "Grade must be A, B, C, D, or F")
    private String grade;

    // Constructor, getters, etc.
}
```

---

## 🎮 PART 4: Adding Validation to Your Controller (20 mins)

### The Three-Piece Pattern

Validation in a Controller requires exactly three things, always in this order:

```java
@PostMapping("/students/add")
public String processForm(
        @Valid Student student,
        //↑            ↑
        // 1. @Valid → triggers Bean Validation on 'student'
        //    Spring checks every annotation on Student's fields
        
        BindingResult result,
        //↑
        // 2. BindingResult → MUST come immediately after @Valid object
        //    It holds all the validation errors found
        //    If you put anything between @Valid and BindingResult, it breaks!
        
        Model model) {
    // 3. Check for errors and decide what to do
    
    if (result.hasErrors()) {
        // Validation FAILED — send user back to the form
        // The 'student' object with the user's input is automatically
        // kept in the model, so the form is refilled with their data
        return "add-student"; // re-render the form WITH errors
    }

    // Validation PASSED — all rules satisfied
    // Safe to process the data now
    studentService.save(student);
    return "redirect:/students"; // POST → Redirect → GET
}
```

---

### ⚠️ The BindingResult Must Come IMMEDIATELY After @Valid

This is the most common mistake in this session. Watch carefully:

```java
// ✅ CORRECT — BindingResult immediately after @Valid Student
public String processForm(@Valid Student student, BindingResult result, Model model)

// ❌ WRONG — Model is between @Valid and BindingResult
public String processForm(@Valid Student student, Model model, BindingResult result)
// This will NOT work. Spring will throw an exception.

// The rule: @Valid object and BindingResult are a PAIR.
// They must always be next to each other, in that order.
```

---

### How @Valid Works With the Model Object (vs @RequestParam)

Notice that in the new validation approach, we no longer use `@RequestParam` for each field. Instead, we pass the **entire object** and Spring maps the form fields to it automatically:

```java
// OLD WAY (Session 2 — no validation):
public String processForm(
        @RequestParam String name,
        @RequestParam String email,
        @RequestParam String course) { ... }

// NEW WAY (Session 3 — with validation):
public String processForm(
        @Valid Student student,    // Spring maps ALL form fields to Student
        BindingResult result) { ... }
// For this to work, your HTML form input names must match
// the Student field names EXACTLY:
// <input name="name">   → student.name
// <input name="email">  → student.email
// <input name="course"> → student.course
```

---

### Using ModelAttribute to Pre-bind the Form Object

When showing the form for the first time (GET), you should add an **empty Student object** to the model. This is what Thymeleaf uses to:
1. Pre-fill the form (blank at first, but keeps data if validation fails)
2. Show error messages next to the right fields

```java
// GET — show empty form
@GetMapping("/students/add")
public String showForm(Model model) {
    model.addAttribute("student", new Student()); // empty Student object
    //                  ↑ key name "student" must match th:object="${student}" in HTML
    return "add-student";
}

// POST — process form submission
@PostMapping("/students/add")
public String processForm(@Valid @ModelAttribute("student") Student student,
                          BindingResult result, Model model) {
    if (result.hasErrors()) {
        return "add-student"; // form is re-shown, user's input is preserved
    }
    // ... save and redirect
    return "redirect:/students";
}
```

---

## 🌿 PART 5: Showing Errors in Thymeleaf (20 mins)

### The Goal

When validation fails and the form is re-shown, students need to see:
1. **What went wrong** — a clear error message next to the broken field
2. **Their original input preserved** — they shouldn't lose everything they typed

Here is what a good validation experience looks like:

```
┌─────────────────────────────────────────────┐
│  Add New Student                             │
│                                             │
│  Full Name: [               ]               │
│  ❌ Name cannot be empty                    │  ← error message
│                                             │
│  Email: [  notanemail      ]                │  ← input preserved!
│  ❌ Please enter a valid email address      │  ← error message
│                                             │
│  Course: [  Spring MVC     ]                │  ← this one was fine
│                                             │
│  [  Submit  ]                               │
└─────────────────────────────────────────────┘
```

---

### Thymeleaf Validation Syntax

To connect your form to the Student object and show errors, we use `th:object` and `th:field`:

```html
<!-- The form must use th:object to bind to the Student object from Model -->
<form th:action="@{/students/add}" th:object="${student}" method="post">
<!--                                ↑ th:object binds to model's "student" attribute -->

    <div class="form-group">
        <label>Full Name:</label>
        
        <!-- th:field binds input to the 'name' field of Student -->
        <!-- It automatically sets: id, name, and value attributes -->
        <input type="text" th:field="*{name}" placeholder="Enter full name">
        <!--                        ↑ *{} means "from the bound object (student)" -->
        <!--                          same as ${student.name} -->
        
        <!-- Show error message ONLY if 'name' field has errors -->
        <span class="error-message"
              th:if="${#fields.hasErrors('name')}"
              th:errors="*{name}">
            Name error will appear here
        </span>
        <!--   ↑ th:if   — only renders this span if there's a 'name' error  -->
        <!--   ↑ th:errors — replaces the span content with the error message -->
    </div>

    <div class="form-group">
        <label>Email:</label>
        <input type="email" th:field="*{email}" placeholder="Enter email">
        <span class="error-message"
              th:if="${#fields.hasErrors('email')}"
              th:errors="*{email}">
            Email error here
        </span>
    </div>

    <div class="form-group">
        <label>Course:</label>
        <input type="text" th:field="*{course}" placeholder="Enter course">
        <span class="error-message"
              th:if="${#fields.hasErrors('course')}"
              th:errors="*{course}">
            Course error here
        </span>
    </div>

    <div class="form-group">
        <label>Grade:</label>
        <select th:field="*{grade}">
            <option value="">-- Select Grade --</option>
            <option value="A">A — Excellent</option>
            <option value="B">B — Good</option>
            <option value="C">C — Average</option>
            <option value="D">D — Below Average</option>
            <option value="F">F — Fail</option>
        </select>
        <span class="error-message"
              th:if="${#fields.hasErrors('grade')}"
              th:errors="*{grade}">
            Grade error here
        </span>
    </div>

    <button type="submit">Add Student</button>
</form>
```

---

### Styling Error Messages

Add CSS to make errors visually clear:

```css
/* In your <style> block or CSS file */

.error-message {
    color: #e74c3c;          /* red */
    font-size: 12px;
    display: block;
    margin-top: 4px;
    padding: 4px 8px;
    background-color: #fdf0ef;
    border-left: 3px solid #e74c3c;
    border-radius: 3px;
}

/* Highlight the input field itself when it has an error */
input.field-error, select.field-error {
    border: 1px solid #e74c3c;
    background-color: #fdf0ef;
}

/* Green border when input is valid */
input.field-valid {
    border: 1px solid #27ae60;
}
```

---

### The Complete Validated Form — How It Feels to the User

```
FIRST VISIT (GET /students/add):
→ Form appears empty. No errors shown. Clean and welcoming.

USER fills in:
  Name:   *(empty)*
  Email:  notanemail
  Course: Spring MVC  ← this one is fine
  Grade:  A           ← this one is fine

USER clicks Submit (POST):
→ @Valid runs. Two errors found: name and email.
→ BindingResult.hasErrors() = true
→ Controller returns "add-student" (form is re-shown)

FORM re-renders:
  Name:   [         ]  ← empty, preserved as empty
  ❌ Name cannot be empty

  Email:  [notanemail]  ← user's typo preserved!
  ❌ Please enter a valid email address

  Course: [Spring MVC]  ← preserved and correct — no error
  Grade:  [A]           ← preserved and correct — no error

USER fixes Name and Email, clicks Submit again:
→ @Valid runs. Zero errors.
→ BindingResult.hasErrors() = false
→ Student saved. redirect:/students → 
```

This is a **professional-grade user experience**. The user is never frustrated by losing their work.

---

## 🏛️ PART 6: What is Jakarta EE? (15 mins)

### A Short History — Don't Skip This

```
1999 → Sun Microsystems creates "Java 2 Platform, Enterprise Edition" (J2EE)
       The standard for building enterprise Java applications.
       Very powerful but extremely complicated to use.

2006 → Renamed to "Java EE" (simpler name)
       Spring Framework grows in popularity BECAUSE Java EE is so complex.

2017 → Oracle (who owns Java) hands Java EE over to the Eclipse Foundation
       Eclipse Foundation cannot use the "Java" trademark → renames to:

2018 → "Jakarta EE" is born
       Same technology, same APIs, new name.
       Spring 6 and Spring Boot 3 now use Jakarta EE 10.

TODAY → When you use Spring MVC, you ARE using Jakarta EE.
        Spring doesn't replace it — Spring BUILDS ON TOP of it.
```

---

### What Jakarta EE Provides

Think of Jakarta EE as the **foundations of a skyscraper**. Spring is the floors built on top. Without the foundations, there's nothing to stand on.

Key Jakarta EE components that Spring uses every day:

| Jakarta EE Component | What it does | Where you've seen it |
|---|---|---|
| **Servlet** | The basic unit for handling HTTP requests | DispatcherServlet is a Servlet |
| **HttpServletRequest** | Object representing the incoming request | Available in any Controller method |
| **HttpServletResponse** | Object representing the outgoing response | Used for redirects, cookies |
| **ServletContext** | The application's global configuration | Spring's ApplicationContext wraps this |
| **@WebServlet** | Annotation to create a Servlet | Spring uses this internally |
| **JNDI** | Lookup service for resources (databases) | Used by Spring Data |
| **JPA** | Java Persistence API (database standard) | Spring Data JPA — covered in Session 4! |

---

### The Key Insight

```
Jakarta EE says:                    Spring says:
"Here are the rules and             "Here are easy-to-use tools
 interfaces for Servlets,            built on top of those rules,
 databases, messaging, etc."         so you don't have to deal
                                     with the complexity."

Jakarta EE = The STANDARD           Spring = The FRIENDLY WRAPPER
             (what to do)                     (how to do it easily)
```

An analogy: Jakarta EE is like **electrical standards** (voltage, plug shapes, safety rules). Spring is like a **modern power strip with surge protection and USB ports**. It follows all the standards, but makes life much easier.

---

## 🔌 PART 7: Integrating Spring MVC with Jakarta EE (15 mins)

![Jakarta EE vs Spring Boot](./Assets/jakarta_ee_vs_spring_boot.png)

### Two Ways to Deploy a Spring Application

#### Way 1: The Traditional Jakarta EE Way (WAR file on external Tomcat)

This is how Spring apps were deployed before Spring Boot. You still need to know this for enterprise environments.

**Steps:**

**Step 1:** Change your `pom.xml` packaging from `jar` to `war`:

```xml
<packaging>war</packaging>
```

**Step 2:** Create a class that configures Spring in the Jakarta EE way — replacing `web.xml`:

```java
import org.springframework.web.servlet.support.AbstractAnnotationConfigDispatcherServletInitializer;

public class SpringWebInitializer
    extends AbstractAnnotationConfigDispatcherServletInitializer {

    // This class REPLACES the old web.xml file.
    // It registers the DispatcherServlet with the Jakarta EE container.

    @Override
    protected Class<?>[] getRootConfigClasses() {
        return new Class<?>[] { AppConfig.class };
        // AppConfig is your Spring configuration class
    }

    @Override
    protected Class<?>[] getServletConfigClasses() {
        return new Class<?>[] { WebMvcConfig.class };
        // WebMvcConfig configures Spring MVC (view resolvers, etc.)
    }

    @Override
    protected String[] getServletMappings() {
        return new String[] { "/" };
        // "/" means DispatcherServlet handles ALL requests
    }
}
```

**Step 3:** Create the Spring MVC configuration class:

```java
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.*;

@Configuration
@EnableWebMvc   // ← turns on Spring MVC features
@ComponentScan("com.aptech")  // ← tells Spring where to scan for @Controller etc.
public class WebMvcConfig implements WebMvcConfigurer {

    // Configure where Thymeleaf templates are located
    // (In Spring Boot, this is automatic — here we do it manually)
    @Bean
    public ThymeleafViewResolver viewResolver() {
        ThymeleafViewResolver resolver = new ThymeleafViewResolver();
        resolver.setTemplateEngine(templateEngine());
        resolver.setCharacterEncoding("UTF-8");
        return resolver;
    }
}
```

**Step 4:** Build the WAR file:
```bash
mvn clean package
# Creates: target/spring-intro-0.0.1-SNAPSHOT.war
```

**Step 5:** Copy the WAR file to your Tomcat server's `webapps/` folder and start Tomcat.

---

#### Way 2: The Spring Boot Way (JAR with embedded server) ✅ Recommended

This is what we've been doing since Session 1. Spring Boot handles ALL of the above automatically.

```
✅ No web.xml
✅ No external Tomcat installation
✅ No WAR file complexity
✅ No AbstractAnnotationConfigDispatcherServletInitializer

Just: @SpringBootApplication + mvn spring-boot:run
```

**How Spring Boot achieves this:**

```java
@SpringBootApplication
// This one annotation does the work of:
// @Configuration        — this is a config class
// @EnableAutoConfiguration — auto-configure Spring based on what's on classpath
//   ↑ This is where the magic is. Spring Boot sees you have:
//     spring-boot-starter-web → auto-configures DispatcherServlet
//     spring-boot-starter-thymeleaf → auto-configures Thymeleaf
//     spring-boot-starter-validation → auto-configures Bean Validation
// @ComponentScan        — scan for @Controller, @Service, etc.
public class SpringIntroApplication {
    public static void main(String[] args) {
        SpringApplication.run(SpringIntroApplication.class, args);
    }
}
```

**The Auto-Configuration reads your classpath** (what's in pom.xml) and configures Spring appropriately. This is called **Convention over Configuration** — Spring assumes sensible defaults so you don't have to spell everything out.

---

### Accessing Jakarta EE Objects in Your Controller

Even in Spring Boot, you can still access the raw Jakarta EE objects when you need them:

```java
@Controller
public class DemoController {

    // Spring injects HttpServletRequest automatically — just add it as parameter
    @GetMapping("/info")
    public String getInfo(HttpServletRequest request, Model model) {
        
        // Access raw request information
        String clientIP     = request.getRemoteAddr();   // user's IP address
        String requestURL   = request.getRequestURL().toString();
        String method       = request.getMethod();       // GET or POST
        String userAgent    = request.getHeader("User-Agent"); // browser info
        String sessionId    = request.getSession().getId();    // session ID
        
        model.addAttribute("clientIP",   clientIP);
        model.addAttribute("requestURL", requestURL);
        model.addAttribute("method",     method);
        model.addAttribute("userAgent",  userAgent);
        
        return "info";
    }

    // HttpServletResponse — for advanced response control
    @GetMapping("/download")
    public void downloadFile(HttpServletResponse response) throws Exception {
        response.setContentType("text/plain");
        response.setHeader("Content-Disposition", "attachment; filename=data.txt");
        response.getWriter().write("File content here");
        // This writes directly to the response — no View involved
    }
}
```

---

### The `@WebServlet` Annotation — For Custom Servlets

Sometimes you need to create a raw Jakarta EE Servlet (bypassing Spring MVC entirely). Rare, but important to know:

```java
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/raw-servlet")   // this URL is handled by this raw Servlet
public class MyRawServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws Exception {
        // This is what Spring's DispatcherServlet does for you — but manually
        resp.setContentType("text/html");
        resp.getWriter().println("<h1>Hello from a raw Jakarta EE Servlet!</h1>");
    }
}
```

> **Why does this matter?** Understanding raw Servlets helps you appreciate what Spring MVC eliminates. When you use `@Controller` and `@GetMapping`, Spring is running a Servlet like the above internally — you just don't see it.

---

## 📝 SESSION SUMMARY

### What We Covered

| Topic | Key Takeaway |
|---|---|
| **Why validation** | User input is never trustworthy. Validate everything server-side. |
| **Bean Validation** | A Java standard (JSR-380). Spring uses Hibernate Validator to implement it. |
| **@NotBlank vs @NotNull** | `@NotBlank` is strictest — rejects null, empty, and whitespace. Use for text fields. |
| **@Email, @Size, @Pattern** | Powerful annotations for format and length rules. |
| **@Valid** | The trigger — add to Controller method parameter to activate validation. |
| **BindingResult** | Holds all errors. MUST come immediately after the `@Valid` object. |
| **th:field, th:errors** | Thymeleaf attributes for binding form fields and showing errors. |
| **Jakarta EE** | The standard Spring is built on. DispatcherServlet is a Jakarta EE Servlet. |
| **WAR vs JAR** | WAR = external Tomcat. JAR = embedded Tomcat (Spring Boot default). |
| **Auto-Configuration** | Spring Boot reads pom.xml and configures itself. Zero manual setup. |

---

### 🔑 New Annotations This Session

| Annotation | Where it goes | What it does |
|---|---|---|
| `@NotNull` | Model field | Rejects null values |
| `@NotBlank` | Model field | Rejects null, empty, whitespace |
| `@NotEmpty` | Model field | Rejects null and empty |
| `@Size(min,max)` | Model field | Enforces text/collection length |
| `@Email` | Model field | Validates email format |
| `@Min(value)` | Model field | Minimum numeric value |
| `@Max(value)` | Model field | Maximum numeric value |
| `@Pattern(regexp)` | Model field | Matches a regular expression |
| `@Positive` | Model field | Must be > 0 |
| `@Past` / `@Future` | Model field | Date validation |
| `@Valid` | Controller parameter | Triggers validation on the object |

---

### ❓ Check Your Understanding

1. What is the difference between `@NotNull`, `@NotEmpty`, and `@NotBlank`? When do you use each?
2. Where exactly does `@Valid` go? Where does `BindingResult` go?
3. What happens if you put `Model model` between `@Valid Student student` and `BindingResult result`?
4. What does `th:field="*{name}"` do that `th:value="${student.name}"` does not?
5. What does Jakarta EE provide that Spring is built on top of?
6. What is the difference between a JAR deployment and a WAR deployment?

---

> 👉 **Next Step:** [02_In_Class_Task.md](./02_In_Class_Task.md)
