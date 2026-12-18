package com.example.edupath.demo.dto;

import com.example.edupath.demo.model.DifficultyLevel;
import com.example.edupath.demo.model.DsaProblem;
import com.example.edupath.demo.model.DsaTopic;
import com.example.edupath.demo.model.PracticePlatform;
import com.example.edupath.demo.model.ProblemStatus;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public class DsaProblemDto {

    private Long id;

    @NotBlank(message = "Problem title is required")
    @Size(max = 200)
    private String title;

    private PracticePlatform platform;

    @Size(max = 300)
    private String problemUrl;

    @NotNull(message = "DSA topic is required")
    private DsaTopic topic;

    private String topicDisplayName;

    @NotNull(message = "Difficulty is required")
    private DifficultyLevel difficulty;

    private ProblemStatus status;

    @Min(1) @Max(360)
    private Integer solveTimeMinutes;

    @Min(1) @Max(50)
    private Integer attemptsCount;

    @Min(1) @Max(5)
    private Integer confidenceLevel;

    private Boolean needsRevision;
    private String keyTakeaway;
    private LocalDate solvedDate;

    public DsaProblemDto() {
    }

    public static DsaProblemDto fromEntity(DsaProblem entity) {
        DsaProblemDto dto = new DsaProblemDto();
        dto.setId(entity.getId());
        dto.setTitle(entity.getTitle());
        dto.setPlatform(entity.getPlatform());
        dto.setProblemUrl(entity.getProblemUrl());
        dto.setTopic(entity.getTopic());
        dto.setTopicDisplayName(entity.getTopic() != null ? entity.getTopic().getDisplayName() : null);
        dto.setDifficulty(entity.getDifficulty());
        dto.setStatus(entity.getStatus());
        dto.setSolveTimeMinutes(entity.getSolveTimeMinutes());
        dto.setAttemptsCount(entity.getAttemptsCount());
        dto.setConfidenceLevel(entity.getConfidenceLevel());
        dto.setNeedsRevision(entity.getNeedsRevision());
        dto.setKeyTakeaway(entity.getKeyTakeaway());
        dto.setSolvedDate(entity.getSolvedDate());
        return dto;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public PracticePlatform getPlatform() { return platform; }
    public void setPlatform(PracticePlatform platform) { this.platform = platform; }
    public String getProblemUrl() { return problemUrl; }
    public void setProblemUrl(String problemUrl) { this.problemUrl = problemUrl; }
    public DsaTopic getTopic() { return topic; }
    public void setTopic(DsaTopic topic) { this.topic = topic; }
    public String getTopicDisplayName() { return topicDisplayName; }
    public void setTopicDisplayName(String topicDisplayName) { this.topicDisplayName = topicDisplayName; }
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
}
