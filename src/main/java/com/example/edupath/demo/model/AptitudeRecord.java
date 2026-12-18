package com.example.edupath.demo.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "aptitude_records")
public class AptitudeRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "aptitude_id")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    @JsonIgnore
    private User user;

    @NotBlank(message = "Test name is required")
    @Size(max = 180)
    @Column(name = "test_name", nullable = false, length = 180)
    private String testName;

    @Size(max = 40)
    @Column(name = "category", length = 40, nullable = false)
    private String category = "QUANTITATIVE";

    @Size(max = 120)
    @Column(name = "sub_topic", length = 120)
    private String subTopic;

    @Min(1)
    @Column(name = "total_questions", nullable = false)
    private Integer totalQuestions = 20;

    @Min(0)
    @Column(name = "correct_answers", nullable = false)
    private Integer correctAnswers = 14;

    @Min(1)
    @Column(name = "time_taken_minutes", nullable = false)
    private Integer timeTakenMinutes = 25;

    @Min(1)
    @Column(name = "time_limit_minutes")
    private Integer timeLimitMinutes = 30;

    @Column(name = "weak_topics_notes", columnDefinition = "TEXT")
    private String weakTopicsNotes;

    @Column(name = "attempted_date", nullable = false)
    private LocalDate attemptedDate;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    public AptitudeRecord() {
    }

    public AptitudeRecord(
            User user, String testName, String category, String subTopic,
            Integer totalQuestions, Integer correctAnswers, Integer timeTakenMinutes,
            Integer timeLimitMinutes, String weakTopicsNotes, LocalDate attemptedDate
    ) {
        this.user = user;
        this.testName = testName;
        this.category = category != null ? category : "QUANTITATIVE";
        this.subTopic = subTopic;
        this.totalQuestions = totalQuestions != null && totalQuestions > 0 ? totalQuestions : 20;
        this.correctAnswers = correctAnswers != null ? Math.min(this.totalQuestions, Math.max(0, correctAnswers)) : 0;
        this.timeTakenMinutes = timeTakenMinutes != null && timeTakenMinutes > 0 ? timeTakenMinutes : 20;
        this.timeLimitMinutes = timeLimitMinutes != null && timeLimitMinutes > 0 ? timeLimitMinutes : this.timeTakenMinutes;
        this.weakTopicsNotes = weakTopicsNotes;
        this.attemptedDate = attemptedDate != null ? attemptedDate : LocalDate.now();
    }

    @PrePersist
    protected void onCreate() {
        if (this.createdAt == null) this.createdAt = LocalDateTime.now();
        if (this.attemptedDate == null) this.attemptedDate = LocalDate.now();
    }

    public double getAccuracyPercentage() {
        if (totalQuestions == null || totalQuestions <= 0 || correctAnswers == null) return 0.0;
        return Math.round((correctAnswers * 1000.0) / totalQuestions) / 10.0;
    }

    public double getQuestionsPerMinute() {
        if (timeTakenMinutes == null || timeTakenMinutes <= 0 || totalQuestions == null) return 0.0;
        return Math.round((totalQuestions * 100.0) / timeTakenMinutes) / 100.0;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }
    public String getTestName() { return testName; }
    public void setTestName(String testName) { this.testName = testName; }
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    public String getSubTopic() { return subTopic; }
    public void setSubTopic(String subTopic) { this.subTopic = subTopic; }
    public Integer getTotalQuestions() { return totalQuestions; }
    public void setTotalQuestions(Integer totalQuestions) { this.totalQuestions = totalQuestions; }
    public Integer getCorrectAnswers() { return correctAnswers; }
    public void setCorrectAnswers(Integer correctAnswers) { this.correctAnswers = correctAnswers; }
    public Integer getTimeTakenMinutes() { return timeTakenMinutes; }
    public void setTimeTakenMinutes(Integer timeTakenMinutes) { this.timeTakenMinutes = timeTakenMinutes; }
    public Integer getTimeLimitMinutes() { return timeLimitMinutes; }
    public void setTimeLimitMinutes(Integer timeLimitMinutes) { this.timeLimitMinutes = timeLimitMinutes; }
    public String getWeakTopicsNotes() { return weakTopicsNotes; }
    public void setWeakTopicsNotes(String weakTopicsNotes) { this.weakTopicsNotes = weakTopicsNotes; }
    public LocalDate getAttemptedDate() { return attemptedDate; }
    public void setAttemptedDate(LocalDate attemptedDate) { this.attemptedDate = attemptedDate; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
