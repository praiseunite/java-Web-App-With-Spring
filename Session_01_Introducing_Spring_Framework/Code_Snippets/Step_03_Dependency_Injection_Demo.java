// ============================================================
// SNIPPET 03: Dependency Injection — Understanding Beans
// ============================================================
// This snippet demonstrates the CORE concept of Spring:
// Instead of YOU creating objects, Spring creates them and 
// gives (injects) them to you automatically.
//
// Think of a Bean as: "An object that Spring manages for you"
// ============================================================

package com.aptech.springintro;

import org.springframework.stereotype.Service;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;


// ──────────────────────────────────────────────────────────
// STEP 1: Create a Service class
// A Service contains the LOGIC of your application.
// Think of it as a specialist you hire to do one specific job.
// ──────────────────────────────────────────────────────────
@Service   // ← Tells Spring: "Manage this class as a Bean"
public class GreetingService {

    // This method has ONE job: create a greeting message
    public String createGreeting(String name) {
        return "Hello, " + name + "! Welcome to Spring Framework! 🌱";
    }
}


// ──────────────────────────────────────────────────────────
// STEP 2: Use the Service in a Controller
// Notice we do NOT write: new GreetingService()
// We let Spring create it and INJECT it for us.
// ──────────────────────────────────────────────────────────
@RestController
public class GreetingController {

    // ❌ The OLD way (without Spring):
    // private GreetingService greetingService = new GreetingService();
    // Problem: Your Controller is now TIGHTLY coupled to GreetingService.
    // If GreetingService changes, you have to update this too. Very fragile.

    // ✅ The SPRING way (Dependency Injection):
    @Autowired   // ← "Spring, please find GreetingService and give it to me"
    private GreetingService greetingService;
    // Spring will automatically put a GreetingService object here.
    // You don't create it. Spring does. This is Dependency Injection!

    @GetMapping("/greet-spring")
    public String greetSpring() {
        // We USE the service but we didn't CREATE it. Spring did!
        return greetingService.createGreeting("Spring Student");
    }
}

// ──────────────────────────────────────────────────────────
// WHY IS THIS BETTER?
// 
// 1. FLEXIBILITY: Want to switch from GreetingService to 
//    FancyGreetingService? Change one line. Done.
//
// 2. TESTABILITY: In tests, you can give GreetingController a 
//    FAKE GreetingService without changing the controller code.
//
// 3. CLEANLINESS: Your Controller focuses on HTTP requests.
//    Your Service focuses on business logic. Clear separation.
// ──────────────────────────────────────────────────────────
