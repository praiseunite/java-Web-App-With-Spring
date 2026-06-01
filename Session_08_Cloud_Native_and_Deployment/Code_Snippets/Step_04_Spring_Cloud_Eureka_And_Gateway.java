// ============================================================
// SNIPPET 04: Spring Cloud — Eureka Server + Client Setup
// ============================================================
// This snippet shows how to build a proper microservices
// architecture using Eureka for service discovery.
//
// YOU DO NOT NEED THIS FOR THE BASIC RAILWAY DEPLOYMENT.
// This is for when you are ready to split your app into
// multiple independent microservices.
// ============================================================


// ════════════════════════════════════════════════════════════
// PART A: Eureka Server (A Dedicated Spring Boot App)
// ════════════════════════════════════════════════════════════
// Create a SEPARATE project at start.spring.io with:
// - Spring Cloud Discovery: Eureka Server
// - Spring Boot Actuator

// Main application class:
package com.aptech.eurekaserver;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.netflix.eureka.server.EnableEurekaServer;

@SpringBootApplication
@EnableEurekaServer  // ← This ONE annotation turns this app into a Eureka Server!
public class EurekaServerApplication {
    public static void main(String[] args) {
        SpringApplication.run(EurekaServerApplication.class, args);
    }
}

// application.properties for Eureka Server:
/*
server.port=8761
spring.application.name=eureka-server

# The Eureka Server doesn't register itself with itself
eureka.client.register-with-eureka=false
eureka.client.fetch-registry=false
*/

// When running: Go to http://localhost:8761
// You will see the Eureka Dashboard — a web page showing all registered services.


// ════════════════════════════════════════════════════════════
// PART B: Making Your Student Service a Eureka Client
// ════════════════════════════════════════════════════════════
// In your EXISTING spring-intro project, add to pom.xml:
// <dependency>
//     <groupId>org.springframework.cloud</groupId>
//     <artifactId>spring-cloud-starter-netflix-eureka-client</artifactId>
// </dependency>

// In application.properties of student-service:
/*
server.port=8081
spring.application.name=student-service  # ← This is the service's name in the registry

# Tell the client where to find the Eureka Server
eureka.client.service-url.defaultZone=http://localhost:8761/eureka/

# How often to send a heartbeat to Eureka (default: 30 seconds)
eureka.instance.lease-renewal-interval-in-seconds=30
*/

// Now when student-service starts, it automatically registers with Eureka!
// The Eureka Dashboard at localhost:8761 will show "STUDENT-SERVICE" in the list.
// No extra code needed — just the dependency + properties.


// ════════════════════════════════════════════════════════════
// PART C: Spring Cloud Gateway (API Gateway)
// ════════════════════════════════════════════════════════════
// Create ANOTHER separate Spring Boot project with:
// - Spring Cloud Gateway
// - Eureka Discovery Client

// application.properties for the API Gateway:
/*
server.port=8080
spring.application.name=api-gateway

# Connect to Eureka so Gateway knows where services are
eureka.client.service-url.defaultZone=http://localhost:8761/eureka/

# ROUTING RULES:
# Any request to /students/** → forward to student-service
spring.cloud.gateway.routes[0].id=student-route
spring.cloud.gateway.routes[0].uri=lb://student-service
#                                   ↑ lb: = load-balanced (Gateway asks Eureka for the address)
spring.cloud.gateway.routes[0].predicates[0]=Path=/students/**

# Any request to /courses/** → forward to course-service
spring.cloud.gateway.routes[1].id=course-route
spring.cloud.gateway.routes[1].uri=lb://course-service
spring.cloud.gateway.routes[1].predicates[0]=Path=/courses/**
*/

// Now the ENTIRE SYSTEM works like this:
// Client → localhost:8080/students  →  API Gateway
//                                  →  Asks Eureka: "Where is student-service?"
//                                  →  Eureka: "It's at localhost:8081"
//                                  →  API Gateway forwards request to localhost:8081/students
//                                  →  Student Service responds
//                                  →  API Gateway returns response to client
// The client only ever knows about port 8080. It never knows student-service exists!


// ════════════════════════════════════════════════════════════
// PART D: Spring Boot Actuator — Key Endpoints
// ════════════════════════════════════════════════════════════

/*
After adding spring-boot-starter-actuator to pom.xml
and configuring application.properties, these endpoints are available:

Endpoint                   | Description
─────────────────────────────────────────────────────────
GET /actuator/health        | Overall health status (UP/DOWN)
                           | {"status":"UP","components":{"db":{"status":"UP"}}}
                           |
GET /actuator/info          | Custom app info from application.properties
                           | {"app":{"name":"Aptech Portal","version":"1.0.0"}}
                           |
GET /actuator/metrics       | Available metrics list
                           |
GET /actuator/metrics/jvm.memory.used | JVM memory usage
                           |
GET /actuator/env           | All environment variables (CAREFUL! Expose only in dev)
                           |
GET /actuator/beans         | All Spring beans in your context
                           |
GET /actuator/mappings      | All @RequestMapping URLs in your controllers

SECURITY NOTE:
Only expose health and info in production. Others reveal internals.
In application.properties:
  management.endpoints.web.exposure.include=health,info
  management.endpoints.web.exposure.exclude=env,beans,metrics

CLOUD PLATFORM USAGE:
Railway checks /actuator/health every 30 seconds.
If it returns {"status":"DOWN"} → Railway automatically restarts your container.
This is one of the core pillars of cloud resilience.
*/


// ════════════════════════════════════════════════════════════
// PART E: 12-Factor App Quick Reference
// ════════════════════════════════════════════════════════════

/*
Factor 1:  Codebase       → One codebase (GitHub), many deployments (dev, staging, prod)
Factor 2:  Dependencies   → Explicit dependencies in pom.xml (no "install this on the server")
Factor 3:  Config         → ${ENV_VARIABLE} in application.properties ← WE DID THIS!
Factor 4:  Backing Services → Database, email, cache → all accessed via URL from config
Factor 5:  Build+Release+Run → Strict separation (Dockerfile handles this)
Factor 6:  Processes      → Stateless services → store state in DB ← WE DID THIS!
Factor 7:  Port Binding   → server.port=${PORT:8080} ← WE DID THIS!
Factor 8:  Concurrency    → Scale by running more instances (Railway auto-scaling)
Factor 9:  Disposability  → App starts fast, handles SIGTERM gracefully
Factor 10: Dev/Prod Parity → Use same DB type locally and in production
Factor 11: Logs           → Write to stdout/stderr, cloud aggregates them
Factor 12: Admin Processes → One-off tasks (DB migrations) in the same codebase
*/
