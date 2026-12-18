package com.example.edupath.demo.dto;

import com.example.edupath.demo.model.DsaTopic;

public class DsaTopicProgressDto {

    private DsaTopic topic;
    private String displayName;
    private int solvedCount;
    private int inProgressCount;
    private int targetCount;
    private int easyCount;
    private int mediumCount;
    private int hardCount;
    private int revisionCount;
    private double avgSolveMinutes;
    private double avgConfidence;
    private int masteryPct;
    private String statusLabel; // STRONG, DEVELOPING, WEAK

    public DsaTopicProgressDto() {
    }

    public DsaTopic getTopic() { return topic; }
    public void setTopic(DsaTopic topic) { this.topic = topic; }
    public String getDisplayName() { return displayName; }
    public void setDisplayName(String displayName) { this.displayName = displayName; }
    public int getSolvedCount() { return solvedCount; }
    public void setSolvedCount(int solvedCount) { this.solvedCount = solvedCount; }
    public int getInProgressCount() { return inProgressCount; }
    public void setInProgressCount(int inProgressCount) { this.inProgressCount = inProgressCount; }
    public int getTargetCount() { return targetCount; }
    public void setTargetCount(int targetCount) { this.targetCount = targetCount; }
    public int getEasyCount() { return easyCount; }
    public void setEasyCount(int easyCount) { this.easyCount = easyCount; }
    public int getMediumCount() { return mediumCount; }
    public void setMediumCount(int mediumCount) { this.mediumCount = mediumCount; }
    public int getHardCount() { return hardCount; }
    public void setHardCount(int hardCount) { this.hardCount = hardCount; }
    public int getRevisionCount() { return revisionCount; }
    public void setRevisionCount(int revisionCount) { this.revisionCount = revisionCount; }
    public double getAvgSolveMinutes() { return avgSolveMinutes; }
    public void setAvgSolveMinutes(double avgSolveMinutes) { this.avgSolveMinutes = avgSolveMinutes; }
    public double getAvgConfidence() { return avgConfidence; }
    public void setAvgConfidence(double avgConfidence) { this.avgConfidence = avgConfidence; }
    public int getMasteryPct() { return masteryPct; }
    public void setMasteryPct(int masteryPct) { this.masteryPct = masteryPct; }
    public String getStatusLabel() { return statusLabel; }
    public void setStatusLabel(String statusLabel) { this.statusLabel = statusLabel; }
}
