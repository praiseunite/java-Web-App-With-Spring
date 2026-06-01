// ============================================================
// SNIPPET 02: Your First Controller — Step by Step Build-Up
// ============================================================
// A Controller is the TRAFFIC POLICE of your application.
// It receives requests from the browser and decides what to do.
//
// IMPORTANT: Read this file from TOP to BOTTOM.
// Each block builds on the one above it.
// ============================================================

package com.aptech.springintro.controller;


// ──────────────────────────────────────────────
// VERSION 1: A plain Java class (does nothing special)
// ──────────────────────────────────────────────
public class HelloController {
    // Just an empty class. Spring has no idea this exists.
    // It is just a regular Java class at this point.
}


// ──────────────────────────────────────────────
// VERSION 2: Add @RestController — now Spring pays attention
// ──────────────────────────────────────────────
import org.springframework.web.bind.annotation.RestController;

@RestController   // ← This sticky note tells Spring: "I handle web requests"
public class HelloController {
    // Spring now knows this class exists, but it has no methods yet.
    // Visiting any URL will still give an error.
}


// ──────────────────────────────────────────────
// VERSION 3: Add a method with @GetMapping — now it works!
// ──────────────────────────────────────────────
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class HelloController {

    @GetMapping("/hello")    // ← When someone visits /hello, run this method
    public String sayHello() {
        return "Hello, World! 🌍";   // ← This text goes to the browser
    }
    
    // Test it: Open browser → http://localhost:8080/hello
    // Expected result: Hello, World! 🌍
}


// ──────────────────────────────────────────────
// VERSION 4: Add more endpoints (this is the final version)
// ──────────────────────────────────────────────
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class HelloController {

    @GetMapping("/hello")
    public String sayHello() {
        return "Hello, World! 🌍";
    }

    @GetMapping("/about")
    public String aboutMe() {
        return "I am learning Spring Framework 6.0 at Aptech!";
    }

    @GetMapping("/greet")
    public String greetUser() {
        return "Welcome, Future Developer! You are doing great! 🚀";
    }
    
    // Each @GetMapping maps to a DIFFERENT URL
    // /hello    → sayHello()
    // /about    → aboutMe()
    // /greet    → greetUser()
    // Spring handles the routing automatically!
}
