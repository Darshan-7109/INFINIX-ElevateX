-- ==========================================================
-- ElevateX — Placement Preparation & Progress Tracking Platform
-- Complete 14-Table Relational Schema (MySQL 8.x / H2 compatible)
-- Database: edupath_db
-- ==========================================================

CREATE DATABASE IF NOT EXISTS edupath_db;
USE edupath_db;

-- 1. Users and Roles
CREATE TABLE IF NOT EXISTS users (
    user_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    reg_no VARCHAR(30) UNIQUE,
    name VARCHAR(100) NOT NULL,
    email VARCHAR(150) NOT NULL UNIQUE,
    hashed_password VARCHAR(255) NOT NULL,
    role VARCHAR(20) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 2. Student Placement Profiles (Shared PK with users)
CREATE TABLE IF NOT EXISTS student_profiles (
    student_id BIGINT PRIMARY KEY,
    department VARCHAR(120),
    current_semester INT,
    graduation_year INT,
    cgpa DOUBLE,
    target_role VARCHAR(120),
    target_companies VARCHAR(250),
    preferred_language VARCHAR(60),
    github_url VARCHAR(255),
    leetcode_handle VARCHAR(120),
    linkedin_url VARCHAR(255),
    resume_url VARCHAR(255),
    daily_study_hours_goal DOUBLE,
    bio TEXT,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_student_profile_user FOREIGN KEY (student_id) REFERENCES users(user_id) ON DELETE CASCADE
);

-- 3. DSA Problem-Solving Tracker
CREATE TABLE IF NOT EXISTS dsa_problems (
    problem_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    title VARCHAR(200) NOT NULL,
    platform VARCHAR(30) NOT NULL,
    problem_url VARCHAR(300),
    topic VARCHAR(50) NOT NULL,
    difficulty VARCHAR(20) NOT NULL,
    status VARCHAR(30) NOT NULL,
    solve_time_minutes INT,
    attempts_count INT,
    confidence_level INT,
    needs_revision BOOLEAN NOT NULL DEFAULT FALSE,
    key_takeaway TEXT,
    solved_date DATE NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_dsa_user FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE
);

-- 5. Topic-Wise Coding Targets
CREATE TABLE IF NOT EXISTS dsa_topic_targets (
    target_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    topic VARCHAR(50) NOT NULL,
    target_count INT NOT NULL,
    UNIQUE KEY uk_user_topic (user_id, topic),
    CONSTRAINT fk_target_user FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE
);

-- 6. Student Portfolio Projects
CREATE TABLE IF NOT EXISTS student_projects (
    project_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    title VARCHAR(180) NOT NULL,
    summary TEXT,
    tech_stack VARCHAR(300),
    category VARCHAR(40),
    status VARCHAR(30),
    github_url VARCHAR(255),
    live_url VARCHAR(255),
    impact_metric VARCHAR(300),
    has_readme BOOLEAN NOT NULL DEFAULT FALSE,
    is_deployed BOOLEAN NOT NULL DEFAULT FALSE,
    has_tests BOOLEAN NOT NULL DEFAULT FALSE,
    has_architecture_doc BOOLEAN NOT NULL DEFAULT FALSE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_project_user FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE
);

-- 7. Technical Skills Matrix
CREATE TABLE IF NOT EXISTS technical_skills (
    skill_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    skill_name VARCHAR(100) NOT NULL,
    category VARCHAR(40),
    proficiency INT NOT NULL,
    target_proficiency INT NOT NULL,
    last_practiced_date DATE,
    notes VARCHAR(255),
    CONSTRAINT fk_skill_user FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE
);

-- 8. Mock Interview Score & Rubric Tracking
CREATE TABLE IF NOT EXISTS mock_interviews (
    interview_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    mentor_id BIGINT,
    title VARCHAR(180) NOT NULL,
    company_target VARCHAR(100),
    round_type VARCHAR(40),
    interviewer_name VARCHAR(100),
    interviewer_type VARCHAR(40),
    problem_solving_score INT NOT NULL,
    code_quality_score INT NOT NULL,
    cs_fundamentals_score INT NOT NULL,
    communication_score INT NOT NULL,
    overall_score INT NOT NULL,
    outcome VARCHAR(30),
    strengths TEXT,
    improvement_areas TEXT,
    action_items TEXT,
    verified_by_mentor BOOLEAN NOT NULL DEFAULT FALSE,
    interview_date DATE NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_mock_student FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE,
    CONSTRAINT fk_mock_mentor FOREIGN KEY (mentor_id) REFERENCES users(user_id) ON DELETE SET NULL
);

-- 9. Aptitude & OA Performance Tracking
CREATE TABLE IF NOT EXISTS aptitude_records (
    aptitude_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    test_name VARCHAR(180) NOT NULL,
    category VARCHAR(40) NOT NULL,
    sub_topic VARCHAR(120),
    total_questions INT NOT NULL,
    correct_answers INT NOT NULL,
    time_taken_minutes INT NOT NULL,
    time_limit_minutes INT,
    weak_topics_notes TEXT,
    attempted_date DATE NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_aptitude_user FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE
);

-- 10. Personal SMART Preparation Goals
CREATE TABLE IF NOT EXISTS preparation_goals (
    goal_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    title VARCHAR(180) NOT NULL,
    category VARCHAR(40) NOT NULL,
    target_value INT NOT NULL,
    current_value INT NOT NULL,
    unit VARCHAR(30),
    priority VARCHAR(20),
    status VARCHAR(20),
    auto_sync_key VARCHAR(50),
    deadline_date DATE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_goal_user FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE
);

-- 10. Student Preparation Guides & Playbooks
CREATE TABLE IF NOT EXISTS playbook_posts (
    post_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    author_id BIGINT NOT NULL,
    title VARCHAR(200) NOT NULL,
    markdown_content TEXT,
    category VARCHAR(40),
    status VARCHAR(20) DEFAULT 'PUBLISHED',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_playbook_author FOREIGN KEY (author_id) REFERENCES users(user_id) ON DELETE CASCADE
);

-- 11-12. Public Peer Student Q&A Forum
CREATE TABLE IF NOT EXISTS questions (
    question_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    author_id BIGINT NOT NULL,
    title VARCHAR(200) NOT NULL,
    question_body TEXT NOT NULL,
    category VARCHAR(40),
    is_public BOOLEAN NOT NULL DEFAULT TRUE,
    status VARCHAR(20) NOT NULL DEFAULT 'OPEN',
    answered_at TIMESTAMP NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_questions_author FOREIGN KEY (author_id) REFERENCES users(user_id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS answers (
    answer_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    question_id BIGINT NOT NULL,
    author_id BIGINT NOT NULL,
    answer_body TEXT NOT NULL,
    is_verified_answer BOOLEAN DEFAULT FALSE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_answers_question FOREIGN KEY (question_id) REFERENCES questions(question_id) ON DELETE CASCADE,
    CONSTRAINT fk_answers_author FOREIGN KEY (author_id) REFERENCES users(user_id) ON DELETE CASCADE
);

-- 14-15. Career Roadmaps & Prerequisite Dependency Graph
CREATE TABLE IF NOT EXISTS roadmaps (
    roadmap_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    goal VARCHAR(255),
    title VARCHAR(200),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_roadmaps_user FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS roadmap_nodes (
    node_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    roadmap_id BIGINT NOT NULL,
    title VARCHAR(200) NOT NULL,
    description TEXT,
    semester INT,
    sequence_order INT DEFAULT 0,
    completed BOOLEAN NOT NULL DEFAULT FALSE,
    CONSTRAINT fk_nodes_roadmap FOREIGN KEY (roadmap_id) REFERENCES roadmaps(roadmap_id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS roadmap_edges (
    source_node_id BIGINT NOT NULL,
    target_node_id BIGINT NOT NULL,
    PRIMARY KEY (source_node_id, target_node_id),
    CONSTRAINT fk_edges_source FOREIGN KEY (source_node_id) REFERENCES roadmap_nodes(node_id) ON DELETE CASCADE,
    CONSTRAINT fk_edges_target FOREIGN KEY (target_node_id) REFERENCES roadmap_nodes(node_id) ON DELETE CASCADE
);
