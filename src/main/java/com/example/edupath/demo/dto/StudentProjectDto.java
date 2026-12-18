package com.example.edupath.demo.dto;

import com.example.edupath.demo.model.StudentProject;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;

public class StudentProjectDto {

    private Long id;

    @NotBlank(message = "Project title is required")
    @Size(max = 180)
    private String title;

    private String summary;

    @Size(max = 300)
    private String techStack;

    private String category;
    private String status;

    @Size(max = 255)
    private String githubUrl;

    @Size(max = 255)
    private String liveUrl;

    @Size(max = 300)
    private String impactMetric;

    private Boolean hasReadme;
    private Boolean isDeployed;
    private Boolean hasTests;
    private Boolean hasArchitectureDoc;
    private int readinessScore;
    private LocalDateTime updatedAt;

    public StudentProjectDto() {
    }

    public static StudentProjectDto fromEntity(StudentProject p) {
        StudentProjectDto dto = new StudentProjectDto();
        dto.setId(p.getId());
        dto.setTitle(p.getTitle());
        dto.setSummary(p.getSummary());
        dto.setTechStack(p.getTechStack());
        dto.setCategory(p.getCategory());
        dto.setStatus(p.getStatus());
        dto.setGithubUrl(p.getGithubUrl());
        dto.setLiveUrl(p.getLiveUrl());
        dto.setImpactMetric(p.getImpactMetric());
        dto.setHasReadme(p.getHasReadme());
        dto.setIsDeployed(p.getIsDeployed());
        dto.setHasTests(p.getHasTests());
        dto.setHasArchitectureDoc(p.getHasArchitectureDoc());
        dto.setReadinessScore(p.calculateReadinessScore());
        dto.setUpdatedAt(p.getUpdatedAt());
        return dto;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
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
    public int getReadinessScore() { return readinessScore; }
    public void setReadinessScore(int readinessScore) { this.readinessScore = readinessScore; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}
