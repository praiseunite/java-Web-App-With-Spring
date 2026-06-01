// ============================================================
// SNIPPET 01: The Student Model Class
// ============================================================
// A Model class is a Java blueprint that represents real-world data.
// Think of it like a form template — it defines what fields
// a "Student" record will always have.
//
// WHY do we need this?
// When we fetch student data from a database (Session 4) or pass
// it around in our app, we need a structured container.
// A plain String can hold "Alice" but can't hold ALL of Alice's
// information together in one place. A Model class can.
//
// RULE: Keep Model classes simple — fields, constructor, getters.
//       No business logic here. That belongs in the Service layer.
// ============================================================

package com.aptech.springintro.model;

// ──────────────────────────────────────────────────────────
// VERSION 1: Bare minimum Student — just 3 fields
// ──────────────────────────────────────────────────────────
public class Student {

    // Fields — the pieces of data every Student has
    private int id;         // unique number to identify this student
    private String name;    // full name
    private String course;  // which course they're enrolled in

    // Constructor — how you CREATE a new Student object
    // Usage: new Student(1, "Alice", "Spring MVC")
    public Student(int id, String name, String course) {
        this.id = id;
        this.name = name;
        this.course = course;
    }

    // Getters — how you READ the data from outside the class
    // Thymeleaf uses these: ${student.id} calls getId() internally
    public int getId()       { return id; }
    public String getName()  { return name; }
    public String getCourse(){ return course; }
}


// ──────────────────────────────────────────────────────────
// VERSION 2: Expanded Student — 5 fields (for the assignment)
// ──────────────────────────────────────────────────────────
public class Student {

    private int id;
    private String name;
    private String course;
    private String email;   // ← NEW: student's email address
    private String grade;   // ← NEW: current grade (A/B/C/D/F)

    // Constructor updated to include all 5 fields
    public Student(int id, String name, String course,
                   String email, String grade) {
        this.id     = id;
        this.name   = name;
        this.course = course;
        this.email  = email;
        this.grade  = grade;
    }

    // Getters for all 5 fields
    public int getId()       { return id; }
    public String getName()  { return name; }
    public String getCourse(){ return course; }
    public String getEmail() { return email; }  // ← NEW getter
    public String getGrade() { return grade; }  // ← NEW getter
}


// ──────────────────────────────────────────────────────────
// IMPORTANT LESSON — Why getters matter for Thymeleaf:
//
// In your HTML template you write: th:text="${student.name}"
//
// Thymeleaf does NOT directly access the field 'name'.
// It looks for a method called getName() (the getter).
// If you forget to write a getter, Thymeleaf will crash with:
//   "Property 'name' not found on Student"
//
// Convention: for a field 'name', the getter is always getName()
//             for a field 'id',   the getter is always getId()
//             for a field 'email',the getter is always getEmail()
//
// This naming pattern is called "Java Beans convention".
// ──────────────────────────────────────────────────────────
