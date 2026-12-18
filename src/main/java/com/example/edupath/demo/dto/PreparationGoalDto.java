package com.example.edupath.demo.dto;

import com.example.edupath.demo.model.PreparationGoal;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public class PreparationGoalDto {

    private Long id;

    @NotBlank(message = "Goal title is required")
    @Size(max = 180)
    private String title;

    private String category;

    @Min(1)
    private Integer targetValue;

    @Min(0)
    private Integer currentValue;

    private String unit;
    private String priority;
    private String status;
    private String autoSyncKey;
    private LocalDate deadlineDate;
    private int progressPct;
    private long daysRemaining;

    public PreparationGoalDto() {
    }

    public static PreparationGoalDto fromEntity(PreparationGoal g, int resolvedCurrentValue) {
        PreparationGoalDto dto = new PreparationGoalDto();
        dto.setId(g.getId());
        dto.setTitle(g.getTitle());
        dto.setCategory(g.getCategory());
        dto.setTargetValue(g.getTargetValue());
        dto.setCurrentValue(resolvedCurrentValue);
        dto.setUnit(g.getUnit());
        dto.setPriority(g.getPriority());
        dto.setAutoSyncKey(g.getAutoSyncKey());
        dto.setDeadlineDate(g.getDeadlineDate());

        int target = g.getTargetValue() != null && g.getTargetValue() > 0 ? g.getTargetValue() : 1;
        int pct = (int) Math.min(100, Math.round((resolvedCurrentValue * 100.0) / target));
        dto.setProgressPct(pct);
        dto.setStatus(resolvedCurrentValue >= target ? "COMPLETED" : "ACTIVE");

        if (g.getDeadlineDate() != null) {
            dto.setDaysRemaining(ChronoUnit.DAYS.between(LocalDate.now(), g.getDeadlineDate()));
        } else {
            dto.setDaysRemaining(0);
        }
        return dto;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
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
    public int getProgressPct() { return progressPct; }
    public void setProgressPct(int progressPct) { this.progressPct = progressPct; }
    public long getDaysRemaining() { return daysRemaining; }
    public void setDaysRemaining(long daysRemaining) { this.daysRemaining = daysRemaining; }
}
