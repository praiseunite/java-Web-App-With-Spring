# 📚 Session 07 — Assignment
### *"Security is not a feature. It is a foundation."*

---

> ⏱️ **Estimated Time:** 1.5 – 2 hours
> 📅 **Due:** Before Session 08 begins
> 📤 **Submission:** Push to GitHub and share your repo link
> 🎯 **Goal:** Harden your Student Portal with deeper security, add a protected Admin Dashboard page, and research the next level of authentication (database-backed users).

---

## 📤 SUBMISSION
```bash
git add .
git commit -m "Session 07 Assignment: Spring Security with roles and admin dashboard"
git push
```

---

## 📋 PART A — Core Security Hardening

### Task A1: Add Method-Level Security with @PreAuthorize

As an extra layer of defence, add `@PreAuthorize` annotations directly on your controller methods (in addition to the URL rules in `SecurityConfig`).

Annotate each method:
- `list()` → `@PreAuthorize("isAuthenticated()")`
- `showAddForm()` and `processAdd()` → `@PreAuthorize("hasAnyRole('INSTRUCTOR', 'ADMIN')")`
- `showEditForm()` and `processEdit()` → `@PreAuthorize("hasAnyRole('INSTRUCTOR', 'ADMIN')")`
- `delete()` → `@PreAuthorize("hasRole('ADMIN')")`

**Test:** Log in as alice. Manually type `http://localhost:8080/students/add` in the address bar. Even without the button being visible, can you access the page? (The answer should be: **No — 403 Forbidden.** Both URL rules AND method security must block it.)

### Task A2: Build the Admin Dashboard Page

Create a page that only the admin can see:

1. Create `src/main/resources/templates/admin/dashboard.html`:
```html
<!DOCTYPE html>
<html xmlns:th="http://www.thymeleaf.org">
<head><title>Admin Dashboard</title></head>
<body>
    <h1>🛡️ Admin Dashboard</h1>
    <p>Total Students: <strong th:text="${totalStudents}"></strong></p>
    <p>Logged in as: <strong th:text="${currentUser}"></strong></p>
    <ul>
        <li><a href="/students">📋 Manage Students</a></li>
        <li><a href="/students/add">➕ Add Student</a></li>
    </ul>
    <form method="post" th:action="@{/logout}">
        <button type="submit">🚪 Logout</button>
    </form>
</body>
</html>
```

2. Add a controller method to serve this page:
```java
import java.security.Principal;

@GetMapping("/admin/dashboard")
@PreAuthorize("hasRole('ADMIN')")
public String adminDashboard(Model model, Principal principal) {
    // Principal is Spring's way of giving you the currently-logged-in user
    model.addAttribute("currentUser", principal.getName()); // Gets the username
    model.addAttribute("totalStudents", studentRepo.count());
    return "admin/dashboard";
}
```

3. Add a link to the dashboard in your navigation bar in `students.html` (visible only to ADMIN):
```html
<a th:href="@{/admin/dashboard}" sec:authorize="hasRole('ADMIN')">🛡️ Admin Panel</a>
```

**Test:** Log in as admin → Admin Panel link should appear → Click it → Dashboard shows total student count.
Log in as alice → Admin Panel link should NOT appear → Manually typing `/admin/dashboard` → 403 Forbidden.

### Task A3: Improve the Login Page

Enhance the login page with better UX:
1. Add a "Remember Me" checkbox so users don't have to log in every time they open the browser.
   - In the form: `<input type="checkbox" name="remember-me"> Remember Me`
   - In `SecurityConfig`: `.rememberMe(remember -> remember.key("aptechSecretKey"))`
2. After logging in, the page title in the browser tab should show "Welcome [username]".

---

## 🔭 PART B — Preview of Session 8 (Research & Think)

> **Session 8 covers: Storing Users in the Database — the professional way.**

Right now, our users are hardcoded in `InMemoryUserDetailsManager`. In a real application:
- New users must be able to **register themselves** (create their own account).
- User data must be stored in the **MySQL database**, not RAM.
- User records must have their own database table (`users` or `accounts`).

### Research Before Session 8:

1. Google: **"Spring Security custom UserDetailsService"**. What interface do you implement? What method must you override?
2. What is a `UserDetails` object? What information does it hold?
3. If you create a `User` entity with an `@Entity` annotation and a `UserRepository`, how would Spring Security use your repository to find a user by username during login?

### Think About This:

Right now, only the admin can add new users (by modifying the Java code). Describe in plain English how you would build a public **"Register"** form that:
1. Takes a new user's username, email, and password.
2. BCrypt-encodes the password.
3. Saves the new user to the `users` MySQL table.
4. Assigns them the default role `ROLE_STUDENT`.

Write this as a step-by-step description (you don't need to write the code yet — just describe the logic).

---

## 🏆 BONUS — Access the Current User Programmatically

In the controller, you sometimes need to know WHO is logged in (not just in Thymeleaf, but in your Java code). Spring gives you two ways:

```java
// Method 1: Using Principal (simplest)
@GetMapping("/my-profile")
public String myProfile(Principal principal, Model model) {
    String username = principal.getName(); // "alice", "bob", or "admin"
    model.addAttribute("username", username);
    return "profile";
}

// Method 2: Using SecurityContextHolder (works anywhere, even in a Service class)
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

Authentication auth = SecurityContextHolder.getContext().getAuthentication();
String username = auth.getName();
boolean isAdmin = auth.getAuthorities().stream()
    .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
```

**Build a "My Profile" page** using Method 1 that shows the logged-in user's username and their role (e.g., "You are logged in as: alice | Role: STUDENT").

---

*Session 07 Assignment | Building Java Web Applications with Spring Framework*
*© 2024 Aptech Limited*
