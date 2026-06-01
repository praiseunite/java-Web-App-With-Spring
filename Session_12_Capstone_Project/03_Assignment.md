# 🎓 Session 12 — Final Assignment
### *"The Capstone Polish & Presentation."*

---

> ⏱️ **Estimated Time:** 1.5 – 2 hours
> 📅 **Due:** Before the Final Presentation Day
> 📤 **Submission:** Present your live URL to the class.
> 🎯 **Goal:** Polish your Student Portal UI, ensure all connections are robust, and prepare to explain your cloud architecture to an audience.

---

## 📤 SUBMISSION

You will present your final project to the class. Have your live Railway URL ready, and have your GitHub repositories open to show your code.

---

## 📋 The Final Polish

A great architecture is useless if the UI is broken or confusing. Spend this time polishing your application.

### 1. The Dashboard Experience
Your Student Portal (`spring-intro`) is the only part of the system the user actually sees. Make it look professional.
- Add a clear Navigation Bar with links to "Students" and "Courses".
- Use CSS to style the tables.
- Add hover effects on your buttons.

### 2. The Course Registration Button (Bonus Challenge)
Right now, you display a list of courses fetched from the Course Service.
Can you add an "Enroll" button next to each course?
- When clicked, it should call the Course Service and register the current logged-in user for that course.
- You will need a POST mapping in the Course Service.
- You will need to pass the student's name from the Student Portal to the Course Service.

### 3. Graceful Failure
What happens to your Student Portal if the Course Service crashes? Does your whole web page crash and show a "Whitelabel Error Page"?

**Fix this:** Add a `try-catch` block around your Feign Client call in the `StudentController`. If the call fails, add an empty list to the model and add an error message to display on the UI: *"Courses are currently unavailable."*

This is called "Graceful Degradation."

---

## 🎤 Preparation for the Final Presentation

During the final class, you will be asked to present your project. You should be prepared to answer the following questions from the instructor:

1. **The Flow:** "Walk me through what happens when I click the 'View Courses' button on your website. Which services talk to which, and how?"
2. **The Cloud:** "How did you get these two services to talk to each other securely in Railway without exposing the backend to the public internet?"
3. **The Data:** "Why did we give the Course Service its own database instead of just connecting it to the Student database?"
4. **The Stream:** "How is the FastNews stream different from a standard REST API call? Why did we use `WebClient` instead of `OpenFeign` for it?"

---

## 🏆 Final Words

You started this course by writing a simple "Hello World" controller that returned plain text.

Today, you have built a distributed, secure, cloud-native microservices ecosystem utilizing synchronous REST APIs, asynchronous non-blocking event streams, separate relational databases, and dynamic environment-variable routing.

You are no longer a beginner. You are a Spring Boot Developer.

Congratulations! 🎉

---

*Session 12 Assignment | Building Java Web Applications with Spring Framework*
*© 2024 Aptech Limited*
