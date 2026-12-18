package com.example.edupath.demo.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "dsa_problems")
public class DsaProblem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "problem_id")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    @JsonIgnore
    private User user;

    @NotBlank(message = "Problem title is required")
    @Size(max = 200)
    @Column(name = "title", nullable = false, length = 200)
    private String title;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "platform", nullable = false, length = 30)
    private PracticePlatform platform = PracticePlatform.LEETCODE;

    @Size(max = 300)
    @Column(name = "problem_url", length = 300)
    private String problemUrl;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "topic", nullable = false, length = 50)
    private DsaTopic topic;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "difficulty", nullable = false, length = 20)
    private DifficultyLevel difficulty = DifficultyLevel.MEDIUM;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 30)
    private ProblemStatus status = ProblemStatus.SOLVED;

    @Min(1)
    @Max(360)
    @Column(name = "solve_time_minutes")
    private Integer solveTimeMinutes = 25;

    @Min(1)
    @Max(50)
    @Column(name = "attempts_count")
    private Integer attemptsCount = 1;

    @Min(1)
    @Max(5)
    @Column(name = "confidence_level")
    private Integer confidenceLevel = 4;

    @Column(name = "needs_revision", nullable = false)
    private Boolean needsRevision = false;

    @Column(name = "key_takeaway", columnDefinition = "TEXT")
    private String keyTakeaway;

    @Column(name = "solved_date", nullable = false)
    private LocalDate solvedDate;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    public DsaProblem() {
    }

    public DsaProblem(
            User user,
            String title,
            PracticePlatform platform,
            String problemUrl,
            DsaTopic topic,
            DifficultyLevel difficulty,
            ProblemStatus status,
            Integer solveTimeMinutes,
            Integer attemptsCount,
            Integer confidenceLevel,
            Boolean needsRevision,
            String keyTakeaway,
            LocalDate solvedDate
    ) {
        this.user = user;
        this.title = title;
        this.platform = platform != null ? platform : PracticePlatform.LEETCODE;
        this.problemUrl = problemUrl;
        this.topic = topic;
        this.difficulty = difficulty != null ? difficulty : DifficultyLevel.MEDIUM;
        this.status = status != null ? status : ProblemStatus.SOLVED;
        this.solveTimeMinutes = solveTimeMinutes != null ? solveTimeMinutes : 25;
        this.attemptsCount = attemptsCount != null ? attemptsCount : 1;
        this.confidenceLevel = confidenceLevel != null ? confidenceLevel : 4;
        this.needsRevision = needsRevision != null ? needsRevision : (this.status == ProblemStatus.NEEDS_REVISION);
        this.keyTakeaway = keyTakeaway;
        this.solvedDate = solvedDate != null ? solvedDate : LocalDate.now();
    }

    @PrePersist
    protected void onCreate() {
        if (this.createdAt == null) this.createdAt = LocalDateTime.now();
        if (this.solvedDate == null) this.solvedDate = LocalDate.now();
        if (this.needsRevision == null) this.needsRevision = (this.status == ProblemStatus.NEEDS_REVISION);
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public PracticePlatform getPlatform() { return platform; }
    public void setPlatform(PracticePlatform platform) { this.platform = platform; }
    public String getProblemUrl() { return problemUrl; }
    public void setProblemUrl(String problemUrl) { this.problemUrl = problemUrl; }
    public DsaTopic getTopic() { return topic; }
    public void setTopic(DsaTopic topic) { this.topic = topic; }
    public DifficultyLevel getDifficulty() { return difficulty; }
    public void setDifficulty(DifficultyLevel difficulty) { this.difficulty = difficulty; }
    public ProblemStatus getStatus() { return status; }
    public void setStatus(ProblemStatus status) { this.status = status; }
    public Integer getSolveTimeMinutes() { return solveTimeMinutes; }
    public void setSolveTimeMinutes(Integer solveTimeMinutes) { this.solveTimeMinutes = solveTimeMinutes; }
    public Integer getAttemptsCount() { return attemptsCount; }
    public void setAttemptsCount(Integer attemptsCount) { this.attemptsCount = attemptsCount; }
    public Integer getConfidenceLevel() { return confidenceLevel; }
    public void setConfidenceLevel(Integer confidenceLevel) { this.confidenceLevel = confidenceLevel; }
    public Boolean getNeedsRevision() { return needsRevision; }
    public void setNeedsRevision(Boolean needsRevision) { this.needsRevision = needsRevision; }
    public String getKeyTakeaway() { return keyTakeaway; }
    public void setKeyTakeaway(String keyTakeaway) { this.keyTakeaway = keyTakeaway; }
    public LocalDate getSolvedDate() { return solvedDate; }
    public void setSolvedDate(LocalDate solvedDate) { this.solvedDate = solvedDate; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
