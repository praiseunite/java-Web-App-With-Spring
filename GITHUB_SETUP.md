# 🐙 GitHub Setup Guide
### *"Saving your work to the cloud — so you never lose it"*

---

> This guide will help you push the course materials to GitHub so students can access them from anywhere.

---

## Step 1: Install Git

Download from: https://git-scm.com/download/win

During installation — use all default settings. Click Next until you reach Install.

**Verify it worked:**
```bash
git --version
# Expected: git version 2.xx.x
```

---

## Step 2: Configure Git with Your Identity

Open your Terminal (Command Prompt or PowerShell) and type:

```bash
git config --global user.name "Your Name"
git config --global user.email "your.email@example.com"
```

This is just a one-time setup. Git uses this to label your changes.

---

## Step 3: Create a GitHub Account

If you don't have one: https://github.com/signup

---

## Step 4: Create a New Repository on GitHub

1. Log into GitHub
2. Click the **"+"** button (top right) → **"New repository"**
3. Fill in:
   - **Repository name:** `spring-framework-course`
   - **Description:** `Aptech Spring Framework Course Materials`
   - **Visibility:** Public (so students can see it) or Private
   - Do NOT initialize with README (we already have one)
4. Click **"Create repository"**
5. Copy the repository URL (it looks like: `https://github.com/yourusername/spring-framework-course.git`)

---

## Step 5: Push Your Course Materials

Open Terminal and navigate to your project folder:

```bash
# Initialize git in the project folder
git init

# Add all files to staging
git add .

# Create your first commit (a save point)
git commit -m "Initial commit: Course structure + Session 01 complete"

# Connect to your GitHub repository (paste YOUR URL here)
git remote add origin https://github.com/yourusername/spring-framework-course.git

# Push to GitHub
git branch -M main
git push -u origin main
```

---

## Step 6: Verify It Worked

Open your browser, go to your GitHub repository URL, and you should see all the files there!

---

## Going Forward: How to Push New Sessions

After you add Session 2, Session 3, etc.:

```bash
git add .
git commit -m "Add Session 02: Spring MVC"
git push
```

That's it! Three commands to save and share your work.

---

## For Students: How to Download the Course Materials

Students can get all materials by running:

```bash
git clone https://github.com/yourusername/spring-framework-course.git
```

Or they can just download the ZIP from the GitHub page (click "Code" → "Download ZIP").
