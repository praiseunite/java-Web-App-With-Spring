# ✏️ Session 08 — In-Class Task
### *"Today your code goes from your bedroom to the entire world."*

---

> ⏱️ **Estimated Time:** 60–70 minutes
> 🎯 **Goal:** Deploy your secured Student Portal to Railway so it is accessible to anyone in the world with a browser.
> 📌 **Rule:** No step is optional. Each step depends on the previous one.

---

## ✅ Pre-Check
- [ ] My `spring-intro` project runs perfectly on localhost.
- [ ] MySQL data is persisting (students survive server restarts).
- [ ] Spring Security is working (login page, roles, CRUD).
- [ ] My code is pushed to GitHub.
- [ ] I have a GitHub account.
- [ ] I have a web browser open.

---

## 🔧 Step 1: Add Actuator Dependency (2 mins)

Open `pom.xml`. Add:
```xml
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-actuator</artifactId>
</dependency>
```

Reload Maven. Run your app. Visit `http://localhost:8080/actuator/health`. You should see:
```json
{"status": "UP"}
```
If you see that → ✅ Actuator works.

---

## 📄 Step 2: Update application.properties (5 mins)

Open `src/main/resources/application.properties`. **Replace ALL your database lines** with these:

```properties
# Database — reads from environment variables on the cloud
# Falls back to localhost defaults on your laptop
spring.datasource.url=${DATABASE_URL:jdbc:mysql://localhost:3306/aptech_db}
spring.datasource.username=${DATABASE_USERNAME:root}
spring.datasource.password=${DATABASE_PASSWORD:}
spring.datasource.driver-class-name=com.mysql.cj.jdbc.Driver

# JPA
spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=false

# Server port (Railway sets PORT automatically)
server.port=${PORT:8080}

# Actuator
management.endpoints.web.exposure.include=health,info
management.endpoint.health.show-details=always
```

Run your app again locally. Does it still work at `http://localhost:8080/students`? 
If yes → ✅ Environment variable fallbacks are working.

---

## 🐳 Step 3: Create the Dockerfile (5 mins)

1. In IntelliJ, right-click the **root of your project** (the very top folder, same level as `pom.xml`).
2. Select **New → File**.
3. Name it exactly: `Dockerfile` (capital D, no file extension).
4. Type this content:

```dockerfile
FROM eclipse-temurin:17-jdk-alpine AS build
WORKDIR /app
COPY mvnw .
COPY .mvn .mvn
COPY pom.xml .
RUN ./mvnw dependency:go-offline -B
COPY src src
RUN ./mvnw package -DskipTests

FROM eclipse-temurin:17-jre-alpine
WORKDIR /app
COPY --from=build /app/target/*.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
```

5. Save the file. Verify it appears at the same level as `pom.xml` in IntelliJ's project tree.

---

## 📤 Step 4: Push Everything to GitHub (3 mins)

Open your terminal (PowerShell or IntelliJ's built-in terminal):

```bash
git add .
git commit -m "Session 08: Add Actuator, Dockerfile, environment variable config"
git push
```

Go to `https://github.com/your-username/java-Web-App-With-Spring` in your browser. Verify:
- [ ] `Dockerfile` appears in the file list
- [ ] `application.properties` shows `${DATABASE_URL}` (not `localhost`)

---

## ☁️ Step 5: Create a Railway Account (5 mins)

1. Open a new browser tab: `https://railway.app`
2. Click **"Start a New Project"**
3. Click **"Login with GitHub"**
4. Authorize Railway to access your GitHub repositories
5. Railway takes you to an empty project dashboard

---

## 🗄️ Step 6: Add MySQL Database on Railway (5 mins)

1. In your Railway project, click **"+ New"**
2. Select **"Database"** → **"MySQL"**
3. Wait ~30 seconds for Railway to create the database
4. Click on the newly created MySQL service
5. Click the **"Variables"** tab
6. You will see a list of variables. **Write down or copy these values:**

| Railway Variable | Write it here (copy the actual value!) |
|---|---|
| `MYSQLHOST` | _________________________ |
| `MYSQLPORT` | _________________________ |
| `MYSQLDATABASE` | _________________________ |
| `MYSQLUSER` | _________________________ |
| `MYSQLPASSWORD` | _________________________ |

You will need these to build your `DATABASE_URL` in Step 8.

---

## 🚀 Step 7: Deploy Your App (5 mins)

1. In Railway, click **"+ New"** again
2. Select **"GitHub Repo"**
3. Find your `java-Web-App-With-Spring` repository
4. Click **"Deploy Now"**
5. Railway detects your `Dockerfile` and starts building
6. Click on the deployment to watch the build logs in real time
7. Wait 3–5 minutes for the first build

**While waiting, move to Step 8!**

---

## ⚙️ Step 8: Set Environment Variables (10 mins)

Your app is building but it will crash without the database connection. Set these now:

1. Click on your **app service** (not the MySQL service) in Railway
2. Go to the **"Variables"** tab
3. Click **"+ New Variable"** for each entry below:

Build your `DATABASE_URL` from the values you copied in Step 6:
```
jdbc:mysql://[MYSQLHOST]:[MYSQLPORT]/[MYSQLDATABASE]?useSSL=true&serverTimezone=UTC
```
Example: `jdbc:mysql://containers-us-west-42.railway.app:7291/railway?useSSL=true&serverTimezone=UTC`

| Variable Name | Value |
|---|---|
| `DATABASE_URL` | Your built JDBC URL (from above) |
| `DATABASE_USERNAME` | The `MYSQLUSER` value from Step 6 |
| `DATABASE_PASSWORD` | The `MYSQLPASSWORD` value from Step 6 |

4. After adding all three, Railway automatically triggers a new deployment.

---

## 🌍 Step 9: Get Your Live URL (2 mins)

1. Click on your app service
2. Go to **"Settings"** tab
3. Scroll down to **"Domains"**
4. Click **"Generate Domain"**
5. Your live URL appears — something like:
   `https://java-web-app-spring-production.up.railway.app`
6. Click it. Your login page should appear!

---

## 🧪 Step 10: Live Tests (10 mins)

Run through this checklist on the **live URL** (not localhost):

| Test | Expected Result |
|---|---|
| Visit `https://your-app.up.railway.app/students` | Redirected to login page ✅ |
| Login as alice / alice123 | See student list ✅ |
| As alice, try to click Delete | 403 Forbidden ✅ |
| Login as admin / admin789 | All buttons visible ✅ |
| Add a new student as admin | Student saved to Railway MySQL ✅ |
| Stop and restart... wait, you can't! | Railway runs it 24/7 for you ✅ |
| Visit `/actuator/health` | `{"status":"UP","components":{"db":{"status":"UP"}}}` ✅ |

---

## 🔄 Step 11: The CI/CD Demo (5 mins)

This is the power move:

1. In IntelliJ, open `students.html` and change the page heading from `"Student List"` to `"🌍 Aptech Portal — Live!"`
2. Save the file
3. Run these commands:
   ```bash
   git add .
   git commit -m "Update heading for live demo"
   git push
   ```
4. Immediately go to Railway's dashboard
5. Watch → A new deployment automatically starts! You didn't click anything.
6. After ~3 minutes, refresh your live URL → The new heading appears.

**Share your URL in the class WhatsApp group!** 🎉

---

## 🤔 Reflection Questions

1. Before today, your app only worked on your laptop. What specifically did we change to make it work on the cloud?
2. If you accidentally push your database password directly in `application.properties` to GitHub, what is the risk? What should you do immediately?
3. What would happen if Railway ran 3 copies of your app for load balancing, but one copy had a student list stored in Java memory that the others didn't have?
4. Why do we use `${DATABASE_URL:jdbc:mysql://localhost:3306/aptech_db}` (with the fallback default) instead of just `${DATABASE_URL}`?

---

> ✅ **Show your instructor:** Open your live Railway URL on your phone and show the Student Portal running on mobile.
>
> 👉 **Next:** [03_Assignment.md](./03_Assignment.md)
