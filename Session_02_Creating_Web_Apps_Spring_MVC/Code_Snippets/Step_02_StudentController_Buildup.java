// ============================================================
// SNIPPET 02: The StudentController — Progressive Build-Up
// ============================================================
// This file shows the Controller evolving step by step.
// Each version adds one new concept. Study the differences.
//
// Remember:
//   @Controller   → returns a VIEW NAME (for web pages)
//   @RestController → returns DATA directly (for APIs)
// ============================================================

package com.aptech.springintro.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.ui.ModelAndView;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;


// ──────────────────────────────────────────────────────────
// VERSION 1: Simplest possible Controller
// — shows the students page with no data
// ──────────────────────────────────────────────────────────
@Controller
public class StudentController {

    @GetMapping("/students")
    public String showStudents() {
        // No Model used — just render the template
        // Template file: src/main/resources/templates/students.html
        return "students";
    }
}
// Visit: http://localhost:8080/students
// Problem: the template has NO data to display yet


// ──────────────────────────────────────────────────────────
// VERSION 2: Add Model — pass data to the template
// ──────────────────────────────────────────────────────────
@Controller
public class StudentController {

    @GetMapping("/students")
    public String showStudents(Model model) {
        //                     ↑
        // Spring automatically injects Model — you don't create it
        // Think of it as: the "tray" you load with dishes for the View

        // Put a title on the tray
        model.addAttribute("pageTitle", "Our Students");
        // In Thymeleaf: th:text="${pageTitle}" → "Our Students"

        // Put a list of names on the tray
        List<String> names = List.of("Alice", "Bob", "Charlie");
        model.addAttribute("names", names);
        // In Thymeleaf: th:each="name : ${names}" → loops 3 times

        return "students";
    }
}


// ──────────────────────────────────────────────────────────
// VERSION 3: Use real Student objects instead of plain Strings
// ──────────────────────────────────────────────────────────
@Controller
public class StudentController {

    @GetMapping("/students")
    public String showStudents(Model model) {

        // Create a list of proper Student objects (not just names)
        List<Student> students = new ArrayList<>();
        students.add(new Student(1, "Alice Johnson",  "Spring MVC"));
        students.add(new Student(2, "Bob Martins",    "Spring Boot"));
        students.add(new Student(3, "Charlie Okafor", "Spring Security"));

        model.addAttribute("students", students);
        model.addAttribute("pageTitle", "Our Students");
        model.addAttribute("totalCount", students.size()); // → 3

        return "students";
        // In Thymeleaf: ${student.name}, ${student.course}, etc.
    }
}


// ──────────────────────────────────────────────────────────
// VERSION 4: Add multiple endpoints — full controller
// ──────────────────────────────────────────────────────────
@Controller
public class StudentController {

    // Shared list — all methods in this controller can access it
    // (In Session 4, a real database replaces this list)
    private List<Student> students = new ArrayList<>(List.of(
        new Student(1, "Alice Johnson",  "Spring MVC",     "alice@school.com", "A"),
        new Student(2, "Bob Martins",    "Spring Boot",    "bob@school.com",   "B"),
        new Student(3, "Charlie Okafor", "Spring Security","charlie@school.com","A")
    ));

    // ── GET /students — show all students ───────────────────
    @GetMapping("/students")
    public String showStudents(Model model) {
        model.addAttribute("students", students);
        model.addAttribute("pageTitle", "Our Students");
        model.addAttribute("totalCount", students.size());
        return "students";
    }

    // ── GET /students/{id} — show ONE student ───────────────
    @GetMapping("/students/{id}")
    //                    ↑
    // {id} is a URL variable — it can be any number
    // /students/1 → id=1, /students/42 → id=42
    public String showStudentDetail(@PathVariable int id, Model model) {
        //                           ↑
        // @PathVariable: "take {id} from the URL and put it in this parameter"

        // Find the student with matching id
        Student found = students.stream()
            .filter(s -> s.getId() == id)
            .findFirst()
            .orElse(null); // null if not found

        if (found == null) {
            model.addAttribute("error", "No student found with ID: " + id);
            return "error-page";
        }

        model.addAttribute("student", found);
        return "student-detail";
    }

    // ── GET /students/add — show the empty add form ─────────
    @GetMapping("/students/add")
    public String showAddForm() {
        // No data needed — just render the empty form
        return "add-student";
    }

    // ── POST /students/add — process the submitted form ─────
    @PostMapping("/students/add")
    public String processAddStudent(
            @RequestParam String name,
            //             ↑ reads form field with name="name"
            @RequestParam String course,
            @RequestParam String email,
            @RequestParam String grade,
            Model model) {

        // Create a new Student with the next available ID
        int newId = students.size() + 1;
        Student newStudent = new Student(newId, name, course, email, grade);

        // Add to our list
        students.add(newStudent);

        // Show success message
        model.addAttribute("message",
            "✅ Student '" + name + "' enrolled successfully! ID assigned: " + newId);

        // POST → Redirect → GET pattern
        // Don't render a template after POST — redirect instead!
        return "redirect:/students";
        //      ↑ Tells browser: "Go make a fresh GET request to /students"
        //        This prevents the "Resubmit form?" warning on page refresh
    }
}


// ──────────────────────────────────────────────────────────
// KEY ANNOTATION SUMMARY:
//
//  @GetMapping("/url")      → handles GET requests to /url
//  @PostMapping("/url")     → handles POST requests to /url
//  @PathVariable int id     → reads {id} from the URL path
//  @RequestParam String x   → reads ?x=value from URL or form body
//  Model model              → the data tray passed to the View
//  return "viewName"        → renders templates/viewName.html
//  return "redirect:/url"   → tells browser to go to /url (GET)
// ──────────────────────────────────────────────────────────
