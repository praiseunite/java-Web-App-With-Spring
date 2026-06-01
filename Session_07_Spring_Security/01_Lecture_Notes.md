# 🔐 Session 07 — Spring Security: Authentication & Authorization
### *"An unlocked house is not a home — it is a disaster waiting to happen."*

---

> ⏱️ **Session Duration:** 2 Hours
> 📖 **Book Reference:** Spring and Spring Boot with Jakarta EE Web Applications — Session 5
> 🔗 **Builds On:** Sessions 01–04 (Spring MVC, Spring Boot, Spring Data, JPA)
> 🎯 **Session Goal:** Understand the difference between Authentication and Authorization, learn how Spring Security's Filter Chain protects your app, and lock down your Student Portal with login, logout, and role-based access.
> 💡 **Real-World Why:** Right now, anyone who discovers your app's URL can view, edit, or delete ALL student records without logging in. That is not a web application — that is a public dumping ground. Today we fix that permanently.

---

## 📍 Table of Contents
1. [The Problem: Our App is Wide Open](#-part-1-the-problem-our-app-is-wide-open-10-mins)
2. [Authentication vs Authorization — The Airport Analogy](#-part-2-authentication-vs-authorization-20-mins)
3. [How Spring Security Works — The Filter Chain](#-part-3-how-spring-security-works---the-filter-chain-20-mins)
4. [Adding Spring Security to Your App](#-part-4-adding-spring-security-to-your-app-15-mins)
5. [Configuring Users and Roles](#-part-5-configuring-users-and-roles-20-mins)
6. [Securing Web Resources (URL-Based Rules)](#-part-6-securing-web-resources-url-based-rules-20-mins)
7. [Securing API Endpoints (Method Security)](#-part-7-securing-api-endpoints-method-security-15-mins)
8. [Session Summary](#-session-summary)

---

## 🚨 PART 1: The Problem — Our App is Wide Open (10 mins)

### Try this right now:
Open your browser. Without logging in, go to:
```
http://localhost:8080/students/delete/1
```
What happens? **It deletes a student. Just like that.** No password asked. No login needed.

Now imagine your Student Portal is deployed to the internet. A bored teenager discovers the URL. Within minutes, they can:
- Delete every student record
- Add fake students
- Read every student's email and phone number

This is a **security catastrophe**. Every production web application MUST protect its resources.

Spring Security solves this problem completely. And the beautiful thing? You don't have to build any of it yourself. Spring handles 99% of it — you just write **configuration** to describe your rules.

---

## 🛂 PART 2: Authentication vs Authorization (20 mins)

These two words are used everywhere in security and they are constantly confused. Let's fix that right now.

![Authentication vs Authorization](./Assets/authn_vs_authz.png)

---

### 🔵 Authentication — "WHO ARE YOU?"

**Authentication** is the process of verifying that you are who you claim to be.

**The Analogy: The Airport Check-In Desk**

When you arrive at the airport, you walk up to the check-in desk and the officer asks:
*"May I see your passport or boarding pass, please?"*

You hand it over. They compare:
- The name on the passport → Does it match the booking?
- The passport photo → Does it match your face?
- The expiry date → Is it still valid?

If all checks pass: **"Identity confirmed. You may proceed."** This is Authentication.

In Spring Security:
- **Username** = Your passport number
- **Password** = Your fingerprint / photo
- **Session/Token** = The boarding pass they stamp and give back to you

```
Authentication Flow:
User → Enters username + password → Spring Security → Checks database → 
    ✅ Match → Create session, return to home page
    ❌ No match → "Invalid credentials. Try again."
```

---

### 🟢 Authorization — "WHAT CAN YOU DO?"

**Authorization** is the process of checking what a verified (authenticated) user is *allowed* to do.

**The Analogy: Inside the Airport**

You've already passed check-in (authenticated). Now you're inside the airport. But there are different zones:
- **Economy Lounge** — All passengers welcome ✅
- **Business Class Lounge** — Business ticket holders only ✅ / ❌
- **First Class VIP Lounge** — First class only. Security guard blocks everyone else ❌
- **Cockpit** — Only licensed pilots. Even the CEO can't enter. ❌

Your ticket (your **Role**) determines which zones you can access.

In Spring Security:
- **ROLE_STUDENT** → Can view the student list. Cannot add or delete.
- **ROLE_INSTRUCTOR** → Can view and add students. Cannot delete.
- **ROLE_ADMIN** → Can do everything.

```
Authorization Flow:
Authenticated user requests /students/delete/1
    → Spring Security checks: What ROLE does this user have?
    → ROLE_STUDENT → ❌ 403 Forbidden
    → ROLE_ADMIN   → ✅ Proceed to controller
```

---

### 📊 The Key Difference

| | Authentication | Authorization |
|---|---|---|
| **Question asked** | "Who are you?" | "What can you do?" |
| **Happens** | At login time | At every protected request |
| **Result of failure** | 401 Unauthorized | 403 Forbidden |
| **What it uses** | Username + Password | Roles + Permissions |
| **Spring class** | `AuthenticationManager` | `AccessDecisionManager` |

> 🔑 **Rule to remember:** Authentication ALWAYS happens BEFORE Authorization. You cannot check what someone is allowed to do if you don't know who they are yet.

---

## 🔗 PART 3: How Spring Security Works — The Filter Chain (20 mins)

### The Bouncer Analogy

Imagine a very exclusive club with multiple bouncers at the door, each with a different job:
1. **Bouncer 1** checks if you have a VIP wristband from before (session check)
2. **Bouncer 2** checks if you're trying to use the login door (login form handler)
3. **Bouncer 3** checks if you're using a special API key (Basic Auth for APIs)
4. **Bouncer 4** deals with any bouncer who made a mistake (exception handler)
5. **Bouncer 5** — the final one before the dance floor — checks if your membership level allows entry to this specific room

Every HTTP request to your Spring app passes through ALL these bouncers in order. This is the **Security Filter Chain**.

![Spring Security Filter Chain](./Assets/security_filter_chain.png)

---

### The Critical Insight: Spring Security is Just Servlet Filters

Before Spring Security touches your controller at all, every request passes through a chain of `javax.servlet.Filter` objects. These filters intercept the request, inspect it, and decide:
- ✅ **Allow it through** (user is authenticated and authorized)
- 🔄 **Redirect it** (user is not logged in → send to login page)
- ❌ **Block it** (user doesn't have the right role → 403 Forbidden)

The most important filters are:

| Filter | What It Does |
|---|---|
| `SecurityContextPersistenceFilter` | Restores the user's security info from their HTTP session |
| `UsernamePasswordAuthenticationFilter` | Handles the login form submission (POST to `/login`) |
| `BasicAuthenticationFilter` | Handles API requests with Basic Auth header (`Authorization: Basic ...`) |
| `ExceptionTranslationFilter` | Catches access denied exceptions and redirects to login page |
| `FilterSecurityInterceptor` | The final checkpoint — checks URL rules (`.requestMatchers(...)`) |

**The great news:** You don't configure any of these manually. You just write rules in your `SecurityConfig` class and Spring wires everything up for you.

---

## 📦 PART 4: Adding Spring Security to Your App (15 mins)

### Step 4.1: Add the Dependency

Open `pom.xml` and add ONE dependency:

```xml
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-security</artifactId>
</dependency>
```

Click the Maven reload button and wait.

### Step 4.2: See What Just Happened (Magic!)

Run your application. Open your browser. Go to `http://localhost:8080/students`.

What do you see? **A login page appeared!** You didn't write any login form. Spring Security generated it automatically.

Look at your IntelliJ console. You should see:
```
Using generated security password: a1b2c3d4-e5f6-7890-abcd-ef1234567890
```

This is a temporary password Spring generates for you. The default username is `user`.

Try logging in with:
- Username: `user`
- Password: (the long string from your console)

It works! Spring Security is now protecting your entire application with zero configuration from your side.

### Step 4.3: What Spring Boot Auto-Configures for Free

Just by adding that one dependency, Spring Boot automatically:
- ✅ Created a login page at `/login`
- ✅ Created a logout endpoint at `/logout`
- ✅ Locked every URL — you must be logged in to access anything
- ✅ Created a default user with a random password (printed in the console)
- ✅ Added CSRF protection to all forms
- ✅ Set up session management

Now we need to **customize** these defaults. That's where `SecurityConfig` comes in.

---

## 👥 PART 5: Configuring Users and Roles (20 mins)

We don't want random auto-generated passwords. We want real users with real roles.

### Step 5.1: Create the SecurityConfig Class

Create a new package `com.aptech.springintro.config` and inside it, create `SecurityConfig.java`:

```java
package com.aptech.springintro.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;

@Configuration  // ← Tells Spring: "This class contains configuration beans"
public class SecurityConfig {

    // ── STEP 1: Define a Password Encoder ───────────────────
    // NEVER store passwords as plain text in a database!
    // BCrypt is the industry standard. It adds a "salt" (random string)
    // to your password before hashing it, making it impossible to reverse.
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    // ── STEP 2: Define Your Users ───────────────────────────
    @Bean
    public UserDetailsService userDetailsService() {
        
        // Create three users in memory (In Session 8, we move these to the database)
        var alice = User.builder()
                .username("alice")
                .password(passwordEncoder().encode("student123")) // BCrypt hash
                .roles("STUDENT")  // Spring adds "ROLE_" prefix automatically
                .build();
        
        var bob = User.builder()
                .username("bob")
                .password(passwordEncoder().encode("instructor456"))
                .roles("INSTRUCTOR")
                .build();
        
        var admin = User.builder()
                .username("admin")
                .password(passwordEncoder().encode("admin789"))
                .roles("ADMIN")
                .build();
        
        return new InMemoryUserDetailsManager(alice, bob, admin);
        // InMemoryUserDetailsManager stores users in RAM
        // (Fine for learning — in production we use a database)
    }
}
```

---

### 💊 Why We NEVER Store Plain Text Passwords

Imagine your database gets hacked. If passwords are plain text:
```
alice → student123    ← Hacker can log in as Alice immediately
admin → admin789      ← Hacker has full admin access instantly
```

With BCrypt:
```
alice → $2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy  ← Useless to a hacker
```

BCrypt is a one-way function. It converts `student123` into that long string. **There is no way to convert the long string back to `student123`**. When Alice logs in, Spring BCrypt-encodes her input and *compares the hashes*, never the original passwords.

---

## 🔒 PART 6: Securing Web Resources — URL-Based Rules (20 mins)

Now we configure WHICH users can access WHICH URLs.

Add a new `@Bean` to `SecurityConfig.java`:

```java
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;

// Add this method to SecurityConfig class:
@Bean
public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
    http
        // ── URL ACCESS RULES ─────────────────────────────────
        .authorizeHttpRequests(auth -> auth
            // Public pages — anyone can see these (even without logging in)
            .requestMatchers("/", "/css/**", "/js/**", "/images/**").permitAll()
            
            // Students page — any logged-in user can view it
            .requestMatchers("/students").authenticated()
            
            // Add student — only INSTRUCTOR or ADMIN can do this
            .requestMatchers("/students/add").hasAnyRole("INSTRUCTOR", "ADMIN")
            
            // Edit and Delete — ADMIN only
            .requestMatchers("/students/edit/**").hasRole("ADMIN")
            .requestMatchers("/students/delete/**").hasRole("ADMIN")
            
            // Admin section — ADMIN only
            .requestMatchers("/admin/**").hasRole("ADMIN")
            
            // Everything else — must be logged in
            .anyRequest().authenticated()
        )
        
        // ── LOGIN CONFIGURATION ──────────────────────────────
        .formLogin(form -> form
            .loginPage("/login")           // Our custom login page (we'll create this)
            .loginProcessingUrl("/login")  // Spring handles the POST to /login automatically
            .defaultSuccessUrl("/students", true) // After login → go to /students
            .failureUrl("/login?error=true")      // After failed login → back to login with error
            .permitAll()  // The login page itself must be public!
        )
        
        // ── LOGOUT CONFIGURATION ─────────────────────────────
        .logout(logout -> logout
            .logoutUrl("/logout")                 // The URL to trigger logout
            .logoutSuccessUrl("/login?logout=true") // After logout → go back to login page
            .invalidateHttpSession(true)          // Destroy the session
            .deleteCookies("JSESSIONID")          // Remove the session cookie from browser
            .permitAll()
        );
    
    return http.build();
}
```

![Role-Based Access Control](./Assets/role_based_access.png)

---

### Understanding the Rules Syntax

```java
.requestMatchers("/students/delete/**").hasRole("ADMIN")
```

Break this down word by word:
- `.requestMatchers(...)` → "For requests matching this URL pattern..."
- `"/students/delete/**"` → "Any URL starting with /students/delete/ (the `**` matches anything after)"
- `.hasRole("ADMIN")` → "...the user MUST have ROLE_ADMIN. If not → 403 Forbidden."

| Rule Method | Meaning |
|---|---|
| `.permitAll()` | Anyone can access — logged in or not |
| `.authenticated()` | Must be logged in (any role) |
| `.hasRole("ADMIN")` | Must have exactly ROLE_ADMIN |
| `.hasAnyRole("A", "B")` | Must have ROLE_A or ROLE_B |
| `.denyAll()` | Nobody can access this URL ever |

---

### Create a Custom Login Page

Create `src/main/resources/templates/login.html`:

```html
<!DOCTYPE html>
<html xmlns:th="http://www.thymeleaf.org">
<head>
    <title>Login — Aptech Portal</title>
</head>
<body>
    <h1>🔐 Aptech Student Portal — Login</h1>
    
    <!-- Show error message if login failed -->
    <div th:if="${param.error}" style="color:red;">
        ❌ Incorrect username or password. Please try again.
    </div>
    
    <!-- Show success message after logout -->
    <div th:if="${param.logout}" style="color:green;">
        ✅ You have been logged out successfully.
    </div>
    
    <!-- The login form MUST post to /login -->
    <form method="post" th:action="@{/login}">
        <!-- CSRF token is required by Spring Security. Thymeleaf adds it automatically! -->
        <div>
            <label>Username:</label>
            <input type="text" name="username" required autofocus>
            <!-- name="username" MUST be exactly "username" — Spring Security expects this -->
        </div>
        <div>
            <label>Password:</label>
            <input type="password" name="password" required>
            <!-- name="password" MUST be exactly "password" — Spring Security expects this -->
        </div>
        <button type="submit">Login</button>
    </form>
</body>
</html>
```

---

### Show the Logged-In User in Your Templates

Add this to `students.html` (or any template) to show who is logged in:

```html
<!-- Add Thymeleaf Security dialect namespace at the top -->
<html xmlns:th="http://www.thymeleaf.org"
      xmlns:sec="http://www.thymeleaf.org/extras/spring-security">

<body>
    <!-- Show username of logged-in user -->
    <p>Welcome, <strong sec:authentication="name"></strong>!</p>
    
    <!-- Show a button ONLY to ADMINs -->
    <div sec:authorize="hasRole('ADMIN')">
        <a href="/students/add">➕ Add New Student</a>
    </div>
    
    <!-- Show delete button ONLY to ADMINs, hide from students -->
    <td>
        <a th:href="@{/students/edit/{id}(id=${student.id})}" 
           sec:authorize="hasAnyRole('INSTRUCTOR', 'ADMIN')">Edit</a>
        
        <a th:href="@{/students/delete/{id}(id=${student.id})}"
           sec:authorize="hasRole('ADMIN')"
           onclick="return confirm('Delete this student?')">Delete</a>
    </td>
    
    <!-- Logout link -->
    <form method="post" th:action="@{/logout}">
        <button type="submit">🚪 Logout</button>
    </form>
</body>
</html>
```

> 💡 To use `sec:authorize` in Thymeleaf, add this dependency to pom.xml:
> ```xml
> <dependency>
>     <groupId>org.thymeleaf.extras</groupId>
>     <artifactId>thymeleaf-extras-springsecurity6</artifactId>
> </dependency>
> ```

---

## 🛡️ PART 7: Securing API Endpoints — Method Security (15 mins)

URL-based rules are great for web pages. But what about individual controller methods? We can add **method-level security** using annotations directly on the method.

### Step 7.1: Enable Method Security

Add this annotation to `SecurityConfig.java` (or any `@Configuration` class):

```java
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;

@Configuration
@EnableMethodSecurity  // ← This unlocks @PreAuthorize, @PostAuthorize, @Secured
public class SecurityConfig {
    // ... rest of config ...
}
```

### Step 7.2: Annotate Controller Methods

Now you can protect individual methods:

```java
import org.springframework.security.access.prepost.PreAuthorize;

@Controller
public class StudentController {

    // Anyone logged in can view the list
    @GetMapping("/students")
    @PreAuthorize("isAuthenticated()")
    public String list(Model model) { ... }

    // Only ADMIN or INSTRUCTOR can add students
    @GetMapping("/students/add")
    @PreAuthorize("hasAnyRole('ADMIN', 'INSTRUCTOR')")
    public String showAddForm(Model model) { ... }

    // ONLY ADMIN can delete
    @GetMapping("/students/delete/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public String delete(@PathVariable int id) { ... }
}
```

### `@PreAuthorize` vs URL Rules — Which to Use?

| | URL Rules (in SecurityConfig) | Method Security (@PreAuthorize) |
|---|---|---|
| **Where defined** | One central `SecurityConfig` class | On each individual method |
| **Best for** | Broad URL patterns (`/admin/**`) | Fine-grained control per method |
| **Can access current user** | No | Yes (`#username == authentication.name`) |
| **Checked** | Before request reaches controller | When the specific method is called |
| **Recommended** | Always — as first line of defence | In addition to URL rules for extra precision |

> 🔐 **Best Practice:** Use BOTH. URL rules provide the outer perimeter. Method security provides the inner guard. Defense in depth.

---

## 📝 SESSION SUMMARY

### What We Covered

| Topic | Key Takeaway |
|---|---|
| **Authentication** | Verifying WHO the user is. Failed = 401. Uses username + password. |
| **Authorization** | Checking WHAT the user can do. Failed = 403. Uses Roles. |
| **Filter Chain** | Every HTTP request passes through multiple security filters before reaching your controller. |
| **BCrypt** | The standard password hashing algorithm. One-way — hashes cannot be reversed. |
| **`UserDetailsService`** | The interface Spring uses to load user information (from memory or database). |
| **`SecurityFilterChain`** | The bean where you define ALL your URL access rules, login, and logout. |
| **`.requestMatchers()`** | Defines which URLs the rule applies to. |
| **`.hasRole()`** | Restricts a URL to users with a specific role. |
| **`@PreAuthorize`** | Method-level security annotation — checks role before executing the method. |
| **`sec:authorize`** | Thymeleaf attribute — shows/hides HTML elements based on user role. |

---

### ❓ Check Your Understanding

1. A user is logged in but tries to access `/admin/reports`. Spring Security returns HTTP 403. Which process failed — Authentication or Authorization? Why?
2. You store passwords as plain text. Your database is hacked. What is the attacker able to do immediately?
3. What is the difference between `.authenticated()` and `.hasRole("STUDENT")` in a URL rule?
4. In the login form HTML, why must the password field use `name="password"` exactly?
5. You have `.requestMatchers("/admin/**").hasRole("ADMIN")` in your config. A user with ROLE_INSTRUCTOR tries to access `/admin/reports`. What HTTP status code do they receive?
6. What does `@EnableMethodSecurity` unlock? Why is it not enabled by default?

---

> 👉 **Next Step:** [02_In_Class_Task.md](./02_In_Class_Task.md)
