# 🌍 Part 3: Frontend Deployment Guide
### *"Going Live."*

Once your Spring Boot backend is successfully deployed to Railway and your database is populated, you must deploy the frontend so the world can use it.

We will use **Vercel**, the industry standard for hosting decoupled frontend applications.

---

## Step 1: Connect Frontend to Backend

1. Open the `script.js` file inside the `Frontend_Template` folder.
2. Find the very first line of code:
   `const BACKEND_URL = "http://localhost:8080";`
3. Change it to your live Railway backend URL.
   `const BACKEND_URL = "https://your-app-name.up.railway.app";`
4. Make sure there is **no trailing slash** (`/`) at the end of the URL.

---

## Step 2: Push to GitHub

Vercel deploys code directly from GitHub, exactly like Railway does.

1. Open your GitHub account.
2. Create a brand new repository called `techmeetup-frontend`.
3. Upload the three frontend files (`index.html`, `style.css`, `script.js`) into this repository.
4. Commit your changes.

---

## Step 3: Deploy to Vercel

1. Go to [https://vercel.com](https://vercel.com) and create a free account using your GitHub login.
2. Click **"Add New Project"**.
3. In the "Import Git Repository" section, you should see your `techmeetup-frontend` repository.
4. Click **"Import"**.
5. You don't need to change any settings. Just click **"Deploy"**.

Vercel will take about 10 seconds to deploy your site. 
When it is done, it will give you a public URL (e.g., `https://techmeetup-frontend.vercel.app`).

---

## Step 4: The Final Test

1. Click on your new Vercel URL.
2. The page should load instantly.
3. Because you correctly added `@CrossOrigin` to your Spring Boot API, your browser will successfully reach out to Railway, fetch your MySQL data, and display the events on the screen.
4. Click "Register Now" on an event. The ticket count should drop immediately.

**🎉 Congratulations! You have built and deployed a modern, decoupled, full-stack application.**

Share your Vercel link with your friends and family on your phone. It is live for the world to see!
