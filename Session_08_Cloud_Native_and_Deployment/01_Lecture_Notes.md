# ☁️ Session 08 — Cloud-Native Applications & Deployment
### *"Your app on localhost is a model. Your app on the cloud is a product."*

---

> ⏱️ **Session Duration:** 2 Hours
> 📖 **Book Reference:** Spring and Spring Boot with Jakarta EE Web Applications — Session 5
> 🔗 **Builds On:** All previous sessions — especially Session 04 (JPA/MySQL) and Session 07 (Security)
> 🎯 **Session Goal:** Understand what cloud-native means, learn Spring Cloud's key components, and actually deploy your Student Portal to a live URL on the internet that anyone in the world can visit.
> 🏆 **End Goal:** By the end of this session, you will paste a real `https://` URL into the class WhatsApp group and your classmates will see your Student Portal running live on the internet.

---

## 📍 Table of Contents
1. [What Does "Cloud-Native" Actually Mean?](#-part-1-what-does-cloud-native-actually-mean-20-mins)
2. [The 12-Factor App — Rules for Cloud-Ready Code](#-part-2-the-12-factor-app-rules-for-cloud-ready-code-15-mins)
3. [Introduction to Spring Cloud](#-part-3-introduction-to-spring-cloud-20-mins)
4. [Preparing Your App for the Cloud](#-part-4-preparing-your-app-for-the-cloud-25-mins)
5. [Deploying to Railway (Step by Step)](#-part-5-deploying-to-railway-step-by-step-40-mins)
6. [Session Summary](#-session-summary)

---

## 🌐 PART 1: What Does "Cloud-Native" Actually Mean? (20 mins)

### The Story: Two Pizza Restaurants

**Restaurant A — The Traditional One:**
It has one large building. The kitchen, dining room, cashier, and storage are all in one place. One roof, one team, one system.

- If the kitchen catches fire, the **entire restaurant** shuts down.
- On a busy day, you can't expand the restaurant to fit more people — the building has fixed walls.
- If you want to change the menu, the chef must stop cooking while the menu is being reprinted.

**Restaurant B — The Cloud-Native One:**
It has multiple small food trucks, each specialising in one thing (one does rice, one does drinks, one does dessert). There's also:
- A **reception truck** (API Gateway) that all customers speak to first — it sends them to the right truck.
- A **central notice board** (Service Registry) that each truck writes their location on every morning.
- A **central recipe book** (Config Server) that all trucks read from, so everyone follows the same rules.

- If the drinks truck breaks down, the rice truck **keeps serving food**. Nothing else stops.
- On a busy day, you **add more rice trucks** without touching the drinks truck.
- Change the rice recipe? Only the rice truck restarts.

**Restaurant B is cloud-native.** This is the concept behind **microservices** — many small independent services instead of one giant program.

![Cloud-Native vs Traditional](./Assets/cloud_native_vs_traditional.png)

---

### Official Definition

> **Cloud-Native** means designing and building applications that are specifically optimized to run in a cloud environment — meaning they are scalable, resilient, manageable, and observable.

The key pillars of cloud-native:

| Pillar | Plain English | Example |
|---|---|---|
| **Microservices** | Split your big app into small, independent services | Students Service, Courses Service, Auth Service |
| **Containers** | Package each service with everything it needs to run | Docker: your app + Java in one portable box |
| **CI/CD** | Auto-deploy every time you push to GitHub | Railway/GitHub integration |
| **Scalability** | Add more copies of a service when traffic increases | Run 3 copies of Students Service during exam day |
| **Resilience** | If one service crashes, others keep running | Students Service fails → Courses Service still works |

---

## 📏 PART 2: The 12-Factor App — Rules for Cloud-Ready Code (15 mins)

In 2012, the engineers at Heroku (a cloud platform) published a set of **12 rules** that every cloud-ready application should follow. These rules are still the gold standard today.

We don't need to memorize all 12, but you MUST understand the most important ones for today's session:

### Factor 3: Config — Store Configuration in the Environment

**The Problem You Already Know:**
Look at your `application.properties`:
```properties
spring.datasource.url=jdbc:mysql://localhost:3306/aptech_db
spring.datasource.username=root
spring.datasource.password=
```

This works perfectly on your laptop. But on the cloud:
- The database is NOT on `localhost`
- The username is NOT `root`
- The password is NOT empty
- The URL looks something like: `mysql://user:password@containers-us-west-123.railway.app:5432/railway`

If you hardcode the database URL, your app only works on your laptop. The cloud can't use it.

**The Solution: Environment Variables**

Instead of hardcoding values, read them from the system environment:
```properties
spring.datasource.url=${DATABASE_URL}
spring.datasource.username=${DATABASE_USERNAME}
spring.datasource.password=${DATABASE_PASSWORD}
```

`${DATABASE_URL}` means: *"Read the value of an environment variable called DATABASE_URL."*

On your laptop → You set these in IntelliJ's run configuration.
On Railway → You set these in Railway's "Variables" panel.

The code stays identical. Only the environment changes.

### Factor 6: Processes — Stateless Services

Every instance of your service must be stateless. That means:
- **Don't store user data in Java memory** (like a `List<User>` in a controller field) — if a second copy of your service starts, it won't have that data.
- **Store ALL state in the database** (we already do this since Session 4!)

### Factor 11: Logs — Treat Logs as Event Streams

On your laptop, you read logs in IntelliJ's console. In the cloud, your app logs go to a central log aggregator. Spring Boot's `System.out.println()` and `Logger` output automatically become cloud logs. You don't need to change anything.

---

## 🌩️ PART 3: Introduction to Spring Cloud (20 mins)

**Spring Cloud** is a collection of tools built on top of Spring Boot that help you build cloud-native, distributed applications — specifically microservices.

![Spring Cloud Ecosystem](./Assets/spring_cloud_ecosystem.png)

### The 4 Components You Need to Know

---

#### 1. 🔍 Eureka — Service Discovery (The Yellow Pages)

**The Problem:**
In a microservices system, Service A needs to call Service B. But what is Service B's address? If Service B runs on a cloud platform, its IP address changes every time it restarts or scales.

**The Solution:**
A **Service Registry** (like Yellow Pages for services).
- When Service B starts, it registers itself: *"My name is `student-service` and my address is `http://10.0.0.23:8080`."*
- When Service A needs Service B, it asks Eureka: *"Where is `student-service`?"* → Eureka returns the current address.

**The Components:**
- **Eureka Server**: The registry itself (one dedicated Spring Boot app)
- **Eureka Client**: A dependency added to every microservice so it can register and look up others

```
student-service starts →
   → Registers with Eureka: "I'm 'student-service' at address X"
course-service wants to call student-service →
   → Asks Eureka: "Where is student-service?"
   → Eureka replies: "student-service is at address X"
   → course-service calls X directly
```

#### 2. 🚪 Spring Cloud Gateway — The Doorman (API Gateway)

**The Problem:**
You have 5 microservices running at 5 different URLs:
- `http://students.railway.app:8081`
- `http://courses.railway.app:8082`
- `http://auth.railway.app:8083`
- etc.

Your mobile app or web frontend would need to know ALL 5 URLs. And if any URL changes, the frontend breaks.

**The Solution:**
One single entry point — the **API Gateway**.
- The client only ever talks to: `https://myapp.railway.app`
- The Gateway reads the URL path and routes to the right service internally:
  - `/students/**` → routes to student-service
  - `/courses/**` → routes to course-service
  - `/auth/**` → routes to auth-service

It also handles cross-cutting concerns like authentication, rate limiting, and logging — once, for all services.

#### 3. ⚙️ Spring Cloud Config — Centralized Configuration

**The Problem:**
You have 10 microservices, each with their own `application.properties`. If you need to change the database URL, you must update 10 files and redeploy all 10 services.

**The Solution:**
**Config Server** — one central Spring Boot app that serves configuration to all other services.
- All services start by asking Config Server: *"Give me my configuration."*
- Config Server reads from a Git repository and returns the properties.
- Change a config? Update one file in Git. All services pick it up at the next restart.

#### 4. 💊 Spring Boot Actuator — The Health Monitor

**The Cloud Problem:**
The cloud platform (Railway, AWS, GCP) needs to know if your app is alive and healthy. If it crashes or becomes unresponsive, the platform needs to restart it automatically.

**The Solution:**
Spring Boot Actuator adds special monitoring endpoints to your app:

```
GET /actuator/health → {"status": "UP"}
GET /actuator/info   → {"app": "student-portal", "version": "1.0"}
GET /actuator/metrics → CPU, memory, request counts, etc.
```

The cloud platform calls `/actuator/health` every few seconds. If it gets `"status": "DOWN"`, it automatically restarts your container.

---

## 🛠️ PART 4: Preparing Your App for the Cloud (25 mins)

Before we deploy, we must make our existing `spring-intro` app cloud-ready. Think of this as packing your suitcase before a flight — you need the right things in the right format.

### Step 4.1: Add Spring Boot Actuator

Open `pom.xml` and add:
```xml
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-actuator</artifactId>
</dependency>
```

Then in `application.properties`, expose the health endpoint:
```properties
management.endpoints.web.exposure.include=health,info
management.endpoint.health.show-details=always
```

Run your app and visit: `http://localhost:8080/actuator/health`

You should see:
```json
{
  "status": "UP",
  "components": {
    "db": { "status": "UP", "details": { "database": "MySQL" } },
    "ping": { "status": "UP" }
  }
}
```

The `"db": {"status": "UP"}` tells Railway: *"Database is connected and healthy."*

---

### Step 4.2: Switch to Environment Variables for Database Config

Open `application.properties`. **Replace the hardcoded database values** with environment variable references:

```properties
# ─── DATABASE (reads from environment variables) ───────────
# ${VARIABLE_NAME:defaultValue} means:
# "Use the environment variable VARIABLE_NAME.
#  If it doesn't exist, fall back to defaultValue."
spring.datasource.url=${DATABASE_URL:jdbc:mysql://localhost:3306/aptech_db}
spring.datasource.username=${DATABASE_USERNAME:root}
spring.datasource.password=${DATABASE_PASSWORD:}
spring.datasource.driver-class-name=com.mysql.cj.jdbc.Driver

# ─── JPA SETTINGS ──────────────────────────────────────────
spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=false

# ─── SERVER PORT ───────────────────────────────────────────
# Railway sets PORT automatically. Spring reads it here.
server.port=${PORT:8080}

# ─── ACTUATOR ──────────────────────────────────────────────
management.endpoints.web.exposure.include=health,info
```

**On your laptop:** The default values after the `:` are used — `localhost:3306/aptech_db`, `root`, empty password. Nothing changes for you locally.

**On Railway:** Railway injects `DATABASE_URL`, `DATABASE_USERNAME`, `DATABASE_PASSWORD` as environment variables. Your app reads those instead.

---

### Step 4.3: Create a Dockerfile

A **Dockerfile** is a recipe that tells the cloud: *"Here is exactly how to build and run my application."*

Create a file named exactly `Dockerfile` (no extension) in your project root directory (same level as `pom.xml`):

```dockerfile
# ─── STAGE 1: BUILD ────────────────────────────────────────
# Use a Maven image to build the project
FROM eclipse-temurin:17-jdk-alpine AS build

# Set the working directory inside the container
WORKDIR /app

# Copy the Maven wrapper and pom.xml first
# (Docker caches this layer — if pom.xml didn't change, skip dependency download)
COPY mvnw .
COPY .mvn .mvn
COPY pom.xml .

# Download all dependencies (cached layer)
RUN ./mvnw dependency:go-offline -B

# Copy all source code
COPY src src

# Build the JAR file (skip tests for faster build)
RUN ./mvnw package -DskipTests

# ─── STAGE 2: RUN ──────────────────────────────────────────
# Use a smaller JRE image (not the full JDK) for running
FROM eclipse-temurin:17-jre-alpine

WORKDIR /app

# Copy only the JAR from the build stage
COPY --from=build /app/target/*.jar app.jar

# Tell Docker which port this app uses
EXPOSE 8080

# The command to run the app
ENTRYPOINT ["java", "-jar", "app.jar"]
```

**What is Docker?** Think of it as a **lunchbox**. Instead of installing Java on the cloud server, you pack your Java app + Java runtime + operating system into one portable box (a Docker image). The cloud just needs to run the box — it doesn't need to install anything else.

---

### Step 4.4: Verify Your .gitignore

Make sure your `.gitignore` includes these to avoid pushing sensitive files:
```gitignore
# Maven build output
target/

# IntelliJ IDEA files
.idea/
*.iml

# Solutions folder (hidden from students)
**/Solutions/

# Never push actual credentials
application-local.properties
```

---

## 🚀 PART 5: Deploying to Railway (Step by Step) (40 mins)

**Why Railway?**
Railway is the most beginner-friendly cloud platform for Spring Boot apps. It:
- Has a generous free tier
- Connects directly to GitHub
- Provides a free MySQL database
- Automatically detects Spring Boot and builds with Maven
- Gives you a `railway.app` URL instantly

![Cloud Deployment Pipeline](./Assets/cloud_deployment_pipeline.png)

---

### Step 5.1: Create a Railway Account

1. Open your browser and go to: `https://railway.app`
2. Click **"Start a New Project"**
3. Click **"Login with GitHub"** — use your existing GitHub account
4. Railway will ask for permission to access your repositories. Click **"Authorize"**

---

### Step 5.2: Add a MySQL Database on Railway

1. Inside your Railway project dashboard, click **"+ New"**
2. Select **"Database"**
3. Select **"MySQL"**
4. Railway creates a MySQL database in seconds. Click on it.
5. Go to the **"Variables"** tab on the MySQL service. You will see:
   - `MYSQL_URL` — something like `mysql://root:password@containers-us-west-123.railway.app:6709/railway`
   - `MYSQL_USER`
   - `MYSQL_PASSWORD`
   - `MYSQL_DATABASE`
6. Keep this tab open — you will need these values in Step 5.5.

---

### Step 5.3: Push Your Code to GitHub

If you haven't already pushed your latest code:
```bash
git add .
git commit -m "Session 08: Prepare app for cloud deployment"
git push
```

Verify on GitHub that your `Dockerfile` and updated `application.properties` are visible.

---

### Step 5.4: Deploy Your App on Railway

1. In Railway, click **"+ New"** again
2. Select **"GitHub Repo"**
3. Find and select your `java-Web-App-With-Spring` repository
4. Railway automatically detects the `Dockerfile` and starts building. 
5. Watch the build logs — you will see Maven downloading dependencies and compiling your code.
6. The build takes 3–5 minutes the first time.

---

### Step 5.5: Set Environment Variables on Railway

Your app will crash immediately after building because the database environment variables aren't set yet.

1. Click on your deployed app service in Railway
2. Go to the **"Variables"** tab
3. Click **"+ New Variable"** for each of these:

| Variable Name | Value (from Step 5.2) |
|---|---|
| `DATABASE_URL` | The `MYSQL_URL` value from your Railway MySQL service |
| `DATABASE_USERNAME` | The `MYSQL_USER` value |
| `DATABASE_PASSWORD` | The `MYSQL_PASSWORD` value |

4. After setting variables, Railway automatically restarts your app.

---

### Step 5.6: Link the Database URL Properly

Railway's MySQL URL format is:
```
mysql://user:password@host:port/dbname
```

But Spring Boot's JDBC URL format is:
```
jdbc:mysql://host:port/dbname
```

You need to convert it. Instead of pasting the MySQL URL directly, build the JDBC URL like this:

In the `DATABASE_URL` variable on Railway, enter:
```
jdbc:mysql://containers-us-west-123.railway.app:6709/railway?useSSL=true&serverTimezone=UTC
```
*(Replace the host, port, and database name with the exact values from your Railway MySQL service)*

---

### Step 5.7: Get Your Live URL

1. Click on your app service in Railway
2. Go to the **"Settings"** tab
3. Under **"Domains"**, click **"Generate Domain"**
4. Railway gives you a URL like: `https://java-web-app-spring-production.up.railway.app`
5. Open this URL in your browser
6. **You should see your login page!** 🎉

Log in with your admin credentials. Your Student Portal is now live on the internet.

---

### Step 5.8: Verify Health Check

Visit: `https://your-app-name.up.railway.app/actuator/health`

You should see `"status": "UP"` and `"db": {"status": "UP"}` confirming the database is connected in the cloud.

---

### Step 5.9: The CI/CD Test — The Magic Moment

Now make a small change to your app. Open `students.html` and change the page title from `"Student List"` to `"Aptech Student Portal — Live!"`.

```bash
git add .
git commit -m "Update page title for live demo"
git push
```

Go to Railway's dashboard. Watch the **"Deployments"** section. Within 2–3 minutes, you will see a new deployment starting automatically. When it finishes, refresh your browser — the new title appears on the live site.

**This is CI/CD** — every `git push` automatically triggers a new deployment. You never need to manually upload files to a server.

---

## 📝 SESSION SUMMARY

### What We Covered

| Topic | Key Takeaway |
|---|---|
| **Cloud-Native** | Designed to run in the cloud — scalable, resilient, containerized |
| **Microservices** | Breaking one big app into small independent services |
| **12-Factor App** | The 12 rules for cloud-ready code. Most critical: store config in env variables |
| **Eureka** | Service Registry — lets services find each other without hardcoded addresses |
| **API Gateway** | Single entry point that routes requests to the right microservice |
| **Config Server** | Centralized configuration for all services |
| **Spring Actuator** | Health check endpoints (`/actuator/health`) that keep the cloud informed |
| **Docker** | Packages your app + Java into one portable "lunchbox" container |
| **Environment Variables** | `${DATABASE_URL}` — reads from system, not hardcoded in code |
| **Railway** | Cloud platform that connects to GitHub and auto-deploys your app |
| **CI/CD** | `git push` → Railway detects → builds → deploys → live URL updated |

---

### ❓ Check Your Understanding

1. What is the difference between a monolithic application and a cloud-native microservices application?
2. Why is `spring.datasource.url=jdbc:mysql://localhost:3306/aptech_db` a problem when deploying to the cloud?
3. What does the Actuator `/actuator/health` endpoint do? Why does the cloud platform care about it?
4. In your own words, what is a Docker container? Use a real-life analogy.
5. What is CI/CD? What triggers the automatic deployment on Railway?
6. If you have 3 copies of your Student Service running (for load balancing), why must you NOT store sessions or data in Java memory (`ArrayList` in the controller)?

---

> 👉 **Next Step:** [02_In_Class_Task.md](./02_In_Class_Task.md)
