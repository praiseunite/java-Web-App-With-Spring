// ============================================================
// SNIPPET 02: Controller with Validation — @Valid + BindingResult
// ============================================================
// The Controller is where validation is TRIGGERED and HANDLED.
// This file shows every variation you'll encounter.
//
// THE GOLDEN RULE: @Valid object, BindingResult — ALWAYS a pair.
//                  BindingResult MUST come right after @Valid.
// ============================================================

package com.aptech.springintro.controller;

import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;


// ──────────────────────────────────────────────────────────
// EXAMPLE 1: The minimal validation pattern
// ──────────────────────────────────────────────────────────
@Controller
public class StudentController {

    @GetMapping("/students/add")
    public String showForm(Model model) {
        // CRITICAL: Add an EMPTY Student to the model.
        // Thymeleaf's th:object="${student}" needs this object to exist.
        // Without it: Thymeleaf throws "Neither BindingResult nor plain target object for bean name 'student'"
        model.addAttribute("student", new Student());
        return "add-student";
    }

    @PostMapping("/students/add")
    public String processForm(
            @Valid @ModelAttribute("student") Student student,
            //↑        ↑ key name must match model.addAttribute("student", ...)
            BindingResult result) {
            //↑ MUST be immediately after @Valid parameter

        if (result.hasErrors()) {
            // Validation failed → go back to form
            // The 'student' object (with user's input) is automatically
            // available in the model under "student"
            return "add-student";
        }

        // Validation passed → save and redirect
        System.out.println("Valid student: " + student.getName());
        return "redirect:/students";
    }
}


// ──────────────────────────────────────────────────────────
// EXAMPLE 2: Common mistakes — DO NOT DO THESE
// ──────────────────────────────────────────────────────────
@Controller
public class StudentController {

    // ❌ MISTAKE 1: BindingResult is NOT right after @Valid
    @PostMapping("/wrong1")
    public String wrong1(@Valid Student student, Model model, BindingResult result) {
        // Spring cannot match BindingResult to @Valid Student
        // because Model is between them.
        // This WILL throw an exception when you submit the form.
        return "view";
    }

    // ❌ MISTAKE 2: No @ModelAttribute — result is a different object
    @PostMapping("/wrong2")
    public String wrong2(@Valid Student student, BindingResult result, Model model) {
        // This works but: when validation fails and you return "add-student",
        // the "student" in the model won't be the same object.
        // The form won't be pre-filled with the user's input.
        model.addAttribute("student", new Student()); // creates a FRESH empty one
        return "add-student"; // user loses their typed data
    }

    // ✅ CORRECT: @Valid with @ModelAttribute, BindingResult immediately after
    @PostMapping("/correct")
    public String correct(
            @Valid @ModelAttribute("student") Student student,
            BindingResult result,
            Model model) {

        if (result.hasErrors()) {
            // The student object (with user's filled data) is automatically
            // in the model under key "student" because of @ModelAttribute
            return "add-student"; // user sees their input preserved
        }
        return "redirect:/students";
    }
}


// ──────────────────────────────────────────────────────────
// EXAMPLE 3: Working with BindingResult — useful methods
// ──────────────────────────────────────────────────────────
@PostMapping("/students/add")
public String processWithDetails(
        @Valid @ModelAttribute("student") Student student,
        BindingResult result,
        Model model) {

    if (result.hasErrors()) {

        // How many total errors?
        int errorCount = result.getErrorCount();
        System.out.println("Total errors: " + errorCount);

        // Get all errors as a list (useful for logging)
        result.getAllErrors().forEach(error -> {
            System.out.println("Error: " + error.getDefaultMessage());
        });

        // Check if a SPECIFIC field has errors
        if (result.hasFieldErrors("email")) {
            System.out.println("Email field has errors specifically");
        }

        // Get errors for a specific field
        result.getFieldErrors("name").forEach(e -> {
            System.out.println("Name error: " + e.getDefaultMessage());
        });

        // You can add extra custom messages to the model too
        model.addAttribute("errorSummary",
            "Please fix " + errorCount + " error(s) before submitting.");

        return "add-student";
    }

    return "redirect:/students";
}


// ──────────────────────────────────────────────────────────
// EXAMPLE 4: Full StudentController with validation + CRUD
// ──────────────────────────────────────────────────────────
@Controller
public class StudentController {

    private List<Student> students = new ArrayList<>(List.of(
        new Student(1, "Alice Johnson",  "Spring MVC",  "alice@school.com", "08011111111", "A", "APT-2024-0001"),
        new Student(2, "Bob Martins",    "Spring Boot", "bob@school.com",   "08022222222", "B", "APT-2024-0002")
    ));

    // ── READ: List all ──────────────────────────────────────
    @GetMapping("/students")
    public String list(Model model) {
        model.addAttribute("students",   students);
        model.addAttribute("totalCount", students.size());
        return "students";
    }

    // ── CREATE: Show form ───────────────────────────────────
    @GetMapping("/students/add")
    public String showAddForm(Model model) {
        model.addAttribute("student", new Student());
        return "add-student";
    }

    // ── CREATE: Process form ────────────────────────────────
    @PostMapping("/students/add")
    public String processAdd(
            @Valid @ModelAttribute("student") Student student,
            BindingResult result) {

        if (result.hasErrors()) return "add-student";

        student.setId(students.size() + 1);
        students.add(student);
        return "redirect:/students";
    }

    // ── UPDATE: Show pre-filled edit form ───────────────────
    @GetMapping("/students/edit/{id}")
    public String showEditForm(@PathVariable int id, Model model) {
        Student found = findById(id);
        if (found == null) return "redirect:/students";

        model.addAttribute("student", found);
        return "edit-student";
    }

    // ── UPDATE: Process edit ────────────────────────────────
    @PostMapping("/students/edit/{id}")
    public String processEdit(
            @PathVariable int id,
            @Valid @ModelAttribute("student") Student student,
            BindingResult result) {

        if (result.hasErrors()) return "edit-student";

        // Update the existing student in the list
        for (int i = 0; i < students.size(); i++) {
            if (students.get(i).getId() == id) {
                student.setId(id); // keep the original ID
                students.set(i, student);
                break;
            }
        }
        return "redirect:/students";
    }

    // ── Helper: find by ID ──────────────────────────────────
    private Student findById(int id) {
        return students.stream()
            .filter(s -> s.getId() == id)
            .findFirst()
            .orElse(null);
    }
}
