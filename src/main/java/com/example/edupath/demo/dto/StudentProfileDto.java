package com.example.edupath.demo.dto;

import com.example.edupath.demo.model.Role;
import com.example.edupath.demo.model.StudentProfile;
import com.example.edupath.demo.model.User;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;

public class StudentProfileDto {

    private Long userId;
    private String regNo;

    @Size(max = 100)
    private String name;

    private String email;
    private Role role;

    @Size(max = 120)
    private String department;

    @Min(1) @Max(8)
    private Integer currentSemester;

    @Min(2020) @Max(2035)
    private Integer graduationYear;

    @DecimalMin("0.0") @DecimalMax("10.0")
    private Double cgpa;

    @Size(max = 120)
    private String targetRole;

    @Size(max = 250)
    private String targetCompanies;

    @Size(max = 60)
    private String preferredLanguage;

    @Size(max = 255)
    private String githubUrl;

    @Size(max = 120)
    private String leetcodeHandle;

    @Size(max = 255)
    private String linkedinUrl;

    @Size(max = 255)
    private String resumeUrl;

    @DecimalMin("0.5") @DecimalMax("16.0")
    private Double dailyStudyHoursGoal;

    private String bio;
    private boolean profileCompleted;
    private LocalDateTime updatedAt;

    public StudentProfileDto() {
    }

    public static StudentProfileDto fromEntities(User user, StudentProfile profile) {
        StudentProfileDto dto = new StudentProfileDto();
        dto.setUserId(user.getId());
        dto.setRegNo(user.getRegNo());
        dto.setName(user.getName());
        dto.setEmail(user.getEmail());
        dto.setRole(user.getRole());
        if (profile != null) {
            dto.setDepartment(profile.getDepartment());
            dto.setCurrentSemester(profile.getCurrentSemester());
            dto.setGraduationYear(profile.getGraduationYear());
            dto.setCgpa(profile.getCgpa());
            dto.setTargetRole(profile.getTargetRole());
            dto.setTargetCompanies(profile.getTargetCompanies());
            dto.setPreferredLanguage(profile.getPreferredLanguage());
            dto.setGithubUrl(profile.getGithubUrl());
            dto.setLeetcodeHandle(profile.getLeetcodeHandle());
            dto.setLinkedinUrl(profile.getLinkedinUrl());
            dto.setResumeUrl(profile.getResumeUrl());
            dto.setDailyStudyHoursGoal(profile.getDailyStudyHoursGoal());
            dto.setBio(profile.getBio());
            dto.setProfileCompleted(hasFilledProfile(profile));
            dto.setUpdatedAt(profile.getUpdatedAt());
        }
        return dto;
    }

    public static boolean hasFilledProfile(StudentProfile p) {
        if (p == null) return false;
        return (p.getDepartment() != null && !p.getDepartment().isBlank())
                || p.getCurrentSemester() != null
                || p.getCgpa() != null
                || (p.getTargetRole() != null && !p.getTargetRole().isBlank());
    }

    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }
    public String getRegNo() { return regNo; }
    public void setRegNo(String regNo) { this.regNo = regNo; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public Role getRole() { return role; }
    public void setRole(Role role) { this.role = role; }
    public String getDepartment() { return department; }
    public void setDepartment(String department) { this.department = department; }
    public Integer getCurrentSemester() { return currentSemester; }
    public void setCurrentSemester(Integer currentSemester) { this.currentSemester = currentSemester; }
    public Integer getGraduationYear() { return graduationYear; }
    public void setGraduationYear(Integer graduationYear) { this.graduationYear = graduationYear; }
    public Double getCgpa() { return cgpa; }
    public void setCgpa(Double cgpa) { this.cgpa = cgpa; }
    public String getTargetRole() { return targetRole; }
    public void setTargetRole(String targetRole) { this.targetRole = targetRole; }
    public String getTargetCompanies() { return targetCompanies; }
    public void setTargetCompanies(String targetCompanies) { this.targetCompanies = targetCompanies; }
    public String getPreferredLanguage() { return preferredLanguage; }
    public void setPreferredLanguage(String preferredLanguage) { this.preferredLanguage = preferredLanguage; }
    public String getGithubUrl() { return githubUrl; }
    public void setGithubUrl(String githubUrl) { this.githubUrl = githubUrl; }
    public String getLeetcodeHandle() { return leetcodeHandle; }
    public void setLeetcodeHandle(String leetcodeHandle) { this.leetcodeHandle = leetcodeHandle; }
    public String getLinkedinUrl() { return linkedinUrl; }
    public void setLinkedinUrl(String linkedinUrl) { this.linkedinUrl = linkedinUrl; }
    public String getResumeUrl() { return resumeUrl; }
    public void setResumeUrl(String resumeUrl) { this.resumeUrl = resumeUrl; }
    public Double getDailyStudyHoursGoal() { return dailyStudyHoursGoal; }
    public void setDailyStudyHoursGoal(Double dailyStudyHoursGoal) { this.dailyStudyHoursGoal = dailyStudyHoursGoal; }
    public String getBio() { return bio; }
    public void setBio(String bio) { this.bio = bio; }
    public boolean isProfileCompleted() { return profileCompleted; }
    public void setProfileCompleted(boolean profileCompleted) { this.profileCompleted = profileCompleted; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}
