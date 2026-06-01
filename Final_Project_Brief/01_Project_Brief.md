# 🚀 Real-Life Project: "TechMeetup" Event Registration System
### *"Building a Decoupled Full-Stack Application."*

---

> 🎯 **Project Goal:** Build a fully decoupled application where the Frontend and Backend are hosted on completely different cloud platforms.

---

## 🏛️ The Architecture: Decoupled Full-Stack

Up until now, you have been building **Server-Side Rendered (SSR)** applications. Spring Boot generated the HTML using Thymeleaf and sent the finished webpage to the user.

In the real world, 90% of applications are **Decoupled**. 
- The **Frontend** (HTML/CSS/JS) is built separately and hosted on a global Content Delivery Network (CDN) like Vercel or Netlify.
- The **Backend** (Spring Boot Java) is hosted on a server like Railway.
- They communicate *exclusively* by sending JSON data back and forth over the public internet.

![Decoupled Architecture](./Assets/decoupled_project_architecture.png)

---

## 📋 The Project: "TechMeetup"

You have been hired to build an event registration system for a local tech conference.

### 1. Your Job: The Backend Developer
You must build a Spring Boot REST API that:
1. Connects to a MySQL database on Railway.
2. Exposes an endpoint to fetch a list of all upcoming events.
3. Exposes an endpoint to allow a user to register for an event (which decreases the "available tickets" count by 1).
4. Configures **CORS** (Cross-Origin Resource Sharing) so the Vercel frontend is legally allowed to talk to your Railway backend.

*(See `02_Backend_API_Spec.md` for exact instructions).*

### 2. The Provided Code: The Frontend
We have already written the Frontend HTML, CSS, and Vanilla JavaScript for you. It is located in the `Frontend_Template` folder.
Your job is to:
1. Open the `script.js` file.
2. Change the `BACKEND_URL` variable to point to your live Railway API.
3. Deploy the frontend code to Vercel or Netlify.

*(See `03_Deployment_Guide.md` for exact instructions).*

---

## 🌟 Why this matters

When you successfully finish this project, you will have a live, public URL (e.g., `https://techmeetup.vercel.app`). You can send this link to your friends, family, or potential employers. 

When they click "Register" on the website, their browser will make a live network request to your Java application running on Railway, which will update your MySQL database in real-time.

**This is how real web applications are built.** Let's get started.

> 👉 **Next:** [02_Backend_API_Spec.md](./02_Backend_API_Spec.md)
