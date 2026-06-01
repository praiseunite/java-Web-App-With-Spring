// ============================================================
// SNIPPET 04: Jakarta EE Integration — Traditional vs Spring Boot
// ============================================================
// This file shows BOTH approaches to running a Spring MVC app:
//
// APPROACH A: Traditional Jakarta EE (WAR on external Tomcat)
//   — More complex, more control
//   — Required in some enterprise environments
//   — Good to understand the foundations
//
// APPROACH B: Spring Boot (JAR with embedded Tomcat)
//   — What we've been using since Session 1
//   — Auto-configured, simpler, still production-grade
//   — The modern standard
// ============================================================


// ════════════════════════════════════════════════════════════
// APPROACH A: Traditional Jakarta EE Integration
// ════════════════════════════════════════════════════════════

// ── A1: pom.xml change — packaging WAR instead of JAR ──────
/*
<packaging>war</packaging>

<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-tomcat</artifactId>
    <scope>provided</scope>  ← "provided" means: use the EXTERNAL Tomcat, not embedded
</dependency>
*/


// ── A2: The Initializer — replaces web.xml ──────────────────
// This class tells Jakarta EE: "Here is how to set up Spring MVC"
// Spring detects it automatically via ServletContainerInitializer

import org.springframework.web.servlet.support.AbstractAnnotationConfigDispatcherServletInitializer;

public class SpringMvcInitializer
        extends AbstractAnnotationConfigDispatcherServletInitializer {

    // Application-level Spring beans (services, repositories, etc.)
    @Override
    protected Class<?>[] getRootConfigClasses() {
        return new Class<?>[]{ AppConfig.class };
    }

    // Web-layer Spring beans (controllers, view resolvers, etc.)
    @Override
    protected Class<?>[] getServletConfigClasses() {
        return new Class<?>[]{ WebMvcConfig.class };
    }

    // Which URLs should DispatcherServlet handle?
    // "/" = ALL requests go through Spring MVC
    @Override
    protected String[] getServletMappings() {
        return new String[]{ "/" };
    }

    // Optional: configure filters (e.g. charset filter for UTF-8)
    @Override
    protected Filter[] getServletFilters() {
        CharacterEncodingFilter encodingFilter = new CharacterEncodingFilter();
        encodingFilter.setEncoding("UTF-8");
        encodingFilter.setForceEncoding(true);
        return new Filter[]{ encodingFilter };
    }
}


// ── A3: Web MVC Configuration class ─────────────────────────
import org.springframework.context.annotation.*;
import org.springframework.web.servlet.config.annotation.*;

@Configuration
@EnableWebMvc            // ← activates Spring MVC features
@ComponentScan("com.aptech")  // ← scans for @Controller, @Service, etc.
public class WebMvcConfig implements WebMvcConfigurer {

    // Configure static resource serving (CSS, JS, images)
    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        registry.addResourceHandler("/static/**")
                .addResourceLocations("/WEB-INF/static/");
        // Files in /WEB-INF/static/ are served at /static/
    }

    // Configure where to find view templates
    // (In Spring Boot this is automatic — here we do it manually)
    @Bean
    public ClassLoaderTemplateResolver templateResolver() {
        ClassLoaderTemplateResolver resolver = new ClassLoaderTemplateResolver();
        resolver.setPrefix("templates/");  // look in src/main/resources/templates/
        resolver.setSuffix(".html");       // files end in .html
        resolver.setTemplateMode("HTML");
        resolver.setCharacterEncoding("UTF-8");
        return resolver;
    }

    @Bean
    public SpringTemplateEngine templateEngine() {
        SpringTemplateEngine engine = new SpringTemplateEngine();
        engine.setTemplateResolver(templateResolver());
        engine.setEnableSpringELCompiler(true); // enables Spring Expression Language
        return engine;
    }

    @Bean
    public ThymeleafViewResolver viewResolver() {
        ThymeleafViewResolver resolver = new ThymeleafViewResolver();
        resolver.setTemplateEngine(templateEngine());
        resolver.setCharacterEncoding("UTF-8");
        return resolver;
        // This replaces what Spring Boot's auto-configuration does automatically
    }
}


// ── A4: Build and deploy ────────────────────────────────────
/*
Step 1: Build the WAR file
    mvn clean package
    → Creates: target/spring-intro-0.0.1-SNAPSHOT.war

Step 2: Copy WAR to Tomcat
    copy target\spring-intro-0.0.1-SNAPSHOT.war C:\tomcat\webapps\

Step 3: Start Tomcat
    C:\tomcat\bin\startup.bat

Step 4: Access application
    http://localhost:8080/spring-intro-0.0.1-SNAPSHOT/students
                          ↑ the WAR filename becomes the context path
    (Rename WAR to ROOT.war to access at http://localhost:8080/students)
*/


// ════════════════════════════════════════════════════════════
// APPROACH B: Spring Boot (what we've been using)
// ════════════════════════════════════════════════════════════

// ── B1: ALL of Approach A is replaced by this single class ──
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
// This replaces: AppConfig + WebMvcConfig + SpringMvcInitializer
// Spring Boot reads your pom.xml and auto-configures:
// ✅ DispatcherServlet registered automatically
// ✅ Thymeleaf configured automatically (because starter-thymeleaf in pom.xml)
// ✅ Validation configured automatically (because starter-validation in pom.xml)
// ✅ Embedded Tomcat started automatically
// ✅ No external server needed
public class SpringIntroApplication {
    public static void main(String[] args) {
        SpringApplication.run(SpringIntroApplication.class, args);
        // This starts the ENTIRE application in one line
    }
}

// ── B2: Accessing Jakarta EE objects in Spring Boot ─────────
// Even in Spring Boot, you can still use raw Jakarta EE objects

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@Controller
public class JakartaEEDemoController {

    // Spring injects these automatically when you add them as parameters
    @GetMapping("/request-info")
    public String requestInfo(
            HttpServletRequest request,   // the raw HTTP request object
            HttpServletResponse response, // the raw HTTP response object
            HttpSession session,          // the user's session
            Model model) {

        // Information from the request:
        model.addAttribute("method",     request.getMethod());      // "GET"
        model.addAttribute("url",        request.getRequestURL());   // full URL
        model.addAttribute("clientIP",   request.getRemoteAddr());   // user's IP
        model.addAttribute("userAgent",  request.getHeader("User-Agent")); // browser

        // Session usage:
        session.setAttribute("lastVisited", "/request-info");  // store in session
        String lastPage = (String) session.getAttribute("lastVisited"); // retrieve

        // Response manipulation:
        response.setHeader("X-Custom-Header", "SpringPortal/1.0");
        // Adds a custom HTTP response header

        return "request-info";
    }

    // Accessing cookies:
    @GetMapping("/cookie-demo")
    public String cookieDemo(HttpServletRequest request, Model model) {
        Cookie[] cookies = request.getCookies();
        if (cookies != null) {
            for (Cookie c : cookies) {
                System.out.println("Cookie: " + c.getName() + " = " + c.getValue());
            }
        }
        return "cookie-info";
    }
}


// ════════════════════════════════════════════════════════════
// SIDE-BY-SIDE COMPARISON TABLE
//
// Feature              | Traditional WAR    | Spring Boot JAR
// ─────────────────────────────────────────────────────────
// Server               | External Tomcat    | Embedded Tomcat
// Configuration        | web.xml / classes  | Auto-configured
// Build output         | .war file          | .jar file
// Run command          | Start Tomcat       | java -jar app.jar
// Context path         | /app-name/         | / (root)
// Deployment target    | Tomcat webapps/    | Anywhere Java runs
// Config flexibility   | Very high          | High (can override)
// Setup complexity     | Complex            | Simple
// Spring Boot required?| No                 | Yes
// Production ready?    | Yes                | Yes
// ════════════════════════════════════════════════════════════
