package com.example.edupath.demo.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;

@Entity
@Table(name = "student_projects")
public class StudentProject {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "project_id")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    @JsonIgnore
    private User user;

    @NotBlank(message = "Project title is required")
    @Size(max = 180)
    @Column(name = "title", nullable = false, length = 180)
    private String title;

    @Column(name = "summary", columnDefinition = "TEXT")
    private String summary;

    @Size(max = 300)
    @Column(name = "tech_stack", length = 300)
    private String techStack;

    @Size(max = 40)
    @Column(name = "category", length = 40)
    private String category = "FULL_STACK";

    @Size(max = 30)
    @Column(name = "status", length = 30)
    private String status = "IN_PROGRESS";

    @Size(max = 255)
    @Column(name = "github_url", length = 255)
    private String githubUrl;

    @Size(max = 255)
    @Column(name = "live_url", length = 255)
    private String liveUrl;

    @Size(max = 300)
    @Column(name = "impact_metric", length = 300)
    private String impactMetric;

    @Column(name = "has_readme", nullable = false)
    private Boolean hasReadme = false;

    @Column(name = "is_deployed", nullable = false)
    private Boolean isDeployed = false;

    @Column(name = "has_tests", nullable = false)
    private Boolean hasTests = false;

    @Column(name = "has_architecture_doc", nullable = false)
    private Boolean hasArchitectureDoc = false;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    public StudentProject() {
    }

    public StudentProject(
            User user, String title, String summary, String techStack, String category,
            String status, String githubUrl, String liveUrl, String impactMetric,
            boolean hasReadme, boolean isDeployed, boolean hasTests, boolean hasArchitectureDoc
    ) {
        this.user = user;
        this.title = title;
        this.summary = summary;
        this.techStack = techStack;
        this.category = category != null ? category : "FULL_STACK";
        this.status = status != null ? status : "IN_PROGRESS";
        this.githubUrl = githubUrl;
        this.liveUrl = liveUrl;
        this.impactMetric = impactMetric;
        this.hasReadme = hasReadme;
        this.isDeployed = isDeployed;
        this.hasTests = hasTests;
        this.hasArchitectureDoc = hasArchitectureDoc;
    }

    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }

    public int calculateReadinessScore() {
        int score = 0;
        if ("COMPLETED".equalsIgnoreCase(status) || "DEPLOYED".equalsIgnoreCase(status)) score += 25;
        else if ("IN_PROGRESS".equalsIgnoreCase(status)) score += 10;
        if (githubUrl != null && !githubUrl.isBlank()) score += 15;
        if (Boolean.TRUE.equals(hasReadme)) score += 15;
        if (Boolean.TRUE.equals(isDeployed) || (liveUrl != null && !liveUrl.isBlank())) score += 15;
        if (Boolean.TRUE.equals(hasTests)) score += 15;
        if (Boolean.TRUE.equals(hasArchitectureDoc) || (impactMetric != null && !impactMetric.isBlank())) score += 15;
        return Math.min(100, score);
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getSummary() { return summary; }
    public void setSummary(String summary) { this.summary = summary; }
    public String getTechStack() { return techStack; }
    public void setTechStack(String techStack) { this.techStack = techStack; }
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getGithubUrl() { return githubUrl; }
    public void setGithubUrl(String githubUrl) { this.githubUrl = githubUrl; }
    public String getLiveUrl() { return liveUrl; }
    public void setLiveUrl(String liveUrl) { this.liveUrl = liveUrl; }
    public String getImpactMetric() { return impactMetric; }
    public void setImpactMetric(String impactMetric) { this.impactMetric = impactMetric; }
    public Boolean getHasReadme() { return hasReadme; }
    public void setHasReadme(Boolean hasReadme) { this.hasReadme = hasReadme; }
    public Boolean getIsDeployed() { return isDeployed; }
    public void setIsDeployed(Boolean isDeployed) { this.isDeployed = isDeployed; }
    public Boolean getHasTests() { return hasTests; }
    public void setHasTests(Boolean hasTests) { this.hasTests = hasTests; }
    public Boolean getHasArchitectureDoc() { return hasArchitectureDoc; }
    public void setHasArchitectureDoc(Boolean hasArchitectureDoc) { this.hasArchitectureDoc = hasArchitectureDoc; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}
