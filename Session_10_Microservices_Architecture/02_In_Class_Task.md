# ✏️ Session 10 — In-Class Task: The Microservices Handshake
### *"Two independent servers, talking to each other across the network."*

---

> ⏱️ **Estimated Time:** 60 minutes
> 🎯 **Goal:** Create a brand new `course-service`, expose a REST API on your existing `spring-intro` app (Student Service), and make the Course Service call the Student Service over HTTP using Spring Cloud OpenFeign.

---

## 🏗️ Step 1: Expose an API on your Student Service (10 mins)

Your existing Student Portal currently returns HTML pages (Thymeleaf). To be a true microservice, it must also provide raw JSON data so other machines can read it.

1. Open your existing `spring-intro` project in IntelliJ.
2. Create a new package: `com.aptech.springintro.api`
3. Create a class `StudentApiController` in that package:

```java
package com.aptech.springintro.api;

import com.aptech.springintro.model.Student;
import com.aptech.springintro.repository.StudentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/students")
public class StudentApiController {

    @Autowired
    private StudentRepository studentRepo;

    @GetMapping("/{id}")
    public ResponseEntity<Student> getStudent(@PathVariable int id) {
        return studentRepo.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
}
```

4. **Bypass Security for the API:** Open `SecurityConfig.java`. Add a new rule to allow API access without login (for testing purposes today). Put this BEFORE `.anyRequest().authenticated()`:
```java
.requestMatchers("/api/**").permitAll()
```

5. Run the app. Test it in your browser: `http://localhost:8080/api/students/1`. You should see a JSON response. **Leave this server running!**

---

## 🛠️ Step 2: Create the Course Service (15 mins)

Now we build the second microservice.

1. Go to `https://start.spring.io`
2. Create a new project:
   - Group: `com.aptech`
   - Artifact: `course-service`
   - Java: 17
3. Dependencies to add:
   - **Spring Web**
   - **OpenFeign** (Under "Spring Cloud Routing")
4. Download, extract, and open this NEW project in a **separate IntelliJ window**.

---

## 🔌 Step 3: Configure the Course Service (5 mins)

1. Open `application.properties` in the `course-service` project.
2. Add these lines:
```properties
# It must run on a different port than the Student Service!
server.port=8082
spring.application.name=course-service
```

3. Open the main application class (`CourseServiceApplication.java`). Add the `@EnableFeignClients` annotation to turn on the magic:
```java
@SpringBootApplication
@EnableFeignClients // <--- ADD THIS
public class CourseServiceApplication {
    public static void main(String[] args) {
        SpringApplication.run(CourseServiceApplication.class, args);
    }
}
```

---

## 🤝 Step 4: Create the Feign Client (15 mins)

We need the Course Service to call the Student Service at `http://localhost:8080`.

1. Create a package `com.aptech.courseservice.client`.
2. Create a **Record** (or a simple class) to represent the data we are receiving:
```java
package com.aptech.courseservice.client;

// A simple DTO (Data Transfer Object) to hold the incoming JSON data
public record StudentDTO(int id, String name, String course, String grade) {}
```

3. Create an **Interface** for the Feign Client:
```java
package com.aptech.courseservice.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

// Tell Feign exactly where the other service lives
@FeignClient(name = "student-service", url = "http://localhost:8080")
public interface StudentClient {

    // Define the exact endpoint you want to call
    @GetMapping("/api/students/{id}")
    StudentDTO getStudentById(@PathVariable("id") int id);
}
```
*Notice there is NO IMPLEMENTATION. You don't write the HTTP request code. Spring creates it for you behind the scenes based on these annotations!*

---

## 🎓 Step 5: Put it all together (15 mins)

Let's create an endpoint on the Course Service that uses the Feign client to fetch data from the Student Service.

1. Create a package `com.aptech.courseservice.controller`.
2. Create a class `EnrollmentController`:

```java
package com.aptech.courseservice.controller;

import com.aptech.courseservice.client.StudentClient;
import com.aptech.courseservice.client.StudentDTO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class EnrollmentController {

    @Autowired
    private StudentClient studentClient;

    @GetMapping("/course/verify-student/{studentId}")
    public String verifyStudent(@PathVariable int studentId) {
        try {
            // 🚨 THIS IS A NETWORK CALL TO PORT 8080! 🚨
            StudentDTO student = studentClient.getStudentById(studentId);
            
            return "Success! Found student: " + student.name() + 
                   " who is enrolled in " + student.course();
        } catch (Exception e) {
            return "Failed to find student. Either ID does not exist or Student Service is down.";
        }
    }
}
```

---

## 🧪 Step 6: The Ultimate Test

You should now have TWO servers running:
- Server A: `spring-intro` running on port 8080
- Server B: `course-service` running on port 8082

1. Open your browser and go to: `http://localhost:8082/course/verify-student/1`
   - You should see the success message with the student's name!
2. Go to IntelliJ, find Server A (`spring-intro` on 8080) and click the **Stop (Red Square)** button to kill it.
3. Go back to your browser and refresh `http://localhost:8082/course/verify-student/1`
   - You should see: *"Failed to find student. Either ID does not exist or Student Service is down."*

**Congratulations! You have just orchestrated synchronous microservice communication.**

---

> ✅ **Show your instructor:** Run the two servers, show the successful connection in the browser, then kill the student server and show the failure handling.
>
> 👉 **Next:** [03_Assignment.md](./03_Assignment.md)
