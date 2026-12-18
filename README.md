# ElevateX

**Prepare Smarter. Progress Measurably. Get Career-Ready.**

ElevateX is a centralized **Placement Preparation & Progress Tracking Platform** built with Java, Spring Boot, Spring Data JPA, Spring Security (JWT), and interactive SVG analytics — combining measurable preparation tracking across DSA, projects, mock interviews, aptitude, and personal goals with closed-loop Senior & Alumni mentorship.

---

## Core Functional Modules

1. **Student Profile Management** (`/api/v1/profile/me`): Academic details (Register No, department, semester, graduation year, CGPA), target roles/companies, preferred coding language, study-hour goal, GitHub/LeetCode/LinkedIn/Resume links.
2. **DSA Problem-Solving Tracker** (`/api/v1/dsa`): Logs problems with platform, URL, topic, difficulty, solve time, attempts, confidence (1–5), pattern notes, and **Spaced Revision Radar** flagging.
3. **Topic-Wise Coding Progress** (`/api/v1/dsa/topics`, `/api/v1/dsa/topic-targets/{topic}`): Tracks mastery %, Easy/Medium/Hard breakdown, solve speed, revision backlog, and Strong/Developing/Weak status across all 10 core placement DSA topics.
4. **Project & Technical Skill Management** (`/api/v1/projects`, `/api/v1/skills`): Scores projects on 4 engineering proof signals (README, Live Deployment, Automated Tests, Architecture/Impact Metrics) and automatically cross-verifies which technical skills are project-backed vs theory-only.
5. **Mock Interview Score Tracking** (`/api/v1/mock-interviews`, `/api/v1/mock-interviews/mentor-evaluate`): Tracks 4 weighted rubrics (`Problem Solving`, `Code Quality`, `CS Fundamentals`, `Communication`), score trajectory, and **Mentor-Verified Mock Evaluations** submitted directly by Seniors/Alumni.
6. **Aptitude Performance Tracking** (`/api/v1/aptitude`): Tracks Quantitative, Logical Reasoning, Verbal Ability, and CS Core MCQ accuracy and speed (Q/min) against a 75% campus OA cutoff.
7. **Personal Goal Setting & Prerequisite Career DAG** (`/api/v1/goals`, `/api/v1/roadmaps`): Supports both manual SMART goals and **Auto-Synced Goals** (`DSA_SOLVED_TOTAL`, `DP_SOLVED`, `GRAPHS_SOLVED`, `PROJECTS_READY`, `MOCK_AVG_SCORE`, `APTITUDE_AVG_ACCURACY`) plus an interactive clickable prerequisite career roadmap graph.
8. **Progress Analytics & Visual Dashboards** (`/api/v1/analytics/dashboard`): Computes the composite **0–100 Placement Readiness Index (PRI)**, 14-day preparation momentum, 4-axis rubric radar, and the **Closed-Loop Weak-Area Diagnostic Engine**.

---

## What Makes It Unique

- **Closed-Loop Analytics-to-Mentorship:** When diagnostics detect a bottleneck (e.g., low Dynamic Programming mastery, weak Communication rubric, or <75% Quantitative accuracy), the platform automatically recommends the matching Senior Playbook and offers a 1-click pre-filled **"Ask Senior Mentor"** prompt carrying the student's live metrics.
- **Dual-Role Verified Mock Evaluations:** Seniors and Alumni (`SENIOR` / `ALUMNI`) log in to the Mentor Console (`/senior.html`) and submit verified mock interview scorecards for students by Register Number, updating the student's analytics radar immediately.
- **Spaced Revision Radar & Anti-Tutorial-Clone Project Proof:** Goes beyond raw counts by measuring problem confidence, solve time, and tangible project proof artifacts.

---

## Technology Stack

- **Backend:** Java 21+, Spring Boot 4.1.1, Spring Data JPA, Hibernate ORM, Spring Security (HMAC-SHA256 JWT + BCrypt)
- **Database:** H2 In-Memory (zero-config local run) & MySQL 8.x (`schema-mysql.sql`, 15 tables)
- **Frontend:** HTML5, CSS3, ES6+ JavaScript, custom interactive SVG charts & prerequisite DAG

---

## Quick Start (Zero-Config H2)

```powershell
.\mvnw.cmd spring-boot:run
```

Open `http://localhost:8080` and click **Sign In** (`/login.html`) with 1-click demo accounts:

| Role | Register No | Email | Password | Experience |
| :--- | :--- | :--- | :--- | :--- |
| Student (`JUNIOR`) | `23CS101` | `vignesh@elevatex.edu` | `password123` | Pre-seeded 8-module Placement OS |
| Senior (`SENIOR`) | `21CS010` | `aravind@elevatex.edu` | `password123` | Q&A queue, Mock Evaluator, Playbooks |
| Alumni (`ALUMNI`) | `19CS002` | `deepa@amazon.com` | `password123` | Verified Amazon SDE mentor |
| Admin (`ADMIN`) | `ADM001` | `admin@elevatex.edu` | `admin123` | Full administrative access |
