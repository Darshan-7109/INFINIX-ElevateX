package com.example.edupath.demo.dto;

import com.example.edupath.demo.model.TechnicalSkill;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public class TechnicalSkillDto {

    private Long id;

    @NotBlank(message = "Skill name is required")
    @Size(max = 100)
    private String skillName;

    private String category;

    @Min(0) @Max(100)
    private Integer proficiency;

    @Min(10) @Max(100)
    private Integer targetProficiency;

    private LocalDate lastPracticedDate;
    private String notes;
    private int projectBackedCount;

    public TechnicalSkillDto() {
    }

    public static TechnicalSkillDto fromEntity(TechnicalSkill s, int projectBackedCount) {
        TechnicalSkillDto dto = new TechnicalSkillDto();
        dto.setId(s.getId());
        dto.setSkillName(s.getSkillName());
        dto.setCategory(s.getCategory());
        dto.setProficiency(s.getProficiency());
        dto.setTargetProficiency(s.getTargetProficiency());
        dto.setLastPracticedDate(s.getLastPracticedDate());
        dto.setNotes(s.getNotes());
        dto.setProjectBackedCount(projectBackedCount);
        return dto;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getSkillName() { return skillName; }
    public void setSkillName(String skillName) { this.skillName = skillName; }
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    public Integer getProficiency() { return proficiency; }
    public void setProficiency(Integer proficiency) { this.proficiency = proficiency; }
    public Integer getTargetProficiency() { return targetProficiency; }
    public void setTargetProficiency(Integer targetProficiency) { this.targetProficiency = targetProficiency; }
    public LocalDate getLastPracticedDate() { return lastPracticedDate; }
    public void setLastPracticedDate(LocalDate lastPracticedDate) { this.lastPracticedDate = lastPracticedDate; }
    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }
    public int getProjectBackedCount() { return projectBackedCount; }
    public void setProjectBackedCount(int projectBackedCount) { this.projectBackedCount = projectBackedCount; }
}
