# 📚 Session 03 — Assignment
### *"Data that hasn't been validated is just a rumour."*

---

> ⏱️ **Estimated Time:** 1.5 – 2 hours
> 📅 **Due:** Before Session 04 begins
> 📤 **Submission:** Push to GitHub and share your repo link
> 🎯 **Goal:** Master validation completely, then preview how we connect to a real database

---

## 📤 SUBMISSION

```bash
git add .
git commit -m "Session 03 Assignment: Validation + Jakarta EE"
git push
```

Send your GitHub link to your instructor. **Not submitted until link is received.**

---

## 📋 PART A — Core Tasks

---

### Task A1: Add a Phone Number Field with Validation

Extend the `Student` class and form to include a phone number field.

**Requirements:**
- Field name: `phone`
- Must not be blank
- Must match Nigerian phone format: starts with `0`, exactly 11 digits
- Error message: `"Phone number must be 11 digits and start with 0 (e.g. 08012345678)"`

**Steps:**
1. Add `phone` field to `Student.java` with correct annotations
2. Add getter and setter for `phone`
3. Add the form group to `add-student.html`
4. Add the phone column to `students.html` table

**Test cases to verify:**
```
"0801234567"   → ❌ only 10 digits
"08012345678"  → ✅ correct
"8012345678"   → ❌ doesn't start with 0
"080ABCDEFGH"  → ❌ contains letters
"0801 234 5678"→ ❌ contains spaces
```

---

### Task A2: Add a Registration Number Field

Add a registration number field to your Student class:

**Requirements:**
- Field name: `regNumber`
- Must not be blank
- Must follow the format: `APT-YYYY-NNNN`
  - Where `YYYY` is a 4-digit year and `NNNN` is a 4-digit number
  - Example: `APT-2024-0042`, `APT-2023-1001`
- Hint: Use `@Pattern` with regex `^APT-[0-9]{4}-[0-9]{4}$`
- Error message: `"Registration number must be in format APT-YYYY-NNNN (e.g. APT-2024-0042)"`

---

### Task A3: Create a Separate "Edit Student" Form with Validation

This is a bigger task. Build an edit form so existing students can be updated.

**Steps:**

**1. Add GET endpoint to show edit form:**
```java
@GetMapping("/students/edit/{id}")
public String showEditForm(@PathVariable int id, Model model) {
    // Find the student by ID
    // If not found, redirect to /students
    // If found, add to model and return "edit-student" view
}
```

**2. Add POST endpoint to process edit:**
```java
@PostMapping("/students/edit/{id}")
public String processEdit(@PathVariable int id,
                          @Valid @ModelAttribute("student") Student student,
                          BindingResult result,
                          Model model) {
    // If validation errors → return "edit-student"
    // If valid → update the student in the list → redirect:/students
}
```

**3. Create `edit-student.html`** — same structure as `add-student.html` but:
- Title says "Edit Student"
- The form is pre-filled with the student's existing data
- Submit button says "Save Changes"
- There's a "Cancel" link that goes back to `/students`

**4. Add "Edit" link to each row in `students.html`:**
```html
<a th:href="@{/students/edit/{id}(id=${student.id})}">Edit</a>
```

**Test:** Edit Alice's grade from A to B. Refresh the page. Confirm the change persists.

---

### Task A4: Understand and Document

Create a file called `validation_notes.md` in your project folder. Answer these questions in your own words:

1. What is the difference between `@NotNull`, `@NotEmpty`, and `@NotBlank`? Write an example where each would fail but the others would pass.
2. Why does `BindingResult` HAVE to come immediately after the `@Valid` parameter?
3. In your own words, explain what `th:object="${student}"` does and why the form needs it.
4. What would a hacker potentially do if you had NO server-side validation?
5. What is the difference between a WAR file and a JAR file? When would you use each?

---

## 🔭 PART B — Preview of Session 4 (Read & Think)

> Session 4 covers: **Spring Boot + Spring Data + JPA + MySQL**
>
> This is the session where your student data finally survives app restarts!

---

### The Problem We've Been Living With

Every time you restart your Spring application, your student list resets. All the students you added are **gone forever**. That's because you're storing them in a Java `List` in memory.

```java
// Session 2 & 3 — data lives in RAM
private List<Student> students = new ArrayList<>(List.of(
    new Student(1, "Alice", ...),
    new Student(2, "Bob", ...)
));
// App stops → RAM clears → data gone. Every. Single. Time.
```

**The solution is a Database.** A database saves data to disk. App restarts 100 times — data is still there.

---

### What Session 4 Introduces

**Spring Data JPA** is Spring's way of talking to databases without writing raw SQL.

Here is a taste of what's coming — just read it, don't code it yet:

**Step 1:** Add your Student class to the database by adding TWO annotations:
```java
@Entity   // ← "This class maps to a database table"
@Table(name = "students")  // ← "The table is called 'students'"
public class Student {

    @Id               // ← "This field is the primary key"
    @GeneratedValue   // ← "Database auto-generates the ID"
    private int id;

    // Other fields stay the same...
}
```

**Step 2:** Create a Repository — Spring generates the SQL for you:
```java
public interface StudentRepository extends JpaRepository<Student, Integer> {
    // You write NOTHING here — Spring generates:
    // save(), findById(), findAll(), delete(), count()
    // Automatically!
}
```

**Step 3:** Use it in your Controller:
```java
@Autowired
private StudentRepository studentRepo;

@GetMapping("/students")
public String showStudents(Model model) {
    List<Student> students = studentRepo.findAll(); // ← real DB query!
    model.addAttribute("students", students);
    return "students";
}
```

---

### 🧠 Think About This Before Session 4

1. Right now your `Student` class has a `private List<Student> students` field in the Controller. When you use a database, where does that list go? Who replaces it?
2. What is a "Primary Key" in a database? Why must every record have one?
3. Look at `JpaRepository<Student, Integer>` — what do you think `Student` and `Integer` represent here?
4. Think about your validated form. When validation passes and you call `studentRepo.save(student)`, what needs to happen for the student to be stored permanently?

---

### 📌 Terms to Research Before Session 4

| Term | Why it matters |
|---|---|
| **JPA (Java Persistence API)** | The Java standard for database interaction |
| **ORM (Object-Relational Mapping)** | Mapping Java objects ↔ database tables |
| **Entity** | A Java class that maps to a database table |
| **Repository** | A Spring interface for database operations |
| **CRUD** | Create, Read, Update, Delete — the 4 basic database operations |
| **Primary Key** | A unique identifier for each database row |
| **`application.properties`** | Config file where you put your database connection details |

---

## 📝 What to Bring to Session 4

- [ ] Phone number field added and validated on the form
- [ ] Registration number field with custom pattern working
- [ ] Edit form working (pre-filled, validated, saves changes)
- [ ] `validation_notes.md` with your answers to Part A4
- [ ] At least 2 questions from the "Think About This" section
- [ ] GitHub repository updated and link sent

---

## 🏆 BONUS — Global Error Summary at Top of Form

Real-world forms often show a summary of ALL errors at the top, in addition to inline errors. Build this:

```html
<!-- Show a summary box at the top of the form if there are ANY errors -->
<div th:if="${#fields.hasAnyErrors()}"
     style="background:#fdf0ef; border:1px solid #e74c3c;
            border-radius:6px; padding:16px; margin-bottom:20px;">
    <strong style="color:#c0392b;">⚠️ Please fix the following errors:</strong>
    <ul style="color:#e74c3c; margin:8px 0 0 0; padding-left:20px;">
        <li th:each="err : ${#fields.allErrors()}"
            th:text="${err}">
            Error message
        </li>
    </ul>
</div>
```

When the user submits with 3 errors, they see a box at the top listing all 3, AND red messages under each field. This is the standard UX pattern used by professional web apps.

---

> 💡 **Professor's Note:** Session 4 is where this course clicks for most students. The database makes everything real. The students you create in class will still be there when you open your laptop tomorrow morning. That permanence changes how you think about web development. Come ready.

---

*Session 03 Assignment | Building Java Web Applications with Spring Framework*
*© 2024 Aptech Limited*
