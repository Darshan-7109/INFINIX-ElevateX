package com.example.edupath.demo.dto;

import com.example.edupath.demo.model.AptitudeRecord;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public class AptitudeRecordDto {

    private Long id;

    @NotBlank(message = "Test name is required")
    @Size(max = 180)
    private String testName;

    @NotBlank(message = "Category is required")
    private String category;

    @Size(max = 120)
    private String subTopic;

    @NotNull @Min(1)
    private Integer totalQuestions;

    @NotNull @Min(0)
    private Integer correctAnswers;

    @NotNull @Min(1)
    private Integer timeTakenMinutes;

    @Min(1)
    private Integer timeLimitMinutes;

    private String weakTopicsNotes;
    private LocalDate attemptedDate;
    private double accuracyPercentage;
    private double questionsPerMinute;

    public AptitudeRecordDto() {
    }

    public static AptitudeRecordDto fromEntity(AptitudeRecord a) {
        AptitudeRecordDto dto = new AptitudeRecordDto();
        dto.setId(a.getId());
        dto.setTestName(a.getTestName());
        dto.setCategory(a.getCategory());
        dto.setSubTopic(a.getSubTopic());
        dto.setTotalQuestions(a.getTotalQuestions());
        dto.setCorrectAnswers(a.getCorrectAnswers());
        dto.setTimeTakenMinutes(a.getTimeTakenMinutes());
        dto.setTimeLimitMinutes(a.getTimeLimitMinutes());
        dto.setWeakTopicsNotes(a.getWeakTopicsNotes());
        dto.setAttemptedDate(a.getAttemptedDate());
        dto.setAccuracyPercentage(a.getAccuracyPercentage());
        dto.setQuestionsPerMinute(a.getQuestionsPerMinute());
        return dto;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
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
    public double getAccuracyPercentage() { return accuracyPercentage; }
    public void setAccuracyPercentage(double accuracyPercentage) { this.accuracyPercentage = accuracyPercentage; }
    public double getQuestionsPerMinute() { return questionsPerMinute; }
    public void setQuestionsPerMinute(double questionsPerMinute) { this.questionsPerMinute = questionsPerMinute; }
}
