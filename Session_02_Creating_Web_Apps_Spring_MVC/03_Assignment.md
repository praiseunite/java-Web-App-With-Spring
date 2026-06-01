# 📚 Session 02 — Assignment
### *"A page that shows data is good. A page that accepts data is powerful."*

---

> ⏱️ **Estimated Time:** 1.5 – 2 hours at home
> 📅 **Due:** Before Session 03 begins
> 📤 **Submission:** Push to YOUR GitHub repository and share the link
> 🎯 **Goal:** Solidify MVC, GET/POST, and Thymeleaf — then preview Session 3 topics

---

## 📤 SUBMISSION REMINDER

Push your completed work to GitHub before next class:

```bash
git add .
git commit -m "Session 02 Assignment: Student portal with forms"
git push
```

Share your repo link with your instructor. **Assignment not counted until link is received.**

---

## 📋 PART A — Core Tasks (Must Complete All)

---

### Task A1: Expand the Student List Page

Your student list from class only showed ID, Name, and Course.

Add **two more columns** to the `Student` class and display them:
- `email` — the student's email address (a `String`)
- `grade` — their current grade: A, B, C, D, or F (a `String`)

**Steps:**
1. Open `Student.java` and add the two new fields, update the constructor, and add getters.
2. Update `StudentController.java` to pass email and grade when creating students.
3. Update `students.html` to add the two new columns to the table.

Your table should now look like:

```
| ID | Name          | Course         | Email              | Grade |
|----|---------------|----------------|--------------------|-------|
| 1  | Alice Johnson | Spring MVC     | alice@school.com   |   A   |
| 2  | Bob Martins   | Spring Boot    | bob@school.com     |   B   |
| 3  | Charlie O.    | Spring Security| charlie@school.com |   A   |
```

---

### Task A2: Build an "Add Student" Form (GET + POST)

This task introduces form submission — the cornerstone of web applications.

**Part 1 — Create the form page (GET)**

Add this method to `StudentController.java`:

```java
@GetMapping("/students/add")
public String showAddForm() {
    return "add-student"; // will look for templates/add-student.html
}
```

Create `src/main/resources/templates/add-student.html`:

```html
<!DOCTYPE html>
<html xmlns:th="http://www.thymeleaf.org">
<head>
    <title>Add New Student</title>
    <style>
        body { font-family: Arial, sans-serif; max-width: 500px; margin: 40px auto; padding: 0 20px; }
        h1   { color: #2c3e50; }
        .form-group { margin-bottom: 16px; }
        label { display: block; margin-bottom: 6px; font-weight: bold; color: #555; }
        input, select {
            width: 100%; padding: 10px; border: 1px solid #ddd;
            border-radius: 6px; box-sizing: border-box; font-size: 14px;
        }
        button {
            background-color: #27ae60; color: white; padding: 12px 24px;
            border: none; border-radius: 6px; cursor: pointer; font-size: 16px; width: 100%;
        }
        button:hover { background-color: #219a52; }
        .back-link { display: block; margin-top: 16px; color: #666; }
    </style>
</head>
<body>
    <h1>➕ Add New Student</h1>

    <form action="/students/add" method="post">
    <!--        ↑ sends POST request to /students/add when submitted -->

        <div class="form-group">
            <label for="name">Full Name:</label>
            <input type="text" id="name" name="name" placeholder="e.g. Alice Johnson" required>
        </div>

        <div class="form-group">
            <label for="course">Course:</label>
            <input type="text" id="course" name="course" placeholder="e.g. Spring MVC" required>
        </div>

        <div class="form-group">
            <label for="email">Email Address:</label>
            <input type="email" id="email" name="email" placeholder="e.g. alice@school.com" required>
        </div>

        <div class="form-group">
            <label for="grade">Current Grade:</label>
            <select id="grade" name="grade">
                <option value="A">A — Excellent</option>
                <option value="B">B — Good</option>
                <option value="C">C — Average</option>
                <option value="D">D — Below Average</option>
                <option value="F">F — Fail</option>
            </select>
        </div>

        <button type="submit">Add Student</button>
    </form>

    <a class="back-link" href="/students">← Back to Student List</a>
</body>
</html>
```

**Part 2 — Handle the form submission (POST)**

Add this POST handler to `StudentController.java`:

```java
@PostMapping("/students/add")
public String processAddStudent(
        @RequestParam String name,
        @RequestParam String course,
        @RequestParam String email,
        @RequestParam String grade,
        Model model) {

    // For now, just show a confirmation message
    // (In Session 4, we will save to a real database!)
    model.addAttribute("message",
        "✅ Student '" + name + "' enrolled in '" + course + "' successfully!");
    model.addAttribute("studentName", name);
    model.addAttribute("studentCourse", course);
    model.addAttribute("studentEmail", email);
    model.addAttribute("studentGrade", grade);

    return "confirmation";
}
```

Create `src/main/resources/templates/confirmation.html`:

```html
<!DOCTYPE html>
<html xmlns:th="http://www.thymeleaf.org">
<head>
    <title>Student Added</title>
    <style>
        body { font-family: Arial, sans-serif; max-width: 500px; margin: 40px auto; text-align: center; }
        .success-box {
            background: #d4edda; border: 1px solid #c3e6cb;
            border-radius: 8px; padding: 24px; margin: 20px 0;
        }
        h1 { color: #155724; }
        .detail { color: #555; margin: 8px 0; }
        a { display: inline-block; margin: 8px; padding: 10px 20px;
            background: #27ae60; color: white; border-radius: 6px; text-decoration: none; }
    </style>
</head>
<body>
    <div class="success-box">
        <h1>🎉 Success!</h1>
        <p th:text="${message}">Student added.</p>
        <p class="detail">Name: <strong th:text="${studentName}">-</strong></p>
        <p class="detail">Course: <strong th:text="${studentCourse}">-</strong></p>
        <p class="detail">Email: <strong th:text="${studentEmail}">-</strong></p>
        <p class="detail">Grade: <strong th:text="${studentGrade}">-</strong></p>
    </div>
    <a href="/students">View All Students</a>
    <a href="/students/add">Add Another</a>
</body>
</html>
```

**Test it:**
1. Visit `http://localhost:8080/students/add`
2. Fill in the form and click "Add Student"
3. You should see the confirmation page with the details you entered

---

### Task A3: Add a "View Student Detail" Page

Add a page that shows the full details for ONE student using `@PathVariable`.

**In `StudentController.java`**, first move the student list to a field so it can be shared between methods:

```java
@Controller
public class StudentController {

    // This list is shared across ALL methods in this controller
    // (In Session 4, a database will replace this)
    private List<Student> students = new ArrayList<>(List.of(
        new Student(1, "Alice Johnson",  "Spring MVC",     "alice@school.com",  "A"),
        new Student(2, "Bob Martins",    "Spring Boot",    "bob@school.com",    "B"),
        new Student(3, "Charlie Okafor", "Spring Security","charlie@school.com","A")
    ));

    @GetMapping("/students")
    public String showStudents(Model model) {
        model.addAttribute("students", students);
        model.addAttribute("pageTitle", "Our Students");
        model.addAttribute("totalCount", students.size());
        return "students";
    }

    @GetMapping("/students/{id}")
    public String showStudentDetail(@PathVariable int id, Model model) {
        // Find the student whose ID matches
        Student found = null;
        for (Student s : students) {
            if (s.getId() == id) {
                found = s;
                break;
            }
        }

        if (found == null) {
            // Student not found — pass error message
            model.addAttribute("error", "Student with ID " + id + " was not found.");
            return "error-page";
        }

        model.addAttribute("student", found);
        return "student-detail";
    }
}
```

Create `src/main/resources/templates/student-detail.html`:

```html
<!DOCTYPE html>
<html xmlns:th="http://www.thymeleaf.org">
<head>
    <title th:text="'Student: ' + ${student.name}">Student Detail</title>
    <style>
        body { font-family: Arial, sans-serif; max-width: 500px; margin: 40px auto; padding: 0 20px; }
        .card {
            background: white; border-radius: 10px; padding: 24px;
            box-shadow: 0 2px 12px rgba(0,0,0,0.1);
        }
        .field { margin: 12px 0; display: flex; gap: 16px; }
        .label { font-weight: bold; color: #666; min-width: 80px; }
        .value { color: #333; }
        .grade-badge {
            background: #27ae60; color: white;
            padding: 2px 10px; border-radius: 12px;
        }
        a { color: #2980b9; text-decoration: none; }
    </style>
</head>
<body>
    <h1>👤 Student Profile</h1>

    <div class="card">
        <div class="field">
            <span class="label">ID:</span>
            <span class="value" th:text="${student.id}">-</span>
        </div>
        <div class="field">
            <span class="label">Name:</span>
            <span class="value" th:text="${student.name}">-</span>
        </div>
        <div class="field">
            <span class="label">Course:</span>
            <span class="value" th:text="${student.course}">-</span>
        </div>
        <div class="field">
            <span class="label">Email:</span>
            <span class="value" th:text="${student.email}">-</span>
        </div>
        <div class="field">
            <span class="label">Grade:</span>
            <span class="value">
                <span class="grade-badge" th:text="${student.grade}">-</span>
            </span>
        </div>
    </div>

    <br>
    <a href="/students">← Back to All Students</a>
</body>
</html>
```

Also update `students.html` to add a "View" link in each row:

```html
<!-- Replace the existing <tr th:each...> block with this: -->
<tr th:each="student : ${students}">
    <td th:text="${student.id}">1</td>
    <td th:text="${student.name}">Name</td>
    <td th:text="${student.course}">Course</td>
    <td th:text="${student.email}">Email</td>
    <td th:text="${student.grade}">Grade</td>
    <td>
        <a th:href="@{/students/{id}(id=${student.id})}">View →</a>
    </td>
</tr>
```

**Test:** Visit `/students` → click "View →" on any row → see that student's detail page.

---

## 🔭 PART B — Preview of Session 3 (Read & Think)

> Session 3 covers: **Spring Validation** and **Jakarta EE Web Integration**
> Read this section, think about it, and bring your thoughts to class.

---

### The Problem Coming in Session 3

Right now, your "Add Student" form has a big weakness.

**Try this:** Go to `http://localhost:8080/students/add` and submit the form with:
- Name: *(leave it completely empty)*
- Course: *(leave it empty)*
- Email: `notanemail` *(not a valid email format)*

What happens? The form submits anyway! Empty names and fake emails go through without any complaint.

**That is a serious problem** for a real application. Imagine:
- A student registers with no name
- Someone enters a fake email and you can never contact them
- A grade of "Z" gets entered (not a real grade)

**Session 3 is about STOPPING this.** We will learn:

1. **Spring Validation annotations** — rules you attach to your model class:
   ```java
   @NotBlank(message = "Name cannot be empty")
   private String name;
   
   @Email(message = "Please enter a valid email address")
   private String email;
   ```

2. **`@Valid` in the Controller** — tells Spring to check the rules before running your code:
   ```java
   public String addStudent(@Valid Student student, BindingResult result) {
       if (result.hasErrors()) {
           return "add-student"; // send them back with error messages
       }
       // Only reaches here if ALL rules passed
   }
   ```

3. **Showing error messages in Thymeleaf:**
   ```html
   <p th:if="${#fields.hasErrors('name')}" 
      th:errors="*{name}" 
      style="color:red">Name error message here</p>
   ```

---

### 🧠 Think About This Before Session 3

1. What other validation rules do you think should exist for the student form? List at least 3.
2. What should happen if validation fails — should the user lose everything they typed, or should the form keep their input?
3. Why is server-side validation important even if the browser's `required` attribute already stops empty fields?

Write your answers in `my_notes.txt` and bring them to class.

---

### 📌 Terms to Research Before Session 3

| Term | Why it matters |
|---|---|
| **Bean Validation (JSR-380)** | The Java standard for validation rules |
| **`@NotBlank` vs `@NotNull` vs `@NotEmpty`** | Three similar but different annotations |
| **`BindingResult`** | The object that holds all validation errors |
| **`@Size`** | Validates minimum/maximum length |
| **`@Pattern`** | Validates against a regular expression |

---

## 📝 What to Bring to Session 3

- [ ] `http://localhost:8080/students` showing a table with 5+ columns including email and grade
- [ ] `http://localhost:8080/students/add` form working and submitting to confirmation page
- [ ] `http://localhost:8080/students/1` showing a student detail page
- [ ] `my_notes.txt` with Part B answers
- [ ] Your GitHub repository updated and link sent to instructor

---

## 🏆 BONUS — For Those Who Want More

### Bonus 1: Add a Search Feature

Add a search box to the students page. When a name is typed and submitted, show only matching students.

**Hint:** You need a form with `method="get"` and `action="/students"`, and a `@RequestParam(required=false)` in the controller.

### Bonus 2: Style It Properly

Make your student portal look like a proper web app. Use a consistent colour scheme, add a navigation bar at the top, and make it look something like this:

```
┌────────────────────────────────────────────┐
│  🌱 Spring Student Portal  [Students] [Add]│  ← Nav bar
├────────────────────────────────────────────┤
│  Our Students                   3 enrolled │
│  ┌────┬─────────┬────────┬───────┬───────┐ │
│  │ ID │  Name   │ Course │ Email │ Grade │ │
│  └────┴─────────┴────────┴───────┴───────┘ │
└────────────────────────────────────────────┘
```

---

> 💡 **Professor's Note:** The student who builds the bonus search feature today will understand `@RequestParam` better than any lecture can teach. Do it. You will thank yourself in Session 4.

---

*Session 02 Assignment | Building Java Web Applications with Spring Framework*
*© 2024 Aptech Limited*
