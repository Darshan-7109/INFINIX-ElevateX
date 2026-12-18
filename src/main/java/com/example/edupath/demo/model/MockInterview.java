package com.example.edupath.demo.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "mock_interviews")
public class MockInterview {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "interview_id")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    @JsonIgnore
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "mentor_id")
    @JsonIgnore
    private User mentor;

    @NotBlank(message = "Interview title is required")
    @Size(max = 180)
    @Column(name = "title", nullable = false, length = 180)
    private String title;

    @Size(max = 100)
    @Column(name = "company_target", length = 100)
    private String companyTarget = "General Product";

    @Size(max = 40)
    @Column(name = "round_type", length = 40)
    private String roundType = "DSA_CODING";

    @Size(max = 100)
    @Column(name = "interviewer_name", length = 100)
    private String interviewerName = "Self Assessment";

    @Size(max = 40)
    @Column(name = "interviewer_type", length = 40)
    private String interviewerType = "PEER";

    @Min(0) @Max(100)
    @Column(name = "problem_solving_score", nullable = false)
    private Integer problemSolvingScore = 70;

    @Min(0) @Max(100)
    @Column(name = "code_quality_score", nullable = false)
    private Integer codeQualityScore = 70;

    @Min(0) @Max(100)
    @Column(name = "cs_fundamentals_score", nullable = false)
    private Integer csFundamentalsScore = 70;

    @Min(0) @Max(100)
    @Column(name = "communication_score", nullable = false)
    private Integer communicationScore = 70;

    @Min(0) @Max(100)
    @Column(name = "overall_score", nullable = false)
    private Integer overallScore = 70;

    @Size(max = 30)
    @Column(name = "outcome", length = 30)
    private String outcome = "BORDERLINE";

    @Column(name = "strengths", columnDefinition = "TEXT")
    private String strengths;

    @Column(name = "improvement_areas", columnDefinition = "TEXT")
    private String improvementAreas;

    @Column(name = "action_items", columnDefinition = "TEXT")
    private String actionItems;

    @Column(name = "verified_by_mentor", nullable = false)
    private Boolean verifiedByMentor = false;

    @Column(name = "interview_date", nullable = false)
    private LocalDate interviewDate;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    public MockInterview() {
    }

    public MockInterview(
            User user, User mentor, String title, String companyTarget, String roundType,
            String interviewerName, String interviewerType,
            int problemSolvingScore, int codeQualityScore, int csFundamentalsScore, int communicationScore,
            String strengths, String improvementAreas, String actionItems,
            boolean verifiedByMentor, LocalDate interviewDate
    ) {
        this.user = user;
        this.mentor = mentor;
        this.title = title;
        this.companyTarget = companyTarget != null ? companyTarget : "General";
        this.roundType = roundType != null ? roundType : "DSA_CODING";
        this.interviewerName = interviewerName;
        this.interviewerType = interviewerType != null ? interviewerType : "PEER";
        this.problemSolvingScore = clamp(problemSolvingScore);
        this.codeQualityScore = clamp(codeQualityScore);
        this.csFundamentalsScore = clamp(csFundamentalsScore);
        this.communicationScore = clamp(communicationScore);
        recomputeOverallAndOutcome();
        this.strengths = strengths;
        this.improvementAreas = improvementAreas;
        this.actionItems = actionItems;
        this.verifiedByMentor = verifiedByMentor;
        this.interviewDate = interviewDate != null ? interviewDate : LocalDate.now();
    }

    private int clamp(int v) {
        return Math.max(0, Math.min(100, v));
    }

    public void recomputeOverallAndOutcome() {
        int ps = problemSolvingScore != null ? problemSolvingScore : 0;
        int cq = codeQualityScore != null ? codeQualityScore : 0;
        int cs = csFundamentalsScore != null ? csFundamentalsScore : 0;
        int cm = communicationScore != null ? communicationScore : 0;
        this.overallScore = (int) Math.round(ps * 0.35 + cq * 0.25 + cs * 0.20 + cm * 0.20);
        if (this.overallScore >= 85) this.outcome = "STRONG_HIRE";
        else if (this.overallScore >= 72) this.outcome = "HIRE";
        else if (this.overallScore >= 58) this.outcome = "BORDERLINE";
        else this.outcome = "NEEDS_WORK";
    }

    @PrePersist
    protected void onCreate() {
        if (this.createdAt == null) this.createdAt = LocalDateTime.now();
        if (this.interviewDate == null) this.interviewDate = LocalDate.now();
        recomputeOverallAndOutcome();
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }
    public User getMentor() { return mentor; }
    public void setMentor(User mentor) { this.mentor = mentor; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getCompanyTarget() { return companyTarget; }
    public void setCompanyTarget(String companyTarget) { this.companyTarget = companyTarget; }
    public String getRoundType() { return roundType; }
    public void setRoundType(String roundType) { this.roundType = roundType; }
    public String getInterviewerName() { return interviewerName; }
    public void setInterviewerName(String interviewerName) { this.interviewerName = interviewerName; }
    public String getInterviewerType() { return interviewerType; }
    public void setInterviewerType(String interviewerType) { this.interviewerType = interviewerType; }
    public Integer getProblemSolvingScore() { return problemSolvingScore; }
    public void setProblemSolvingScore(Integer problemSolvingScore) { this.problemSolvingScore = problemSolvingScore; }
    public Integer getCodeQualityScore() { return codeQualityScore; }
    public void setCodeQualityScore(Integer codeQualityScore) { this.codeQualityScore = codeQualityScore; }
    public Integer getCsFundamentalsScore() { return csFundamentalsScore; }
    public void setCsFundamentalsScore(Integer csFundamentalsScore) { this.csFundamentalsScore = csFundamentalsScore; }
    public Integer getCommunicationScore() { return communicationScore; }
    public void setCommunicationScore(Integer communicationScore) { this.communicationScore = communicationScore; }
    public Integer getOverallScore() { return overallScore; }
    public void setOverallScore(Integer overallScore) { this.overallScore = overallScore; }
    public String getOutcome() { return outcome; }
    public void setOutcome(String outcome) { this.outcome = outcome; }
    public String getStrengths() { return strengths; }
    public void setStrengths(String strengths) { this.strengths = strengths; }
    public String getImprovementAreas() { return improvementAreas; }
    public void setImprovementAreas(String improvementAreas) { this.improvementAreas = improvementAreas; }
    public String getActionItems() { return actionItems; }
    public void setActionItems(String actionItems) { this.actionItems = actionItems; }
    public Boolean getVerifiedByMentor() { return verifiedByMentor; }
    public void setVerifiedByMentor(Boolean verifiedByMentor) { this.verifiedByMentor = verifiedByMentor; }
    public LocalDate getInterviewDate() { return interviewDate; }
    public void setInterviewDate(LocalDate interviewDate) { this.interviewDate = interviewDate; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
