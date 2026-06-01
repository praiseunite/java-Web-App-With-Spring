# 🗄️ Session 04 — Working with Spring Boot and Spring Data
### *"From memory that forgets, to a database that remembers forever."*

---

> ⏱️ **Session Duration:** 2 Hours
> 📖 **Book Reference:** Spring and Spring Boot with Jakarta EE Web Applications — Session 3
> 🔗 **Builds On:** Session 01, 02, and 03 (MVC, Thymeleaf, Validation)
> 🎯 **Session Goal:** Understand Spring Boot architecture, master JPA, and connect our application to a real MySQL database.

---

## 📍 Table of Contents
1. [The Big Problem: Where Did My Data Go?](#-part-1-the-big-problem-where-did-my-data-go-10-mins)
2. [What is Spring Boot? (And Its 4 Pillars)](#-part-2-what-is-spring-boot-and-its-4-pillars-15-mins)
3. [The JPA Architecture: Speaking to Databases](#-part-3-the-jpa-architecture-speaking-to-databases-20-mins)
4. [Step-by-Step: MySQL Setup & IDE Connection](#-part-4-step-by-step-mysql-setup--ide-connection-25-mins)
5. [Connecting Spring Boot to MySQL](#-part-5-connecting-spring-boot-to-mysql-30-mins)
6. [Session Summary](#-session-summary)

---

## 💥 PART 1: The Big Problem: Where Did My Data Go? (10 mins)

### 🎬 The Scenario
Over the last two sessions, we built a beautiful student registration form. It has validation. It works perfectly. 

But there is a massive flaw.

Every time you press the red "Stop" button in IntelliJ and press the green "Play" button to restart your app... **all your students disappear.**

### Why does this happen?
Because right now, we are storing students in a Java `List` inside the `StudentController`:

```java
private List<Student> students = new ArrayList<>();
```

This list lives in your computer's **RAM (Random Access Memory)**. 
- RAM is fast.
- But RAM is volatile (it forgets everything the moment the program stops).

### The Solution: A Database
We need to store our data on the **Hard Drive**, not in RAM. To do this properly, we use a **Database**. Specifically, a Relational Database called **MySQL**.

But how does Java (Spring Boot) talk to MySQL? Let's explore the tools that make this happen.

---

## 🚀 PART 2: What is Spring Boot? (And Its 4 Pillars) (15 mins)

Before we connect to the database, we need to understand the vehicle we are driving: **Spring Boot**.

### Purpose of Spring Boot
Spring Framework is incredibly powerful, but historically it required hundreds of lines of XML configuration just to start. 

**Spring Boot's purpose is to eliminate configuration.** It takes the Spring Framework and says: *"I will set everything up for you automatically using sensible defaults."*

### The 4 Components (Pillars) of Spring Boot Architecture

![Spring Boot Architecture](./Assets/spring_boot_architecture.png)

#### 1. Spring Boot Starters (The Ingredients)
A Starter is a massive bundle of dependencies wrapped into one simple line in your `pom.xml`.
- Want to build a web app? Add `spring-boot-starter-web`. (It secretly downloads Tomcat, Spring MVC, Jackson, etc.)
- Want to talk to a database? Add `spring-boot-starter-data-jpa`. (It secretly downloads Hibernate, Spring Data, HikariCP, etc.)

#### 2. Auto-Configuration (The Magic)
This is the heart of Spring Boot. When the app starts, Auto-Configuration looks at your `pom.xml`. 
- "Oh, I see `spring-boot-starter-data-jpa` in the pom.xml, AND I see MySQL properties in `application.properties`."
- "I will automatically create a database connection pool, an EntityManager, and a TransactionManager for you."
*(You write zero code for this to happen!)*

#### 3. Spring Boot Actuator (The Doctor)
A set of tools for **production environments**. By adding the Actuator dependency, you get special URLs (like `/actuator/health`) that tell you if your application is healthy, how much memory it's using, and if the database is connected.

#### 4. Spring Boot CLI (The Script Runner)
A command-line tool that lets you run Groovy scripts very quickly. (We won't use this much in modern Java development, but it's part of the official architecture).

---

## 🏛️ PART 3: The JPA Architecture: Speaking to Databases (20 mins)

Here is a fundamental truth in programming:
**Java speaks Objects. Databases speak SQL (Tables & Rows).**

How do we get a Java `Student` object into a MySQL `students` table?

![JPA Architecture](./Assets/jpa_architecture.png)

### What is JPA?
**JPA (Jakarta Persistence API)** is the standard rulebook for mapping Java Objects to Database Tables. 
- **ORM (Object-Relational Mapping):** The technique of converting Java objects into database records (and vice versa) without writing raw SQL `INSERT` or `SELECT` statements.
- **Hibernate:** The most popular *implementation* of JPA. JPA is the rulebook; Hibernate is the engine that actually does the work.

### Key Components of JPA Architecture

1. **Entity (`@Entity`):** 
   A plain Java class that represents a table in the database. Every object of this class represents one row.
   
2. **EntityManager:** 
   The manager that handles the Entities. It knows how to save them to the database, find them, and delete them.
   
3. **Persistence Unit:** 
   The configuration that tells the EntityManager which database to connect to (URL, username, password). In Spring Boot, this is handled automatically via `application.properties`.

4. **Spring Data JPA (`JpaRepository`):**
   Spring's amazing wrapper around the EntityManager. Instead of writing complex queries, you just create an Interface, and Spring generates the queries for you!

---

## 🛠️ PART 4: Step-by-Step: MySQL Setup & IDE Connection (25 mins)

Let's get our database running and connect to it so we can see our data.

### Step 4.1: Start MySQL Server (Using XAMPP)
*(If you have standalone MySQL installed, just ensure the service is running. We will use XAMPP for this example).*

1. Open the **XAMPP Control Panel**.
2. Find the row labeled **MySQL**.
3. Click the **Start** button next to it.
4. Wait for the background color to turn green. It should say Port `3306`.

### Step 4.2: Create the Database (Using phpMyAdmin)
1. Open your web browser.
2. Navigate to: `http://localhost/phpmyadmin`
3. Look at the left sidebar. Click on **New**.
4. In the "Database name" field, type exactly: `aptech_db`
5. Click the **Create** button.
*(Your database is now created, but it has no tables. Spring Boot will create the tables for us!)*

### Step 4.3: Connect IntelliJ IDEA to MySQL (The Professional Way)
Instead of switching between IntelliJ and phpMyAdmin, we can view our database directly inside our IDE!

1. Open your project in **IntelliJ IDEA**.
2. Look at the extreme right edge of the IntelliJ window. Find the tab labeled **Database** (it has a little cylinder icon). Click it.
3. Click the **+** (Plus) button at the top left of the Database panel.
4. Navigate to **Data Source** → **MySQL**.
5. A connection window appears. Fill it out:
   - **User:** `root`
   - **Password:** *(leave completely blank if using XAMPP default)*
   - **Database:** `aptech_db`
6. Look at the bottom left of this window. If you see a warning saying **"Missing driver files"**, click the **Download** link next to it. (IntelliJ needs to download the connector).
7. Click the **Test Connection** button at the bottom.
8. If it says "Succeeded" with a green checkmark, click **OK**.

You will now see `aptech_db` in your side panel. You can double-click tables to view data right inside your code editor!

---

## 🔗 PART 5: Connecting Spring Boot to MySQL (30 mins)

Now we connect our Java code to the MySQL server. 

![MySQL Connection Flow](./Assets/mysql_connection_flow.png)

### Step 5.1: Add Dependencies
Open `pom.xml` and add these two dependencies:

```xml
<!-- 1. Spring Data JPA (The ORM framework) -->
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-data-jpa</artifactId>
</dependency>

<!-- 2. MySQL JDBC Driver (The Translator) -->
<dependency>
    <groupId>com.mysql</groupId>
    <artifactId>mysql-connector-j</artifactId>
    <scope>runtime</scope>
</dependency>
```
*Don't forget to reload Maven!*

### Step 5.2: Configure application.properties
Navigate to `src/main/resources/application.properties` and add the connection details:

```properties
# Tell Spring where the database is
spring.datasource.url=jdbc:mysql://localhost:3306/aptech_db
spring.datasource.username=root
spring.datasource.password=
spring.datasource.driver-class-name=com.mysql.cj.jdbc.Driver

# Tell Hibernate (JPA) to automatically create tables based on our Java classes
spring.jpa.hibernate.ddl-auto=update

# Show the SQL queries in the console so we can learn what's happening
spring.jpa.show-sql=true
```

### Step 5.3: Convert the Student Class to an Entity
Open `Student.java` and add JPA annotations:

```java
import jakarta.persistence.*;
// (Keep your existing validation annotations too)

@Entity
@Table(name = "students")
public class Student {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;
    
    // ... rest of your fields ...
```

- `@Entity` tells JPA: "This class should be a database table."
- `@Table(name = "students")` tells JPA: "Name the table 'students'."
- `@Id` tells JPA: "This is the Primary Key."
- `@GeneratedValue(strategy = GenerationType.IDENTITY)` tells JPA: "Let MySQL auto-increment this ID automatically. Don't make me generate IDs manually."

### Step 5.4: Create the Repository Interface
We need a way to talk to the `students` table. Spring Data JPA makes this incredibly easy.

Create a new Java Interface called `StudentRepository`:

```java
package com.aptech.springintro;

import org.springframework.data.jpa.repository.JpaRepository;

public interface StudentRepository extends JpaRepository<Student, Integer> {
    // Leave this completely empty!
}
```
*Wait, empty?* Yes! By extending `JpaRepository`, Spring automatically creates implementations for `save()`, `findAll()`, `findById()`, and `deleteById()`. It generates all the SQL for you.

---

## 📝 SESSION SUMMARY

### What We Covered

| Topic | Key Takeaway |
|---|---|
| **Spring Boot Architecture** | Built on 4 pillars: Starters, Auto-Configuration, Actuator, and CLI. |
| **Why Spring Boot?** | To eliminate complex XML configuration and provide sensible defaults. |
| **JPA / Hibernate** | Object-Relational Mapping (ORM). It translates Java Objects into SQL queries automatically. |
| **Entity** | A Java class annotated with `@Entity` that represents a database table. |
| **Primary Key** | Annotated with `@Id`. Uniquely identifies a record. |
| **JDBC Driver** | The software connector (`mysql-connector-j`) that allows Java to physically speak to MySQL. |
| **application.properties** | The file where we define our database URL, username, and password. |
| **JpaRepository** | An interface that gives us free CRUD operations without writing any SQL. |

---

### ❓ Check Your Understanding

1. What happens to data stored in a Java `List` when the server restarts?
2. Name the four pillars of Spring Boot architecture. What does Auto-Configuration do?
3. What is the difference between JPA and Hibernate?
4. What two dependencies must be added to connect Spring Boot to MySQL?
5. What does `spring.jpa.hibernate.ddl-auto=update` do?
6. In `JpaRepository<Student, Integer>`, what does the `Integer` represent?

---

> 👉 **Next Step:** [02_In_Class_Task.md](./02_In_Class_Task.md)
