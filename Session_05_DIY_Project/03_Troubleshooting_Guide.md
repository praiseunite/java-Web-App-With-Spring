# 🚑 Session 05 — DIY Troubleshooting Guide
### *"Don't panic. Read the error message."*

---

As an independent developer today, you will face errors. That is normal! Before you call the instructor, look at this list of the Top 10 most common Spring Boot errors and how to fix them yourself.

---

### ❌ Error 1: "Web server failed to start. Port 8080 was already in use."
**The Cause:** You already have a Spring Boot application running in the background. You cannot run two apps on the same port.
**The Fix:** 
1. Look at the top right of IntelliJ.
2. Click the Red Square (Stop) button. 
3. Try pressing Play again.

### ❌ Error 2: "Communications link failure" or "Connection refused"
**The Cause:** Spring Boot is trying to talk to MySQL, but MySQL isn't answering.
**The Fix:**
1. Is XAMPP open?
2. Is the MySQL module running (green background)?
3. If yes, check `application.properties` — did you spell `aptech_corp_db` correctly?

### ❌ Error 3: "Unknown database 'aptech_corp_db'"
**The Cause:** You told Spring Boot to connect to a database that doesn't exist yet.
**The Fix:** Open your browser, go to `http://localhost/phpmyadmin`, and click "New" to create the database. Spring creates *tables*, but you must create the *database* manually.

### ❌ Error 4: "Cannot resolve symbol 'Entity'" or "'Id'"
**The Cause:** You forgot to add the JPA dependency to your project.
**The Fix:** Open `pom.xml` and ensure `spring-boot-starter-data-jpa` is in the `<dependencies>` list. Click the Maven reload button.

### ❌ Error 5: "Cannot load driver class: com.mysql.cj.jdbc.Driver"
**The Cause:** You forgot the MySQL Connector. Spring knows *how* to talk database language, but it's missing the physical translator for MySQL.
**The Fix:** Open `pom.xml` and add the `mysql-connector-j` dependency.

### ❌ Error 6: "No default constructor for entity..."
**The Cause:** Hibernate tried to read an `Employee` from the database, but it doesn't know how to create an empty `Employee` object first.
**The Fix:** Open `Employee.java` and add `public Employee() {}`.

### ❌ Error 7: "Cannot use *{...} expressions without a selection target"
**The Cause:** You used `th:field="*{name}"` in your HTML, but you forgot to tell the form which object it belongs to.
**The Fix:** Make sure your `<form>` tag has `th:object="${employee}"` inside it.

### ❌ Error 8: "An Errors/BindingResult argument is expected immediately after the model attribute"
**The Cause:** You put the `Model` parameter between `@Valid` and `BindingResult` in your Controller.
**The Fix:** The order MUST be: 
`(@Valid @ModelAttribute("employee") Employee emp, BindingResult result, Model model)`

### ❌ Error 9: The form submits, but all data in the database is NULL
**The Cause:** You forgot to write Setters in your `Employee.java` class. Thymeleaf doesn't know how to push the form data into the object.
**The Fix:** Add `setName()`, `setEmail()`, `setSalary()`, etc. to your Entity.

### ❌ Error 10: I click Edit, make changes, and click Save... but it creates a NEW employee instead!
**The Cause:** You forgot to set the ID before saving. If Spring Data JPA sees an object with `id = 0`, it assumes it's a new person and runs `INSERT`.
**The Fix:** In your `@PostMapping("/employees/edit/{id}")`, make sure you write `employee.setId(id);` before calling `repo.save(employee)`.

---
*If your error is not on this list, read the stack trace (the red text) in your console from the TOP down. Look for the first sentence that actually makes sense in English. That is usually your clue!*
