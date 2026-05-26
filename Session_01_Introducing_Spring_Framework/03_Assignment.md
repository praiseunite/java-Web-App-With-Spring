# 📚 Session 01 — Assignment
### *"What you do at home today determines how quickly you grow tomorrow."*

---

> ⏱️ **Estimated Time:** 1 – 2 hours at home
> 📅 **Due:** Before Session 02 begins
> 🎯 **Goal:** Reinforce Session 1 AND get a head start on Session 2 topics
> 📤 **Submission:** Push your work to YOUR GitHub repository and share the link

---

## 📤 HOW TO SUBMIT YOUR ASSIGNMENT

> This is important. Do not just do the work on your computer. You MUST push it to GitHub.
> This is how real developers share their work — and it is how your instructor will review it.

### Step-by-Step: Push Your Assignment to GitHub

**1. First, create your own GitHub account** if you don't have one: https://github.com/signup

**2. Create a new repository** on GitHub:
   - Click **"+"** → **New repository**
   - Name it: `spring-session-01-assignment`
   - Set it to **Public** (so your instructor can see it)
   - Click **Create repository**

**3. Open your terminal/command prompt** and navigate to your project folder, then run:

```bash
# Step 1: Start tracking your project with Git
git init

# Step 2: Stage all your files
git add .

# Step 3: Save a snapshot (your first commit)
git commit -m "Session 01 Assignment: Added personal endpoints"

# Step 4: Connect to YOUR GitHub repo (paste your own URL here)
git remote add origin https://github.com/YOUR-USERNAME/spring-session-01-assignment.git

# Step 5: Push it live!
git branch -M main
git push -u origin main
```

**4. Copy your repository URL** and send it to your instructor.
   It will look like: `https://github.com/your-username/spring-session-01-assignment`

> ✅ **Your instructor will review your code directly on GitHub.** Make sure your endpoints work before pushing!

---

## 📋 PART A — Reinforce Session 1 (Must Complete)

These tasks make sure the concepts from today are solid in your mind.

---

### Task A1: Personalize Your Application

In your `HelloController.java`, create **3 new endpoints** (URL paths):

| URL to visit | What it should show |
|---|---|
| `/hello` | `"Hello, World! 🌍"` (already done) |
| `/about` | A short description of yourself (your name, what you want to learn) |
| `/today` | Today's date and one thing you learned in class today |
| `/favourite` | Your favourite food or hobby and WHY |

**How to add a new endpoint** (reminder from class):
```java
@GetMapping("/about")
public String aboutMe() {
    return "My name is [Your Name]. I am learning Spring Framework!";
}
```

Do this for each URL in the table above.

**Test each one** by opening your browser and typing:
- `http://localhost:8080/about`
- `http://localhost:8080/today`
- `http://localhost:8080/favourite`

---

### Task A2: Read and Reflect

Read through your `01_Lecture_Notes.md` file one more time at home.

Then, in a **new text file** called `my_notes.txt` (save it anywhere), answer these questions **in your own words** — not copy-paste from the notes:

1. Explain Dependency Injection as if you are telling a friend who is NOT a programmer. Use your own analogy (not the waiter one).
2. What is the IoC Container? (Use an analogy different from the hotel one)
3. Draw (on paper or in the text file using symbols) the Spring Architecture layers from memory.
4. What is the difference between Spring Framework and Spring Boot?

---

### Task A3: Explore the pom.xml

Open your `pom.xml` file. Find the `<dependencies>` section and look at what's inside.

Answer these questions in your `my_notes.txt`:
1. How many dependencies does your project have?
2. Find the one named `spring-boot-starter-web`. What do you think it contains?
3. What is the `<version>` tag for?

---

## 🔭 PART B — Preview of Session 2 (Read & Think — Don't Code Yet)

> This section gives you a sneak peek at what's coming in **Session 2: Creating Web Applications using Spring MVC**.
>
> You don't need to understand everything completely. Just read, think, and come to class with questions.

---

### 📖 What Session 2 Will Cover

In Session 2, we are going to build a proper web application with:
- A **real HTML page** (not just text in the browser)
- A **Controller** that handles different types of requests
- A **Model** that holds data
- A **View** (using Thymeleaf — a template engine)

This is the full **MVC pattern** in action.

---

### 🧠 Think About This Before Next Class

Read the scenario below and think about how you would design it:

> **Scenario:** You are building a website for a school. It should have:
> - A home page at `/`
> - A page that lists all students at `/students`
> - A page that shows one student's details at `/students/1` (where 1 is the student's ID)

**Questions to think about:**
1. How many Controllers do you think you'd need?
2. For the `/students/1` page — how do you think Spring knows which student to show? (Hint: the number in the URL)
3. What kind of data would you store in the "Model" for the students page?

Bring your thoughts to Session 2. There are no wrong answers right now — just think!

---

### 📌 New Terms to Look Up Before Session 2

Spend 5–10 minutes Googling each of these. Just read for 2 minutes each — don't go deep:

| Term | Why it matters |
|---|---|
| **Thymeleaf** | The tool Spring uses to create HTML pages with dynamic data |
| **HTTP GET vs HTTP POST** | Two ways a browser can send requests — very important |
| **HTML `<form>` tag** | How users type data and submit it to your server |
| **Model in MVC** | The data container passed from Controller to View |

---

## 📝 What to Bring to Session 2

- [ ] Your computer with the `spring-intro` project working
- [ ] `my_notes.txt` with your Task A2 and A3 answers
- [ ] At least 2 questions from the "Think About This" section
- [ ] All 4 endpoints from Task A1 working in your browser
- [ ] ✅ **Your GitHub repository link sent to the instructor**

> ⚠️ **Assignment is not considered submitted until the GitHub link is shared.**

---

## 🏆 BONUS (Optional — for those who want to go further)

This is completely optional. Only do it if you have extra time and curiosity.

### Bonus Challenge: Add an HTML Response

Right now, your endpoints return plain text. What if we returned HTML?

Try changing one endpoint to return HTML:

```java
@GetMapping("/html-hello")
public String htmlHello() {
    return "<h1 style='color: green;'>Hello from Spring! 🌱</h1>" +
           "<p>This is my first HTML response from a Java application.</p>";
}
```

Visit `http://localhost:8080/html-hello` and see what happens.

**Then ask yourself:** Is this a good way to create web pages? What problems would you have if every page was written like this? (We will answer this in Session 2!)

---

> 💡 **Professor's Note:** The students who do the assignment properly are always the ones who ask the best questions in the next class. Those questions are what make YOU sharper and faster than everyone else.

---

*Session 01 Assignment | Building Java Web Applications with Spring Framework*
*© 2024 Aptech Limited*
