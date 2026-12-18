package com.example.edupath.demo.dto;

import com.example.edupath.demo.model.MockInterview;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public class MockInterviewDto {

    private Long id;
    private String studentRegNo;
    private String studentName;

    @NotBlank(message = "Interview title is required")
    @Size(max = 180)
    private String title;

    private String companyTarget;
    private String roundType;
    private String interviewerName;
    private String interviewerType;

    @Min(0) @Max(100)
    private Integer problemSolvingScore;

    @Min(0) @Max(100)
    private Integer codeQualityScore;

    @Min(0) @Max(100)
    private Integer csFundamentalsScore;

    @Min(0) @Max(100)
    private Integer communicationScore;

    private Integer overallScore;
    private String outcome;
    private String strengths;
    private String improvementAreas;
    private String actionItems;
    private Boolean verifiedByMentor;
    private LocalDate interviewDate;

    public MockInterviewDto() {
    }

    public static MockInterviewDto fromEntity(MockInterview m) {
        MockInterviewDto dto = new MockInterviewDto();
        dto.setId(m.getId());
        if (m.getUser() != null) {
            dto.setStudentRegNo(m.getUser().getRegNo());
            dto.setStudentName(m.getUser().getName());
        }
        dto.setTitle(m.getTitle());
        dto.setCompanyTarget(m.getCompanyTarget());
        dto.setRoundType(m.getRoundType());
        dto.setInterviewerName(m.getInterviewerName());
        dto.setInterviewerType(m.getInterviewerType());
        dto.setProblemSolvingScore(m.getProblemSolvingScore());
        dto.setCodeQualityScore(m.getCodeQualityScore());
        dto.setCsFundamentalsScore(m.getCsFundamentalsScore());
        dto.setCommunicationScore(m.getCommunicationScore());
        dto.setOverallScore(m.getOverallScore());
        dto.setOutcome(m.getOutcome());
        dto.setStrengths(m.getStrengths());
        dto.setImprovementAreas(m.getImprovementAreas());
        dto.setActionItems(m.getActionItems());
        dto.setVerifiedByMentor(Boolean.TRUE.equals(m.getVerifiedByMentor()));
        dto.setInterviewDate(m.getInterviewDate());
        return dto;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getStudentRegNo() { return studentRegNo; }
    public void setStudentRegNo(String studentRegNo) { this.studentRegNo = studentRegNo; }
    public String getStudentName() { return studentName; }
    public void setStudentName(String studentName) { this.studentName = studentName; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getCompanyTarget() { return companyTarget; }
    public void setCompanyTarget(String companyTarget) { this.companyTarget = companyTarget; }
    public String getRoundType() { return roundType; }
    public void setRoundType(String roundType) { this.roundType = roundType; }
    public String getInterviewerName() { return interviewerName; }
    public void setInterviewerName(String interviewerName) { this.interviewerName = interviewerName; }
    public String getInterviewerType() { return interviewerType; }
    public void setInterviewerType(String interviewerType) { this.interviewerType = interviewerType; }
    public Integer getProblemSolvingScore() { return problemSolvingScore; }
    public void setProblemSolvingScore(Integer problemSolvingScore) { this.problemSolvingScore = problemSolvingScore; }
    public Integer getCodeQualityScore() { return codeQualityScore; }
    public void setCodeQualityScore(Integer codeQualityScore) { this.codeQualityScore = codeQualityScore; }
    public Integer getCsFundamentalsScore() { return csFundamentalsScore; }
    public void setCsFundamentalsScore(Integer csFundamentalsScore) { this.csFundamentalsScore = csFundamentalsScore; }
    public Integer getCommunicationScore() { return communicationScore; }
    public void setCommunicationScore(Integer communicationScore) { this.communicationScore = communicationScore; }
    public Integer getOverallScore() { return overallScore; }
    public void setOverallScore(Integer overallScore) { this.overallScore = overallScore; }
    public String getOutcome() { return outcome; }
    public void setOutcome(String outcome) { this.outcome = outcome; }
    public String getStrengths() { return strengths; }
    public void setStrengths(String strengths) { this.strengths = strengths; }
    public String getImprovementAreas() { return improvementAreas; }
    public void setImprovementAreas(String improvementAreas) { this.improvementAreas = improvementAreas; }
    public String getActionItems() { return actionItems; }
    public void setActionItems(String actionItems) { this.actionItems = actionItems; }
    public Boolean getVerifiedByMentor() { return verifiedByMentor; }
    public void setVerifiedByMentor(Boolean verifiedByMentor) { this.verifiedByMentor = verifiedByMentor; }
    public LocalDate getInterviewDate() { return interviewDate; }
    public void setInterviewDate(LocalDate interviewDate) { this.interviewDate = interviewDate; }
}
