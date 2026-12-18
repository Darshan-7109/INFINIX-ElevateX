package com.example.edupath.demo.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;
import org.springframework.data.domain.Persistable;

import java.time.LocalDateTime;

@Entity
@Table(name = "student_profiles")
public class StudentProfile implements Persistable<Long> {

    @Id
    @Column(name = "student_id")
    private Long studentId;

    @OneToOne(fetch = FetchType.LAZY)
    @MapsId
    @JoinColumn(name = "student_id")
    @JsonIgnore
    private User user;

    @Size(max = 120)
    @Column(name = "department", length = 120)
    private String department;

    @Min(1)
    @Max(8)
    @Column(name = "current_semester")
    private Integer currentSemester;

    @Min(2020)
    @Max(2035)
    @Column(name = "graduation_year")
    private Integer graduationYear;

    @DecimalMin("0.0")
    @DecimalMax("10.0")
    @Column(name = "cgpa")
    private Double cgpa;

    @Size(max = 120)
    @Column(name = "target_role", length = 120)
    private String targetRole;

    @Size(max = 250)
    @Column(name = "target_companies", length = 250)
    private String targetCompanies;

    @Size(max = 60)
    @Column(name = "preferred_language", length = 60)
    private String preferredLanguage;

    @Size(max = 255)
    @Column(name = "github_url", length = 255)
    private String githubUrl;

    @Size(max = 120)
    @Column(name = "leetcode_handle", length = 120)
    private String leetcodeHandle;

    @Size(max = 255)
    @Column(name = "linkedin_url", length = 255)
    private String linkedinUrl;

    @Size(max = 255)
    @Column(name = "resume_url", length = 255)
    private String resumeUrl;

    @DecimalMin("0.5")
    @DecimalMax("16.0")
    @Column(name = "daily_study_hours_goal")
    private Double dailyStudyHoursGoal;

    @Column(name = "bio", columnDefinition = "TEXT")
    private String bio;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @Transient
    private boolean isNewEntity = true;

    public StudentProfile() {
    }

    public StudentProfile(User user) {
        this.user = user;
        this.studentId = user != null ? user.getId() : null;
        this.isNewEntity = true;
    }

    @Override
    public Long getId() {
        return studentId;
    }

    @Override
    public boolean isNew() {
        return isNewEntity;
    }

    @PostPersist
    @PostLoad
    void markNotNew() {
        this.isNewEntity = false;
    }

    @PrePersist
    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }

    public Long getStudentId() {
        return studentId;
    }

    public void setStudentId(Long studentId) {
        this.studentId = studentId;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public String getDepartment() {
        return department;
    }

    public void setDepartment(String department) {
        this.department = department;
    }

    public Integer getCurrentSemester() {
        return currentSemester;
    }

    public void setCurrentSemester(Integer currentSemester) {
        this.currentSemester = currentSemester;
    }

    public Integer getGraduationYear() {
        return graduationYear;
    }

    public void setGraduationYear(Integer graduationYear) {
        this.graduationYear = graduationYear;
    }

    public Double getCgpa() {
        return cgpa;
    }

    public void setCgpa(Double cgpa) {
        this.cgpa = cgpa;
    }

    public String getTargetRole() {
        return targetRole;
    }

    public void setTargetRole(String targetRole) {
        this.targetRole = targetRole;
    }

    public String getTargetCompanies() {
        return targetCompanies;
    }

    public void setTargetCompanies(String targetCompanies) {
        this.targetCompanies = targetCompanies;
    }

    public String getPreferredLanguage() {
        return preferredLanguage;
    }

    public void setPreferredLanguage(String preferredLanguage) {
        this.preferredLanguage = preferredLanguage;
    }

    public String getGithubUrl() {
        return githubUrl;
    }

    public void setGithubUrl(String githubUrl) {
        this.githubUrl = githubUrl;
    }

    public String getLeetcodeHandle() {
        return leetcodeHandle;
    }

    public void setLeetcodeHandle(String leetcodeHandle) {
        this.leetcodeHandle = leetcodeHandle;
    }

    public String getLinkedinUrl() {
        return linkedinUrl;
    }

    public void setLinkedinUrl(String linkedinUrl) {
        this.linkedinUrl = linkedinUrl;
    }

    public String getResumeUrl() {
        return resumeUrl;
    }

    public void setResumeUrl(String resumeUrl) {
        this.resumeUrl = resumeUrl;
    }

    public Double getDailyStudyHoursGoal() {
        return dailyStudyHoursGoal;
    }

    public void setDailyStudyHoursGoal(Double dailyStudyHoursGoal) {
        this.dailyStudyHoursGoal = dailyStudyHoursGoal;
    }

    public String getBio() {
        return bio;
    }

    public void setBio(String bio) {
        this.bio = bio;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
}
