// ============================================================
// SNIPPET 01: The Bare Minimum Spring Boot Application
// ============================================================
// This is the file that Spring Initializr generates for you.
// It is the ENTRY POINT — the front door — of your entire application.
// 
// @SpringBootApplication does THREE things in one:
//   1. @Configuration      → "This file has settings/config"
//   2. @EnableAutoConfiguration → "Spring, auto-set things up for me"
//   3. @ComponentScan      → "Spring, scan this folder for my code"
//
// SpringApplication.run(...) → "Start the application!"
// ============================================================

package com.aptech.springintro;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class SpringIntroApplication {

    public static void main(String[] args) {
        SpringApplication.run(SpringIntroApplication.class, args);
    }

}

// When you run this:
// → Spring starts Tomcat (a web server) on port 8080
// → It scans your code for Controllers, Services, etc.
// → Your application is LIVE and waiting for requests
