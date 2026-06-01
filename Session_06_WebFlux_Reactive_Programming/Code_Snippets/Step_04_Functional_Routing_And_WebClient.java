// ============================================================
// SNIPPET 04: Functional Routing Style (Advanced WebFlux)
// ============================================================
// This is the SECOND style of writing WebFlux — Functional.
// It separates the ROUTING (which URL → which handler)
// from the HANDLING (what to do with the request).
//
// Think of it like a switchboard operator:
//   Router = "If the call is for Sales, connect to Alice.
//              If it's for Tech Support, connect to Bob."
//   Handler = Alice or Bob (the actual worker)
// ============================================================

package com.aptech.webflux.functional;

import com.aptech.webflux.model.Student;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.MediaType;
import org.springframework.web.reactive.function.server.*;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.List;

// ════════════════════════════════════════════════════════════
// THE HANDLER — Does the actual work (like a @Controller method)
// ════════════════════════════════════════════════════════════

@Configuration
public class StudentHandler {

    private static final List<Student> students = List.of(
        new Student(1, "Alice Johnson",  "Spring MVC",  "A"),
        new Student(2, "Bob Martins",    "Spring Boot", "B"),
        new Student(3, "Charlie Okafor","Security",     "A")
    );

    // Handler function for "GET /api/students"
    public Mono<ServerResponse> getAll(ServerRequest request) {
        Flux<Student> studentFlux = Flux.fromIterable(students);
        return ServerResponse
                .ok()
                .contentType(MediaType.APPLICATION_JSON)
                .body(studentFlux, Student.class);
        // ServerResponse is the functional equivalent of ResponseEntity
    }

    // Handler function for "GET /api/students/{id}"
    public Mono<ServerResponse> getById(ServerRequest request) {
        int id = Integer.parseInt(request.pathVariable("id"));

        Mono<Student> studentMono = Mono.justOrEmpty(
            students.stream().filter(s -> s.getId() == id).findFirst()
        );

        return studentMono.flatMap(student ->
            ServerResponse.ok()
                          .contentType(MediaType.APPLICATION_JSON)
                          .bodyValue(student)
        )
        .switchIfEmpty(
            ServerResponse.notFound().build() // 404 if student not found
        );
    }
}


// ════════════════════════════════════════════════════════════
// THE ROUTER — Maps URLs to Handler functions
// ════════════════════════════════════════════════════════════

@Configuration
class StudentRouter {

    @Bean
    public RouterFunction<ServerResponse> studentRoutes(StudentHandler handler) {
        return RouterFunctions
            // Route 1: "If GET /api/students → call handler.getAll()"
            .route(RequestPredicates.GET("/api/students"), handler::getAll)

            // Route 2: "If GET /api/students/{id} → call handler.getById()"
            .andRoute(RequestPredicates.GET("/api/students/{id}"), handler::getById);

        // You can chain as many routes as you need with .andRoute()
    }
}


// ════════════════════════════════════════════════════════════
// BONUS: WebClient — Reactive HTTP Client
// ============================================================
// In Spring MVC: RestTemplate makes HTTP calls to other APIs.
// In WebFlux: WebClient does the same thing, NON-BLOCKING.
// ════════════════════════════════════════════════════════════

import org.springframework.web.reactive.function.client.WebClient;

@Configuration
class WebClientConfig {
    @Bean
    public WebClient webClient() {
        return WebClient.builder()
                        .baseUrl("https://jsonplaceholder.typicode.com")
                        .build();
    }
}

// Then in a controller:
// @Autowired private WebClient webClient;
//
// @GetMapping("/external-posts")
// public Flux<String> getExternalPosts() {
//     return webClient.get()
//                     .uri("/posts")
//                     .retrieve()
//                     .bodyToFlux(String.class);
//     // While waiting for the external API to respond,
//     // your thread handles other requests. Non-blocking!
// }


// ════════════════════════════════════════════════════════════
// QUICK REFERENCE: Annotation Style vs Functional Style
// ════════════════════════════════════════════════════════════

/*
ANNOTATION STYLE (what we used in Step_03)    FUNCTIONAL STYLE (this file)
────────────────────────────────────────────  ──────────────────────────────────────────
@RestController                               RouterFunction + HandlerFunction
@GetMapping("/students")                      .route(GET("/students"), handler::getAll)
Returns Flux<T> or Mono<T>                    Returns Mono<ServerResponse>
Familiar (looks like Spring MVC)              More verbose but more control
Great for standard REST APIs                  Great for complex conditional routing
Supports @Valid, @RequestBody, etc.           Handles everything manually
Recommended for beginners                     Recommended for advanced use cases
*/
