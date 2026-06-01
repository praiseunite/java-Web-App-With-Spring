// ============================================================
// SNIPPET 05: The Model — Three Ways to Pass Data to the View
// ============================================================
// This is the "tray" concept. The Model carries data from
// your Controller to your Thymeleaf template.
//
// Three approaches shown — all correct, different style.
// Know all three. Choose the one that fits your situation.
// ============================================================

package com.aptech.springintro.model;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.servlet.ModelAndView;

import java.util.List;
import java.util.Map;


// ══════════════════════════════════════════════════════════
// APPROACH 1: Model parameter (most common — use this first)
// ══════════════════════════════════════════════════════════
@Controller
public class ModelDemoController {

    @GetMapping("/demo1")
    public String usingModel(Model model) {
        //                   ↑
        // Spring injects 'model' automatically.
        // You just call addAttribute() to load data onto the "tray".

        // Simple string
        model.addAttribute("greeting", "Hello, Student!");
        // In Thymeleaf: <p th:text="${greeting}">Hello</p>

        // A number
        model.addAttribute("count", 42);
        // In Thymeleaf: <span th:text="${count}">0</span>

        // A list
        model.addAttribute("fruits", List.of("Apple", "Mango", "Banana"));
        // In Thymeleaf: <li th:each="fruit : ${fruits}" th:text="${fruit}"></li>

        // A Java object (e.g. a Student)
        model.addAttribute("topStudent", new Student(1, "Alice", "Spring MVC", "alice@school.com", "A"));
        // In Thymeleaf: <span th:text="${topStudent.name}">Name</span>

        return "demo";
    }
}


// ══════════════════════════════════════════════════════════
// APPROACH 2: ModelAndView (combines view name + model in one)
// ══════════════════════════════════════════════════════════
@Controller
public class ModelDemoController {

    @GetMapping("/demo2")
    public ModelAndView usingModelAndView() {
        // Create a ModelAndView object
        ModelAndView mav = new ModelAndView();

        // Set which template to render
        mav.setViewName("demo");
        // Equivalent to: return "demo" in approach 1

        // Add data (same as model.addAttribute)
        mav.addObject("greeting", "Hello from ModelAndView!");
        mav.addObject("count", 10);

        return mav;
        // Returns BOTH the view name AND the data in one object
        // Useful when you need to decide the view name dynamically
    }

    // Example of dynamic view decision:
    @GetMapping("/redirect-demo")
    public ModelAndView dynamicView(@RequestParam String type) {
        ModelAndView mav = new ModelAndView();

        if ("admin".equals(type)) {
            mav.setViewName("admin-dashboard");
            mav.addObject("role", "Administrator");
        } else {
            mav.setViewName("student-dashboard");
            mav.addObject("role", "Student");
        }

        return mav;
    }
}


// ══════════════════════════════════════════════════════════
// APPROACH 3: @ModelAttribute method (shares data across all methods)
// ══════════════════════════════════════════════════════════
@Controller
public class ModelDemoController {

    // This method runs BEFORE every other method in this controller
    // Anything added here is available in ALL templates without
    // manually adding it each time.
    @ModelAttribute
    public void globalAttributes(Model model) {
        model.addAttribute("appName",    "Aptech Spring Portal");
        model.addAttribute("appVersion", "2024.1");
        model.addAttribute("navLinks",   List.of("Home", "Students", "Courses"));
        // Now every template in this controller can use:
        // ${appName}, ${appVersion}, ${navLinks}
        // Without you adding them in every single @GetMapping method
    }

    @GetMapping("/students")
    public String students(Model model) {
        model.addAttribute("students", List.of(/* ... */));
        return "students";
        // Template can access: ${students} AND ${appName} AND ${navLinks}
    }

    @GetMapping("/courses")
    public String courses(Model model) {
        model.addAttribute("courses", List.of(/* ... */));
        return "courses";
        // Template can access: ${courses} AND ${appName} AND ${navLinks}
        // appName and navLinks are there automatically!
    }
}


// ══════════════════════════════════════════════════════════
// WHICH APPROACH SHOULD YOU USE?
//
//  Approach 1 (Model)        → 90% of the time. Simple, clean.
//  Approach 2 (ModelAndView) → When view name must be chosen
//                              based on conditions/logic.
//  Approach 3 (@ModelAttribute) → For data shared across ALL
//                              endpoints in a controller (nav
//                              links, site name, current user).
//
// Start with Approach 1. Use the others as you get more experienced.
// ══════════════════════════════════════════════════════════
