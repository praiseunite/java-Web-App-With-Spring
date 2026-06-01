# ✏️ Session 04 — In-Class Task
### *"Plug it in, turn it on, and watch the database come alive."*

---

> ⏱️ **Estimated Time:** 45–60 minutes
> 📌 **Rule:** Type every configuration property carefully. One typo in `application.properties` will break the connection.
> 🎯 **What You Will Build:** You will replace the temporary Java `List` in your Controller with a real database connection. Students added will survive server restarts!

---

## 🎯 Before We Start

Right now, your `StudentController` has this line:
```java
private List<Student> students = new ArrayList<>(...);
```
**Today, we delete that line forever.**

---

## ✅ Pre-Check

- [ ] My `spring-intro` project is open in IntelliJ.
- [ ] XAMPP is running, and the MySQL module has a green background.
- [ ] I have created the `aptech_db` database in phpMyAdmin.

---

## 🔧 Step 1: Add Dependencies

1. Open `pom.xml`.
2. Add these two dependencies inside the `<dependencies>` block:

```xml
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-data-jpa</artifactId>
</dependency>

<dependency>
    <groupId>com.mysql</groupId>
    <artifactId>mysql-connector-j</artifactId>
    <scope>runtime</scope>
</dependency>
```

3. Click the small **"Load Maven Changes"** (M) icon that appears in the top right. Wait for the progress bar at the bottom to finish.

---

## 📄 Step 2: Configure Application Properties

1. In the Project panel, go to `src/main/resources/application.properties`.
2. Delete everything in the file (if anything is there).
3. Type the following exactly as written:

```properties
# 1. Database Connection Info
spring.datasource.url=jdbc:mysql://localhost:3306/aptech_db
spring.datasource.username=root
spring.datasource.password=
spring.datasource.driver-class-name=com.mysql.cj.jdbc.Driver

# 2. Hibernate (JPA) Settings
# 'update' means: "Create the table if it doesn't exist, update it if I add fields"
spring.jpa.hibernate.ddl-auto=update

# 3. Console Settings
# Show me the SQL that Hibernate generates automatically!
spring.jpa.show-sql=true
```

---

## 🧬 Step 3: Turn Student into a Database Entity

Open `Student.java`. We need to add JPA annotations.

1. Add these imports at the top:
```java
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
```

2. Add `@Entity` and `@Table` immediately above the class declaration:
```java
@Entity
@Table(name = "students")
public class Student {
```

3. Add `@Id` and `@GeneratedValue` immediately above the `id` field:
```java
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;
```

> **What did you just do?**
> You mapped the `Student` Java class to a MySQL table named `students`. You mapped the `id` field to be the Primary Key, and told MySQL to Auto-Increment it.

---

## 🔌 Step 4: Create the Repository Interface

1. Right-click on your base package (`com.aptech.springintro`).
2. Select **New → Java Class**.
3. Choose **Interface** from the list.
4. Name it: `StudentRepository`
5. Press Enter.

Type this code:

```java
package com.aptech.springintro;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface StudentRepository extends JpaRepository<Student, Integer> {
    
    // Nothing inside! Spring Data JPA provides save(), findAll(), findById() automatically.

}
```

---

## 🎮 Step 5: Update the Controller

Open `StudentController.java`. **This is the big change.**

1. **Delete** the hardcoded `List<Student> students = new ArrayList<>();` field completely.
2. Replace it with your new Repository:

```java
import org.springframework.beans.factory.annotation.Autowired;

@Controller
public class StudentController {

    @Autowired
    private StudentRepository studentRepo;
    
    // ... rest of controller ...
```
> `@Autowired` tells Spring: "Please create a StudentRepository object and inject it here for me to use."

3. **Update `list()` method (GET /students):**
```java
@GetMapping("/students")
public String list(Model model) {
    // Fetch all students from the DATABASE!
    List<Student> dbStudents = studentRepo.findAll();
    
    model.addAttribute("students", dbStudents);
    model.addAttribute("pageTitle", "Our Students");
    model.addAttribute("totalCount", dbStudents.size());
    return "students";
}
```

4. **Update `processAdd()` method (POST /students/add):**
```java
@PostMapping("/students/add")
public String processAdd(
        @Valid @ModelAttribute("student") Student student,
        BindingResult result) {
        
    if (result.hasErrors()) return "add-student";
    
    // Save to the DATABASE! (Hibernate generates the SQL INSERT query)
    studentRepo.save(student);
    
    return "redirect:/students";
}
```

5. **Update `viewDetail()` method (GET /students/{id}):**
```java
@GetMapping("/students/{id}")
public String viewDetail(@PathVariable int id, Model model) {
    
    // Fetch one student from database. If not found, returns null.
    Student found = studentRepo.findById(id).orElse(null);
    
    if (found == null) {
        model.addAttribute("error", "Student not found.");
        return "error-page";
    }
    model.addAttribute("student", found);
    return "student-detail";
}
```

---

## ▶️ Step 6: The Ultimate Test

1. Start your Spring Boot application.
2. Watch the IntelliJ console carefully. You should see lines like this:
   `Hibernate: create table students (id integer not null auto_increment, course varchar(255), ... primary key (id))`
   *(Spring automatically created the table!)*
3. Go to `http://localhost:8080/students`
   - It should be **empty**. (Because the database is new!)
4. Add a student using the form.
   - Watch the console: `Hibernate: insert into students (course, email, grade, name, ...) values (?, ?, ?, ?, ...)`
5. Add another student.
6. **THE ACID TEST:** Click the red **STOP** button in IntelliJ to kill the server.
7. Click **Play** to restart it.
8. Refresh your browser at `/students`.
   - **Are your students still there?** If yes, YOU DID IT! Data persistence achieved! 🎉

---

## 🔍 Step 7: Verify in Database Tool

Let's look at the actual database rows.

1. Open IntelliJ's **Database** tool window (right side of IDE).
2. Expand `aptech_db` → `tables`.
3. Double-click the `students` table.
4. You should see a spreadsheet view of the data you just entered via the browser form.

---

## 🤔 Reflection Questions

1. In `Student.java`, why did we use `@GeneratedValue(strategy = GenerationType.IDENTITY)` on the `id` field? What does it tell MySQL to do?
2. If you change a field name in `Student.java` from `email` to `emailAddress` and restart the app, what does `spring.jpa.hibernate.ddl-auto=update` do?
3. Where did the `findAll()` and `save()` methods come from if we left `StudentRepository` completely empty?
4. Look at the console. Why does the SQL query use `?` instead of the actual data? (e.g., `values (?, ?, ?)`). *(Hint: Think about security against hackers).*

---

> ✅ Show your instructor: your IntelliJ console showing the `Hibernate: insert...` statement after adding a student.
>
> 👉 **Next Step:** [03_Assignment.md](./03_Assignment.md)
