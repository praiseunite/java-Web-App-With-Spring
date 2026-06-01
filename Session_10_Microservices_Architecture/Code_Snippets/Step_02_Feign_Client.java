// ============================================================
// SNIPPET 02: Creating a Feign Client
// ============================================================
// This code belongs in the COURSE-SERVICE.
// It acts as a proxy/stub. When you call these methods,
// Spring translates them into actual HTTP requests across the network.
// ============================================================

package com.aptech.courseservice.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

// 1. The DTO (Data Transfer Object)
// This must match the JSON structure returned by the Student Service.
// A Java Record is perfect for DTOs because it's immutable and concise.
public record StudentDTO(int id, String name, String course, String grade) {}


// 2. The Feign Client Interface
// name = A logical name for the client (used if Eureka is enabled)
// url  = The hardcoded address of the target service (used if Eureka is NOT enabled)
@FeignClient(name = "student-service", url = "http://localhost:8080")
public interface StudentClient {

    // 3. The Mapping
    // This looks EXACTLY like a standard @RestController mapping.
    // But instead of receiving a request, it SENDS a request to this path.
    @GetMapping("/api/students/{id}")
    StudentDTO getStudentById(@PathVariable("id") int id);
    
    // Spring Boot writes the implementation of this interface dynamically at runtime!
}
