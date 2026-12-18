package com.example.edupath.demo.dto.ai;

import java.util.ArrayList;
import java.util.List;

public class AiMilestone {
    private String title;
    private String description;
    private Integer semester;
    private Integer sequenceOrder;
    private List<Integer> dependsOn = new ArrayList<>();

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public Integer getSemester() { return semester; }
    public void setSemester(Integer semester) { this.semester = semester; }
    public Integer getSequenceOrder() { return sequenceOrder; }
    public void setSequenceOrder(Integer sequenceOrder) { this.sequenceOrder = sequenceOrder; }
    public List<Integer> getDependsOn() { return dependsOn; }
    public void setDependsOn(List<Integer> dependsOn) { this.dependsOn = dependsOn == null ? new ArrayList<>() : dependsOn; }
}
