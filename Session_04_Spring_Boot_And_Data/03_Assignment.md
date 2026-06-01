# 📚 Session 04 — Assignment
### *"If you can CRUD it, you can build anything."*

---

> ⏱️ **Estimated Time:** 1.5 – 2 hours
> 📅 **Due:** Before Session 05 begins
> 📤 **Submission:** Push to GitHub and share your repo link
> 🎯 **Goal:** Complete the CRUD (Create, Read, Update, Delete) cycle using Spring Data JPA.

---

## 📤 SUBMISSION

```bash
git add .
git commit -m "Session 04 Assignment: MySQL connection and complete CRUD"
git push
```

Send your GitHub link to your instructor. **Not submitted until link is received.**

---

## 📋 PART A — Core Tasks

### Task A1: Implement the Update/Edit Feature (with Database)

In Session 3, you built an Edit form that updated the Java `List`. Now, rewrite it to update the database using `studentRepo.save()`.

**Hint:**
1. In your `POST /students/edit/{id}` method, validate the student first.
2. If valid, set the ID of the incoming student object: `student.setId(id);`
3. Call `studentRepo.save(student);`
*(Wait, `save()` is for adding new records, right? Yes, but in JPA, if the object already has an ID that exists in the database, `save()` will run an SQL `UPDATE` instead of an `INSERT`!)*

### Task A2: Implement the Delete Feature

Add a feature to delete a student from the database.

**Steps:**
1. In `students.html`, add a "Delete" button or link next to the "Edit" link in the actions column.
   ```html
   <a th:href="@{/students/delete/{id}(id=${student.id})}" 
      onclick="return confirm('Are you sure you want to delete this student?')">Delete</a>
   ```
2. In `StudentController.java`, add the endpoint to handle this:
   ```java
   @GetMapping("/students/delete/{id}")
   public String deleteStudent(@PathVariable int id) {
       // Call the deleteById method on your repository
       studentRepo.deleteById(id);
       
       // Redirect back to the list
       return "redirect:/students";
   }
   ```
3. Test it. Add a dummy student, then delete them. Check the console to see the `Hibernate: delete from students where id=?` SQL command.

### Task A3: Add Custom Query Methods (The Magic of Spring Data)

Right now, your search feature (from Session 2 Bonus) is probably filtering the Java List manually using `.stream().filter(...)`. 

**This is terrible for databases.** If you have 1 million students, you do not want to download all 1 million into Java RAM just to filter them. You want MySQL to do the filtering using SQL!

1. Open `StudentRepository.java`.
2. Add this exact line inside the interface:
   ```java
   List<Student> findByNameContainingIgnoreCase(String name);
   ```
3. Update your Controller's search logic:
   ```java
   if (search != null && !search.isBlank()) {
       // Let the database do the filtering!
       displayList = studentRepo.findByNameContainingIgnoreCase(search);
   } else {
       displayList = studentRepo.findAll();
   }
   ```
4. Test your search bar. Look at the console. You should see:
   `Hibernate: select ... from students where upper(name) like upper(?)`
   Spring wrote that complex query for you just from the method name!

---

## 🔭 PART B — Preview of Session 5 (Read & Think)

> Session 5 covers: **Spring Boot REST APIs and Postman**
>
> We will step away from HTML forms and learn how computers talk directly to other computers.

### The Evolution of Web Applications

So far, we have built a **Server-Side Rendered (SSR) Web Application**. 
- The Server (Spring) fetches data.
- The Server merges data with HTML (Thymeleaf).
- The Server sends a fully finished Web Page to the Browser.

**But what if you want to build a Mobile App?**
An Android app doesn't want HTML. It just wants the pure data (like JSON).

In Session 5, we will build a **REST API**.
Instead of returning `return "students";` (which renders HTML), we will return the raw data directly:

```json
[
  { "id": 1, "name": "Alice Johnson", "grade": "A" },
  { "id": 2, "name": "Bob Martins", "grade": "B" }
]
```

### 🧠 Think About This Before Session 5

1. If our application doesn't return HTML anymore, how will we test it? (You can't really use a web browser to submit POST forms if there's no HTML form!)
2. Look up the term **JSON (JavaScript Object Notation)**. What does it look like? Why is it the standard language of the internet?
3. What is the difference between `@Controller` and `@RestController` in Spring?

---

### 📌 Tools to Install Before Session 5

Next session, we will not be using a web browser to test our application. We will use a professional developer tool for testing APIs.

**Download and Install:** [Postman](https://www.postman.com/downloads/) (Create a free account or skip signing in).

---

## 📝 What to Bring to Session 5

- [ ] Delete feature working (clicking delete removes from DB immediately)
- [ ] Edit feature successfully saving changes to the MySQL database
- [ ] Search feature updated to use `findByNameContainingIgnoreCase` in the Repository
- [ ] Postman installed on your machine
- [ ] GitHub repository updated and link sent

---

## 🏆 BONUS — Real-World Feature: Soft Delete

In enterprise applications, we almost never *actually* delete records from the database using `DELETE FROM...`. If a student drops out, we still need their records for auditing.

Instead of a "Hard Delete" (`studentRepo.deleteById(id)`), implement a **Soft Delete**:

1. Add a new field to `Student.java`: `private boolean active = true;`
2. Run your app so Hibernate updates the table.
3. Change your "Delete" controller method: Instead of deleting, fetch the student, set `active = false`, and `save()` it.
4. Update your `StudentRepository` to only find active students: 
   `List<Student> findByActiveTrue();`
5. Update your Controller to use `findByActiveTrue()` instead of `findAll()`.

Now, when you click Delete, the student vanishes from the web page, but if you look inside IntelliJ's Database viewer... the data is still safely in the table, just marked `active = 0`.

---

> 💡 **Professor's Note:** If you completed the Bonus, congratulations. You are now writing code exactly like a professional software engineer. Soft Deletes are standard industry practice.

---

*Session 04 Assignment | Building Java Web Applications with Spring Framework*
*© 2024 Aptech Limited*
