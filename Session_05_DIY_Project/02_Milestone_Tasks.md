# 📋 Session 05 — Milestone Tasks
### *"Eat the elephant one bite at a time."*

---

Do not try to build everything at once. Use this checklist. 
**Do not move to the next milestone until the current one works.**

---

### 🚩 Milestone 1: Project Setup
- [ ] Go to `start.spring.io` and create a Maven project.
- [ ] Add the 4 required dependencies:
  1. Spring Web
  2. Thymeleaf
  3. Validation
  4. Spring Data JPA
- [ ] Open the project in IntelliJ.
- [ ] Open `pom.xml` and manually add the `mysql-connector-j` dependency. *(Hint: Look at Session 4 Code Snippets)*.

### 🚩 Milestone 2: Database Connection
- [ ] Open XAMPP and start MySQL.
- [ ] Open phpMyAdmin and create a database called `aptech_corp_db`.
- [ ] Open `application.properties` in IntelliJ.
- [ ] Write the 6 lines of configuration needed to connect to `aptech_corp_db` and turn on `hibernate.ddl-auto=update`.

### 🚩 Milestone 3: The Model & Repository
- [ ] Create the `com.aptech.employeedir.model` package.
- [ ] Create `Employee.java`.
- [ ] Add the JPA annotations (`@Entity`, `@Id`, `@GeneratedValue`).
- [ ] Add the Validation annotations (`@NotBlank`, `@Email`, etc.) to the 5 fields.
- [ ] Generate the empty Constructor, full Constructor, Getters, and Setters.
- [ ] Create the `com.aptech.employeedir.repository` package.
- [ ] Create the `EmployeeRepository` interface and extend `JpaRepository`.

### 🚩 Milestone 4: The Heartbeat Test
- [ ] Click the Green Play Button to start the application.
- [ ] Look at the console. Did you get a red error? If yes, fix it.
- [ ] Did you see `Hibernate: create table employee...`? If yes, congratulations! Your database is connected.

### 🚩 Milestone 5: The "List Employees" Feature (Read)
- [ ] Create the `com.aptech.employeedir.controller` package.
- [ ] Create `EmployeeController.java` with `@Controller`.
- [ ] Use `@Autowired` to bring in your `EmployeeRepository`.
- [ ] Create a `@GetMapping("/employees")` method that fetches all employees and adds them to the Model.
- [ ] Create `src/main/resources/templates/employees.html`.
- [ ] Write a Thymeleaf table (`th:each`) to loop through and display the employees.
- [ ] **Test it:** Open `http://localhost:8080/employees` in your browser. (The table will be empty, but it shouldn't crash!)

### 🚩 Milestone 6: The "Add Employee" Feature (Create)
- [ ] In the Controller, create a `@GetMapping("/employees/add")` method that adds an empty `new Employee()` to the model.
- [ ] Create `add-employee.html`. Build the `<form>` using `th:object` and `th:field`.
- [ ] Add `th:errors` spans next to every input field.
- [ ] In the Controller, create a `@PostMapping("/employees/add")` method. Remember to use `@Valid` and `BindingResult`.
- [ ] If there are errors, return the form. If no errors, `repo.save(employee)` and redirect to `/employees`.
- [ ] **Test it:** Try to submit a blank form. Do the red errors appear? Now submit a valid form. Does the employee appear in the table?

### 🚩 Milestone 7: Edit and Delete (Update & Delete)
- [ ] In `employees.html`, add Edit and Delete `<a>` tags to every row, passing the `employee.id`.
- [ ] Build the `@GetMapping` and `@PostMapping` for the Edit feature.
- [ ] Create `edit-employee.html`.
- [ ] Build the `@GetMapping` for the Delete feature (`repo.deleteById()`).
- [ ] **Test it:** Can you change an employee's salary? Can you delete an employee?

---

🎉 **IF ALL BOXES ARE CHECKED, YOU HAVE COMPLETED THE DIY PROJECT!** 🎉

> 👉 **Stuck? Getting red errors?** Open [03_Troubleshooting_Guide.md](./03_Troubleshooting_Guide.md) before asking for help.
