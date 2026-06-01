# ✏️ Session 07 — In-Class Task
### *"Lock the doors, then check who has the keys."*

---

> ⏱️ **Estimated Time:** 50 minutes
> 🎯 **Goal:** Add Spring Security to your Student Portal project from Sessions 1–4. By the end, your app will have a real login page, three user accounts with different roles, and locked-down URLs where Alice (STUDENT) cannot delete records but admin can.
> 📌 **Rule:** We add security to your EXISTING `spring-intro` project — not a new one.

---

## ✅ Pre-Check
- [ ] My `spring-intro` project from Session 4 is open in IntelliJ.
- [ ] XAMPP is running. My app starts without errors.
- [ ] I can see students in the database.

---

## 🔧 Step 1: Add the Dependencies (3 mins)

Open `pom.xml` and add both of these:

```xml
<!-- Spring Security — the main security framework -->
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-security</artifactId>
</dependency>

<!-- Thymeleaf Security Extras — for sec:authorize in HTML templates -->
<dependency>
    <groupId>org.thymeleaf.extras</groupId>
    <artifactId>thymeleaf-extras-springsecurity6</artifactId>
</dependency>
```

Click the Maven reload button. Wait for it to finish.

---

## 🧪 Step 2: See the Automatic Protection (2 mins)

Without writing a single line of code, run your app.

1. Go to `http://localhost:8080/students` in your browser.
2. **You should be redirected to a login page.** Spring Security auto-generated it.
3. Look at the IntelliJ console. Find the line starting with:
   `Using generated security password: ...`
4. Copy that password. Log in with username `user` and that password.
5. You can access the app! But we need our OWN users. Let's configure that.

---

## 👤 Step 3: Create the Security Configuration Class (10 mins)

1. Right-click `com.aptech.springintro` in the Project panel.
2. Select **New → Package**. Name it: `config`
3. Right-click the new `config` package → **New → Java Class**. Name it: `SecurityConfig`.
4. Write this code exactly:

```java
package com.aptech.springintro.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;

@Configuration
@EnableMethodSecurity
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public UserDetailsService userDetailsService() {

        var alice = User.builder()
                .username("alice")
                .password(passwordEncoder().encode("alice123"))
                .roles("STUDENT")
                .build();

        var bob = User.builder()
                .username("bob")
                .password(passwordEncoder().encode("bob456"))
                .roles("INSTRUCTOR")
                .build();

        var admin = User.builder()
                .username("admin")
                .password(passwordEncoder().encode("admin789"))
                .roles("ADMIN")
                .build();

        return new InMemoryUserDetailsManager(alice, bob, admin);
    }
}
```

---

## 🔒 Step 4: Define the URL Access Rules (10 mins)

Still inside `SecurityConfig.java`, add this second `@Bean` method BELOW the `userDetailsService()` method:

```java
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;

@Bean
public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
    http
        .authorizeHttpRequests(auth -> auth
            .requestMatchers("/login", "/css/**").permitAll()
            .requestMatchers("/students").authenticated()
            .requestMatchers("/students/add").hasAnyRole("INSTRUCTOR", "ADMIN")
            .requestMatchers("/students/edit/**").hasAnyRole("INSTRUCTOR", "ADMIN")
            .requestMatchers("/students/delete/**").hasRole("ADMIN")
            .anyRequest().authenticated()
        )
        .formLogin(form -> form
            .loginPage("/login")
            .loginProcessingUrl("/login")
            .defaultSuccessUrl("/students", true)
            .failureUrl("/login?error=true")
            .permitAll()
        )
        .logout(logout -> logout
            .logoutUrl("/logout")
            .logoutSuccessUrl("/login?logout=true")
            .invalidateHttpSession(true)
            .deleteCookies("JSESSIONID")
            .permitAll()
        );

    return http.build();
}
```

---

## 🖥️ Step 5: Create the Custom Login Page (10 mins)

1. Go to `src/main/resources/templates/`.
2. Create a new file: `login.html`.
3. Write this HTML:

```html
<!DOCTYPE html>
<html xmlns:th="http://www.thymeleaf.org">
<head>
    <meta charset="UTF-8">
    <title>Login — Aptech Portal</title>
    <style>
        body { font-family: Arial, sans-serif; display: flex; justify-content: center;
               align-items: center; min-height: 100vh; margin: 0; background: #f0f4f8; }
        .card { background: white; padding: 40px; border-radius: 12px;
                box-shadow: 0 4px 20px rgba(0,0,0,0.1); width: 360px; }
        h2 { text-align: center; color: #2c3e50; margin-bottom: 24px; }
        .form-group { margin-bottom: 16px; }
        label { display: block; font-weight: bold; margin-bottom: 6px; color: #4a5568; }
        input { width: 100%; padding: 10px; border: 1.5px solid #cbd5e0;
                border-radius: 8px; font-size: 15px; box-sizing: border-box; }
        button { width: 100%; padding: 12px; background: #3182ce; color: white;
                 border: none; border-radius: 8px; font-size: 16px; cursor: pointer; margin-top: 8px;}
        button:hover { background: #2b6cb0; }
        .alert-error { background: #fff5f5; border: 1px solid #fc8181; padding: 10px 14px;
                       border-radius: 6px; color: #c53030; margin-bottom: 16px; }
        .alert-success { background: #f0fff4; border: 1px solid #68d391; padding: 10px 14px;
                         border-radius: 6px; color: #276749; margin-bottom: 16px; }
        .hint { margin-top: 20px; font-size: 12px; color: #718096; border-top: 1px solid #e2e8f0; padding-top: 12px; }
    </style>
</head>
<body>
<div class="card">
    <h2>🔐 Aptech Student Portal</h2>

    <div class="alert-error" th:if="${param.error}">
        ❌ Incorrect username or password.
    </div>
    <div class="alert-success" th:if="${param.logout}">
        ✅ You have been logged out.
    </div>

    <form method="post" th:action="@{/login}">
        <div class="form-group">
            <label for="username">Username</label>
            <input type="text" id="username" name="username" placeholder="Enter username" required autofocus>
        </div>
        <div class="form-group">
            <label for="password">Password</label>
            <input type="password" id="password" name="password" placeholder="Enter password" required>
        </div>
        <button type="submit">Login →</button>
    </form>

    <div class="hint">
        <strong>Test accounts:</strong><br>
        alice / alice123 (Student)<br>
        bob / bob456 (Instructor)<br>
        admin / admin789 (Admin)
    </div>
</div>
</body>
</html>
```

---

## 🔗 Step 6: Add a Login Controller Method (3 mins)

Your Spring Security handles the login POST automatically, but you need a `@GetMapping` to show the login page. Add this to your `StudentController.java`:

```java
@GetMapping("/login")
public String loginPage() {
    return "login"; // returns login.html
}
```

---

## 🎭 Step 7: Show Role-Based Buttons in students.html (10 mins)

Open `students.html`. Add the `sec:` namespace and update the action buttons so they only show to the right roles:

**Update the `<html>` tag at the top:**
```html
<html xmlns:th="http://www.thymeleaf.org"
      xmlns:sec="http://www.thymeleaf.org/extras/spring-security">
```

**Add a welcome bar (in the `<body>`):**
```html
<div style="display:flex; justify-content:space-between; align-items:center; padding:10px 20px; background:#2d3748; color:white;">
    <span>👋 Welcome, <strong sec:authentication="name"></strong>
        (<span sec:authentication="principal.authorities"></span>)
    </span>
    <form method="post" th:action="@{/logout}" style="margin:0;">
        <button type="submit" style="background:#e53e3e; color:white; border:none; padding:8px 16px; border-radius:6px; cursor:pointer;">
            🚪 Logout
        </button>
    </form>
</div>
```

**Update the "Add Student" button to only show for INSTRUCTOR and ADMIN:**
```html
<a th:href="@{/students/add}" sec:authorize="hasAnyRole('INSTRUCTOR', 'ADMIN')">
    ➕ Add New Student
</a>
```

**Update the Edit and Delete buttons in the table row:**
```html
<td>
    <a th:href="@{/students/edit/{id}(id=${student.id})}"
       sec:authorize="hasAnyRole('INSTRUCTOR', 'ADMIN')">✏️ Edit</a>

    <a th:href="@{/students/delete/{id}(id=${student.id})}"
       sec:authorize="hasRole('ADMIN')"
       onclick="return confirm('Are you sure?')">🗑️ Delete</a>
</td>
```

---

## 🧪 Step 8: The Role Test (5 mins)

Now test all three users:

| Test | User | Expected Result |
|---|---|---|
| Login as alice, go to `/students/delete/1` | alice / alice123 | ❌ 403 Forbidden |
| Login as alice, can she see "Delete" button? | alice / alice123 | Button is hidden |
| Login as bob, can he add students? | bob / bob456 | ✅ Add button visible |
| Login as bob, try `/students/delete/1` | bob / bob456 | ❌ 403 Forbidden |
| Login as admin, can he delete? | admin / admin789 | ✅ Delete button visible, works |

---

## 🤔 Reflection Questions

1. You try to access `/students/delete/1` as alice. The console shows nothing — no controller code ran. Why? (Hint: think about the Filter Chain)
2. In the login form, the CSRF token is handled automatically. Comment out `th:action="@{/login}"` and replace it with plain `action="/login"`. Try logging in. What error do you get and why?
3. Look at the `sec:authentication="principal.authorities"` in the welcome bar. What exactly is `principal`? What does it represent?

---

> ✅ Show your instructor: the browser logged in as alice with Delete buttons hidden, and the browser logged in as admin with Delete buttons visible.
>
> 👉 **Next:** [03_Assignment.md](./03_Assignment.md)
