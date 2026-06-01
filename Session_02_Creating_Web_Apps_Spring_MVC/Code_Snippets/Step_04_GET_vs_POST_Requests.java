// ============================================================
// SNIPPET 04: GET vs POST — Side by Side Comparison
// ============================================================
// This snippet demonstrates both request types clearly.
// Read the Controller and HTML form together as pairs.
//
// The golden rule:
//   GET  = I want to READ something   (show me the form / list)
//   POST = I want to WRITE something  (process my form submission)
// ============================================================

package com.aptech.springintro;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;


// ══════════════════════════════════════════════════════════
// PART 1: HANDLING GET REQUESTS
// ══════════════════════════════════════════════════════════

@Controller
public class RequestDemoController {

    // ── Simple GET — no parameters ──────────────────────────
    @GetMapping("/home")
    public String home(Model model) {
        model.addAttribute("message", "Welcome to the Home Page!");
        return "home";
        // Triggered by: visiting http://localhost:8080/home
    }

    // ── GET with PathVariable — data IN the URL path ────────
    // URL pattern:  /students/1   or   /students/42
    // The {id} part changes — it's captured by @PathVariable
    @GetMapping("/students/{id}")
    public String getStudent(@PathVariable int id, Model model) {
        // 'id' is automatically populated from the URL
        // If URL is /students/5, then id = 5
        model.addAttribute("studentId", id);
        model.addAttribute("info", "Showing student #" + id);
        return "student-detail";
        // Triggered by: /students/1, /students/2, /students/99, etc.
    }

    // ── GET with RequestParam — data AFTER the ? in URL ─────
    // URL pattern:  /search?name=Alice
    //               /search?name=Bob&course=Spring
    @GetMapping("/search")
    public String search(
            @RequestParam(required = false) String name,
            //             ↑ required=false means URL works without this param
            @RequestParam(required = false, defaultValue = "All") String course,
            //                              ↑ if not provided, defaults to "All"
            Model model) {

        model.addAttribute("searchName",   name);
        model.addAttribute("searchCourse", course);
        model.addAttribute("results",
            "Searching for name='" + name + "' in course='" + course + "'");
        return "search-results";

        // /search?name=Alice          → name="Alice",  course="All"
        // /search?name=Bob&course=MVC → name="Bob",    course="MVC"
        // /search                     → name=null,     course="All"
    }
}


// ══════════════════════════════════════════════════════════
// PART 2: HANDLING POST REQUESTS
// ══════════════════════════════════════════════════════════

@Controller
public class RequestDemoController {

    // ── Show the form (GET) ──────────────────────────────────
    // The user visits this URL to SEE the empty form
    @GetMapping("/students/add")
    public String showForm() {
        return "add-student"; // renders templates/add-student.html
    }

    // ── Process the form (POST) ──────────────────────────────
    // When the user fills in the form and clicks Submit,
    // the browser sends a POST request here
    @PostMapping("/students/add")
    public String processForm(
            @RequestParam String name,
            //             ↑ matches <input name="name"> in the HTML form
            @RequestParam String course,
            //             ↑ matches <input name="course"> in the HTML form
            @RequestParam(defaultValue = "F") String grade,
            Model model) {

        // Do something with the submitted data
        System.out.println("New student submitted: " + name);
        model.addAttribute("submittedName",   name);
        model.addAttribute("submittedCourse", course);
        model.addAttribute("submittedGrade",  grade);

        // ⭐ POST → Redirect → GET pattern
        // Instead of rendering a template, we REDIRECT.
        // This prevents the browser "Resubmit form?" popup on refresh.
        return "redirect:/students";
        //      ↑ Browser gets told: "Go do a GET request to /students"
    }
}


// ══════════════════════════════════════════════════════════
// THE MATCHING HTML FORM (for the POST example above)
// File: src/main/resources/templates/add-student.html
// ══════════════════════════════════════════════════════════

/*
<form action="/students/add" method="post">
<!--        ↑ WHERE to send   ↑ HOW to send (POST) -->

    <input type="text"  name="name"   placeholder="Student Name">
    <!--                     ↑ matches @RequestParam String name -->
    
    <input type="text"  name="course" placeholder="Course">
    <!--                     ↑ matches @RequestParam String course -->
    
    <select name="grade">
    <!--           ↑ matches @RequestParam String grade -->
        <option value="A">A</option>
        <option value="B">B</option>
        <option value="F">F</option>
    </select>
    
    <button type="submit">Submit</button>
</form>

KEY CONNECTION:
    HTML:       <input name="name">
    Controller: @RequestParam String name
    
    The VALUE of the 'name' attribute in HTML MUST EXACTLY MATCH
    the parameter name in @RequestParam. Case sensitive!
    
    "name"   ↔  String name    ✅ matches
    "Name"   ↔  String name    ❌ does NOT match (capital N)
    "course" ↔  String course  ✅ matches
*/


// ══════════════════════════════════════════════════════════
// HTTP STATUS CODES — What your controller returns
// ══════════════════════════════════════════════════════════

/*
Spring automatically sets the correct HTTP status code:

return "students";          → 200 OK (page found and rendered)
return "redirect:/students" → 302 Found (redirect to new URL)

// To manually set a status code on a method:
@GetMapping("/students/{id}")
@ResponseStatus(HttpStatus.NOT_FOUND) // returns 404
public String notFound() { return "error-page"; }

Common codes:
200 OK           - Everything worked
201 Created      - New resource created (POST was successful)
301 Moved        - Page permanently moved to new URL
302 Found        - Temporary redirect (what "redirect:" uses)
400 Bad Request  - Client sent invalid data
404 Not Found    - URL doesn't exist or record not found
500 Server Error - Your code threw an unhandled exception
*/
