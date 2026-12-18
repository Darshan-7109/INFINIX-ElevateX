package com.example.edupath.demo.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

@Entity
@Table(name = "technical_skills")
public class TechnicalSkill {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "skill_id")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    @JsonIgnore
    private User user;

    @NotBlank(message = "Skill name is required")
    @Size(max = 100)
    @Column(name = "skill_name", nullable = false, length = 100)
    private String skillName;

    @Size(max = 40)
    @Column(name = "category", length = 40)
    private String category = "LANGUAGES";

    @Min(0)
    @Max(100)
    @Column(name = "proficiency", nullable = false)
    private Integer proficiency = 60;

    @Min(10)
    @Max(100)
    @Column(name = "target_proficiency", nullable = false)
    private Integer targetProficiency = 85;

    @Column(name = "last_practiced_date")
    private LocalDate lastPracticedDate;

    @Size(max = 255)
    @Column(name = "notes", length = 255)
    private String notes;

    public TechnicalSkill() {
    }

    public TechnicalSkill(User user, String skillName, String category, Integer proficiency, Integer targetProficiency, LocalDate lastPracticedDate, String notes) {
        this.user = user;
        this.skillName = skillName;
        this.category = category != null ? category : "LANGUAGES";
        this.proficiency = proficiency != null ? proficiency : 60;
        this.targetProficiency = targetProficiency != null ? targetProficiency : 85;
        this.lastPracticedDate = lastPracticedDate != null ? lastPracticedDate : LocalDate.now();
        this.notes = notes;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }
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
}
