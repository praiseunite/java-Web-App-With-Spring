# 🛠️ Session 05 — Do It Yourself (DIY) Project
### *"The only way to learn how to ride a bicycle is to fall off a few times."*

---

> ⏱️ **Session Duration:** 2 Hours
> 🎯 **Session Goal:** Build a complete, end-to-end Spring Boot MVC application completely from scratch, without step-by-step code snippets.
> ⚠️ **Instructor Rule:** Instructors will not type code for you today. They will only help you debug if you get completely stuck.

---

## 🏢 The Project: "Employee Management Portal"

For the last four sessions, you have been building a Student Registration system. 
Today, a new client has hired you. **"Aptech Corp"** needs an internal portal to manage their employees.

They want a web application where the HR department can:
1. View a list of all current employees.
2. Add new employees.
3. Edit existing employees' details.
4. Delete employees who have left the company.

*(Does this sound familiar? Yes! It is the exact same CRUD pattern you learned, just applied to a new business scenario!)*

---

## 📏 The Requirements (What You Must Build)

### 1. The Database (`aptech_corp_db`)
- Create a new MySQL database named `aptech_corp_db`.
- Let Spring Boot (Hibernate) generate the tables automatically.

### 2. The Entity (`Employee.java`)
Your `Employee` model must have the following fields and validation rules:

| Field | Data Type | Validation Rule |
|---|---|---|
| `id` | `int` | Primary Key, Auto-Increment |
| `fullName` | `String` | Cannot be blank. Min 3, Max 100 characters. |
| `email` | `String` | Must be a valid email format. Cannot be blank. |
| `department` | `String` | Cannot be blank. (e.g., HR, IT, Finance) |
| `salary` | `double` | Must be greater than 0. Cannot be blank. |
| `joinDate` | `String` | Cannot be blank. (Format: YYYY-MM-DD) |

### 3. The Views (Thymeleaf Templates)
You must create **three** HTML pages:
1. `employees.html`: A table displaying all employees. Must include "Edit" and "Delete" buttons for each row.
2. `add-employee.html`: A form to add a new employee. Must display validation errors in red text if the user makes a mistake.
3. `edit-employee.html`: A form pre-filled with the employee's current data so HR can update it.

### 4. The Architecture (Strict MVC)
Your project MUST follow the professional folder structure:
```
com.aptech.employeedir
├── model/
│   └── Employee.java
├── repository/
│   └── EmployeeRepository.java
├── controller/
│   └── EmployeeController.java
└── EmployeeDirApplication.java
```

---

## 🗺️ The Architecture Map

Keep this diagram in mind as you build. It shows how all your files will connect together.

![DIY Project Architecture](./Assets/diy_project_architecture.png)

---

## 🧠 Pro-Tips for Success

1. **Start from start.spring.io:** Don't copy-paste the old project. Create a brand new project. You need muscle memory.
2. **Take it one step at a time:** Don't write the whole application and then press "Run" for the first time.
   - Step 1: Create the project and make a basic "Hello World" controller work.
   - Step 2: Connect to the database and get the Entity working.
   - Step 3: Build the "List Employees" page.
   - Step 4: Build the "Add Employee" form.
3. **Use the Cheatsheets:** You are absolutely allowed to look at your code from Sessions 1-4. Real programmers look at old code all the time!

---

> 👉 **Next Step:** Open [02_Milestone_Tasks.md](./02_Milestone_Tasks.md) to see your checklist for today.
