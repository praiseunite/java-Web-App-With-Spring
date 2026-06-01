# 🔑 Aptech Spring & Jakarta EE: Final Assessment Answers
### *Instructor Answer Key & Explanations*

---

**1. B**
*Explanation:* Jakarta EE is a set of API specifications (like JPA or Servlets). Spring Framework is an inversion-of-control container that actually implements those specifications and adds its own massive ecosystem on top.

**2. C**
*Explanation:* In the MVC Restaurant Analogy (Session 2), the Waiter is the Controller. They take the order (HTTP Request) from the Customer (Browser), pass it to the Kitchen (Service/Model), and bring back the food (View). The Maitre D' at the front door is the DispatcherServlet.

**3. B**
*Explanation:* `sec:authorize="hasRole('ADMIN')"` is the correct Spring Security dialect syntax for Thymeleaf. Options A and C are incorrect syntax. Option D is entirely made up.

**4. C**
*Explanation:* `@NotEmpty` only checks if the length is > 0. A string of three spaces `"   "` passes `@NotEmpty`. `@NotBlank` explicitly trims the string first, ensuring it actually contains valid characters.

**5. B**
*Explanation:* You can put all the validation annotations you want on the Entity, but if you forget to tell the Controller to actually trigger the validation by putting `@Valid` next to the `@ModelAttribute`, Spring will attempt to save the bad data, hit the database constraints, and crash with a 500 error.

**6. C**
*Explanation:* Authentication (AuthN) is proving *who* you are (checking your ID at the front door). Authorization (AuthZ) is proving *what* you are allowed to do (checking your boarding pass to see if you have the clearance to board a specific flight).

**7. B**
*Explanation:* Spring Security evaluates rules top-to-bottom and stops at the first match. If `.anyRequest().authenticated()` is placed at the top, it immediately catches the `/` request and demands a login. The `permitAll()` rule below it is completely ignored.

**8. C**
*Explanation:* Without `produces = MediaType.TEXT_EVENT_STREAM_VALUE`, the browser assumes it is receiving a standard JSON array. It will wait for the stream to "close" before rendering anything. Because an interval stream is infinite and never closes, the browser will hang forever.

**9. C**
*Explanation:* WebFlux uses a non-blocking Event Loop architecture (like Node.js) with very few threads. If you block one of those threads with `Thread.sleep` or an infinite loop, that thread cannot move on to serve other users. If you block all 4 threads, the entire server freezes.

**10. C**
*Explanation:* The 12-Factor App methodology strictly forbids hardcoding credentials in the codebase. They must be injected at runtime via Environment Variables provided by the host (e.g., Railway).

**11. B**
*Explanation:* When Railway spins up a new Spring Boot container, the JVM takes several seconds to boot up. If Railway sends user traffic immediately, it will fail. Actuator provides the `/actuator/health` endpoint so Railway can ping it; Railway only routes live user traffic *after* that endpoint returns HTTP 200 OK.

**12. C**
*Explanation:* A multi-stage Docker build uses a heavy JDK image (containing Maven and all source code) to compile the `.jar` file. It then copies *only* that compiled `.jar` into a pristine, lightweight JRE image for deployment, resulting in a much smaller, faster, and more secure Docker image.

**13. B**
*Explanation:* The Database-per-Service pattern. If multiple independent services share the exact same database, they are tightly coupled. A schema change by one team will crash the other team's service.

**14. B**
*Explanation:* In the cloud, each microservice runs in its own isolated Docker container. If Course Service calls `http://localhost`, it is calling the network interface inside the Course Service container, not the Student Service container.

**15. B**
*Explanation:* `${VARIABLE_NAME:fallback_value}` is the correct Spring Boot syntax for reading environment variables with a default fallback.

**16. B**
*Explanation:* The most secure public API is one that doesn't exist. By removing the public domain, the Student Service is completely disconnected from the public internet. It can only be reached by the Course Service via Railway's private `.railway.internal` cloud network.

**17. C**
*Explanation:* OpenFeign does not handle exceptions gracefully by default. If the target service returns a 404 or 500, Feign immediately throws an Exception. You must use a `try-catch` block (or a Feign ErrorDecoder) to catch it and implement Graceful Degradation.

**18. C**
*Explanation:* OpenFeign is built for standard, blocking REST API calls. Spring WebClient is part of the WebFlux library and is explicitly designed to handle asynchronous, non-blocking reactive streams (`Flux` and `Mono`).

**19. A**
*Explanation:* Browsers block JavaScript from making requests to a different domain for security reasons (CORS). You must explicitly add `@CrossOrigin(origins = "*")` to the Spring Controller to tell the browser that Vercel is allowed to read the data.

**20. C**
*Explanation:* In a decoupled architecture, the backend is a pure REST API. It never generates HTML. It sends raw JSON. The Javascript running in the user's browser is responsible for parsing that JSON and manually creating the HTML elements to display it.
