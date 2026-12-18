package com.example.edupath.demo.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "preparation_goals")
public class PreparationGoal {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "goal_id")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    @JsonIgnore
    private User user;

    @NotBlank(message = "Goal title is required")
    @Size(max = 180)
    @Column(name = "title", nullable = false, length = 180)
    private String title;

    @Size(max = 40)
    @Column(name = "category", length = 40, nullable = false)
    private String category = "DSA";

    @Min(1)
    @Column(name = "target_value", nullable = false)
    private Integer targetValue = 10;

    @Min(0)
    @Column(name = "current_value", nullable = false)
    private Integer currentValue = 0;

    @Size(max = 30)
    @Column(name = "unit", length = 30)
    private String unit = "problems";

    @Size(max = 20)
    @Column(name = "priority", length = 20)
    private String priority = "HIGH";

    @Size(max = 20)
    @Column(name = "status", length = 20)
    private String status = "ACTIVE";

    /**
     * Optional auto-sync metric key:
     * MANUAL, DSA_SOLVED_TOTAL, DP_SOLVED, GRAPHS_SOLVED, PROJECTS_READY, MOCK_AVG_SCORE, APTITUDE_AVG_ACCURACY
     */
    @Size(max = 50)
    @Column(name = "auto_sync_key", length = 50)
    private String autoSyncKey = "MANUAL";

    @Column(name = "deadline_date")
    private LocalDate deadlineDate;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    public PreparationGoal() {
    }

    public PreparationGoal(
            User user, String title, String category, Integer targetValue,
            Integer currentValue, String unit, String priority, String autoSyncKey, LocalDate deadlineDate
    ) {
        this.user = user;
        this.title = title;
        this.category = category != null ? category : "DSA";
        this.targetValue = targetValue != null && targetValue > 0 ? targetValue : 10;
        this.currentValue = currentValue != null && currentValue >= 0 ? currentValue : 0;
        this.unit = unit != null ? unit : "items";
        this.priority = priority != null ? priority : "HIGH";
        this.autoSyncKey = autoSyncKey != null ? autoSyncKey : "MANUAL";
        this.deadlineDate = deadlineDate != null ? deadlineDate : LocalDate.now().plusDays(14);
        this.status = this.currentValue >= this.targetValue ? "COMPLETED" : "ACTIVE";
    }

    @PrePersist
    protected void onCreate() {
        if (this.createdAt == null) this.createdAt = LocalDateTime.now();
        recomputeStatus();
    }

    public void recomputeStatus() {
        if (this.currentValue != null && this.targetValue != null && this.currentValue >= this.targetValue) {
            this.status = "COMPLETED";
        } else {
            this.status = "ACTIVE";
        }
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    public Integer getTargetValue() { return targetValue; }
    public void setTargetValue(Integer targetValue) { this.targetValue = targetValue; }
    public Integer getCurrentValue() { return currentValue; }
    public void setCurrentValue(Integer currentValue) { this.currentValue = currentValue; }
    public String getUnit() { return unit; }
    public void setUnit(String unit) { this.unit = unit; }
    public String getPriority() { return priority; }
    public void setPriority(String priority) { this.priority = priority; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getAutoSyncKey() { return autoSyncKey; }
    public void setAutoSyncKey(String autoSyncKey) { this.autoSyncKey = autoSyncKey; }
    public LocalDate getDeadlineDate() { return deadlineDate; }
    public void setDeadlineDate(LocalDate deadlineDate) { this.deadlineDate = deadlineDate; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
