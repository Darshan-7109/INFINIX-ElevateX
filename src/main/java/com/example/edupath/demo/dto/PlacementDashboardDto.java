package com.example.edupath.demo.dto;

import java.util.List;
import java.util.Map;

public class PlacementDashboardDto {

    private String studentName;
    private String regNo;
    private String targetRole;
    private String targetCompanies;
    private boolean profileCompleted;

    private int basePriScore;
    private int earnedPriScore;
    private int placementReadinessIndex;
    private String readinessTier;

    private int dsaComponentScore;
    private int topicBreadthScore;
    private int projectSkillsScore;
    private int mockInterviewScore;
    private int aptitudeScore;

    private int totalDsaSolved;
    private int dsaEasyCount;
    private int dsaMediumCount;
    private int dsaHardCount;
    private int revisionQueueCount;
    private int currentStreakDays;
    private int activeDaysLast14;

    private int avgMockScore;
    private int mockCount;
    private int mockTrendDelta;
    private Map<String, Integer> mockRubricAverages;

    private double avgAptitudeAccuracy;
    private double avgAptitudeQpm;
    private int aptitudeTestsCount;

    private int totalProjectsCount;
    private int completedProjectsCount;
    private int avgProjectReadiness;
    private int skillsCount;

    private int activeGoalsCount;
    private int completedGoalsCount;

    private List<DsaTopicProgressDto> topicProgress;
    private List<DailyActivityDto> dailyActivity;
    private List<CategoryMetricDto> aptitudeByCategory;
    private List<MockTrendPointDto> mockHistoryTrend;
    private List<WeakAreaRecommendationDto> weakAreaDiagnostics;

    public static class DailyActivityDto {
        private String date;
        private String label;
        private int dsaCount;
        private int mockCount;
        private int aptitudeCount;
        private int totalActions;

        public DailyActivityDto() {}
        public DailyActivityDto(String date, String label, int dsaCount, int mockCount, int aptitudeCount) {
            this.date = date;
            this.label = label;
            this.dsaCount = dsaCount;
            this.mockCount = mockCount;
            this.aptitudeCount = aptitudeCount;
            this.totalActions = dsaCount + mockCount + aptitudeCount;
        }
        public String getDate() { return date; }
        public void setDate(String date) { this.date = date; }
        public String getLabel() { return label; }
        public void setLabel(String label) { this.label = label; }
        public int getDsaCount() { return dsaCount; }
        public void setDsaCount(int dsaCount) { this.dsaCount = dsaCount; }
        public int getMockCount() { return mockCount; }
        public void setMockCount(int mockCount) { this.mockCount = mockCount; }
        public int getAptitudeCount() { return aptitudeCount; }
        public void setAptitudeCount(int aptitudeCount) { this.aptitudeCount = aptitudeCount; }
        public int getTotalActions() { return totalActions; }
        public void setTotalActions(int totalActions) { this.totalActions = totalActions; }
    }

    public static class CategoryMetricDto {
        private String category;
        private String label;
        private int testsCount;
        private double avgAccuracy;
        private double avgQpm;

        public CategoryMetricDto() {}
        public CategoryMetricDto(String category, String label, int testsCount, double avgAccuracy, double avgQpm) {
            this.category = category;
            this.label = label;
            this.testsCount = testsCount;
            this.avgAccuracy = avgAccuracy;
            this.avgQpm = avgQpm;
        }
        public String getCategory() { return category; }
        public void setCategory(String category) { this.category = category; }
        public String getLabel() { return label; }
        public void setLabel(String label) { this.label = label; }
        public int getTestsCount() { return testsCount; }
        public void setTestsCount(int testsCount) { this.testsCount = testsCount; }
        public double getAvgAccuracy() { return avgAccuracy; }
        public void setAvgAccuracy(double avgAccuracy) { this.avgAccuracy = avgAccuracy; }
        public double getAvgQpm() { return avgQpm; }
        public void setAvgQpm(double avgQpm) { this.avgQpm = avgQpm; }
    }

    public static class MockTrendPointDto {
        private Long id;
        private String date;
        private String label;
        private String roundType;
        private int overallScore;
        private boolean verifiedByMentor;

        public MockTrendPointDto() {}
        public MockTrendPointDto(Long id, String date, String label, String roundType, int overallScore, boolean verifiedByMentor) {
            this.id = id;
            this.date = date;
            this.label = label;
            this.roundType = roundType;
            this.overallScore = overallScore;
            this.verifiedByMentor = verifiedByMentor;
        }
        public Long getId() { return id; }
        public void setId(Long id) { this.id = id; }
        public String getDate() { return date; }
        public void setDate(String date) { this.date = date; }
        public String getLabel() { return label; }
        public void setLabel(String label) { this.label = label; }
        public String getRoundType() { return roundType; }
        public void setRoundType(String roundType) { this.roundType = roundType; }
        public int getOverallScore() { return overallScore; }
        public void setOverallScore(int overallScore) { this.overallScore = overallScore; }
        public boolean isVerifiedByMentor() { return verifiedByMentor; }
        public void setVerifiedByMentor(boolean verifiedByMentor) { this.verifiedByMentor = verifiedByMentor; }
    }

    public static class WeakAreaRecommendationDto {
        private String id;
        private String domain;
        private String severity; // HIGH, MEDIUM, GOOD
        private String title;
        private String finding;
        private String actionStep;
        private String suggestedPlaybookCategory;
        private Long matchedPlaybookId;
        private String matchedPlaybookTitle;
        private String suggestedQuestionTitle;
        private String suggestedQuestionBody;

        public WeakAreaRecommendationDto() {}
        public String getId() { return id; }
        public void setId(String id) { this.id = id; }
        public String getDomain() { return domain; }
        public void setDomain(String domain) { this.domain = domain; }
        public String getSeverity() { return severity; }
        public void setSeverity(String severity) { this.severity = severity; }
        public String getTitle() { return title; }
        public void setTitle(String title) { this.title = title; }
        public String getFinding() { return finding; }
        public void setFinding(String finding) { this.finding = finding; }
        public String getActionStep() { return actionStep; }
        public void setActionStep(String actionStep) { this.actionStep = actionStep; }
        public String getSuggestedPlaybookCategory() { return suggestedPlaybookCategory; }
        public void setSuggestedPlaybookCategory(String suggestedPlaybookCategory) { this.suggestedPlaybookCategory = suggestedPlaybookCategory; }
        public Long getMatchedPlaybookId() { return matchedPlaybookId; }
        public void setMatchedPlaybookId(Long matchedPlaybookId) { this.matchedPlaybookId = matchedPlaybookId; }
        public String getMatchedPlaybookTitle() { return matchedPlaybookTitle; }
        public void setMatchedPlaybookTitle(String matchedPlaybookTitle) { this.matchedPlaybookTitle = matchedPlaybookTitle; }
        public String getSuggestedQuestionTitle() { return suggestedQuestionTitle; }
        public void setSuggestedQuestionTitle(String suggestedQuestionTitle) { this.suggestedQuestionTitle = suggestedQuestionTitle; }
        public String getSuggestedQuestionBody() { return suggestedQuestionBody; }
        public void setSuggestedQuestionBody(String suggestedQuestionBody) { this.suggestedQuestionBody = suggestedQuestionBody; }
    }

    public String getStudentName() { return studentName; }
    public void setStudentName(String studentName) { this.studentName = studentName; }
    public String getRegNo() { return regNo; }
    public void setRegNo(String regNo) { this.regNo = regNo; }
    public String getTargetRole() { return targetRole; }
    public void setTargetRole(String targetRole) { this.targetRole = targetRole; }
    public String getTargetCompanies() { return targetCompanies; }
    public void setTargetCompanies(String targetCompanies) { this.targetCompanies = targetCompanies; }
    public boolean isProfileCompleted() { return profileCompleted; }
    public void setProfileCompleted(boolean profileCompleted) { this.profileCompleted = profileCompleted; }
    public int getBasePriScore() { return basePriScore; }
    public void setBasePriScore(int basePriScore) { this.basePriScore = basePriScore; }
    public int getEarnedPriScore() { return earnedPriScore; }
    public void setEarnedPriScore(int earnedPriScore) { this.earnedPriScore = earnedPriScore; }
    public int getPlacementReadinessIndex() { return placementReadinessIndex; }
    public void setPlacementReadinessIndex(int placementReadinessIndex) { this.placementReadinessIndex = placementReadinessIndex; }
    public String getReadinessTier() { return readinessTier; }
    public void setReadinessTier(String readinessTier) { this.readinessTier = readinessTier; }
    public int getDsaComponentScore() { return dsaComponentScore; }
    public void setDsaComponentScore(int dsaComponentScore) { this.dsaComponentScore = dsaComponentScore; }
    public int getTopicBreadthScore() { return topicBreadthScore; }
    public void setTopicBreadthScore(int topicBreadthScore) { this.topicBreadthScore = topicBreadthScore; }
    public int getProjectSkillsScore() { return projectSkillsScore; }
    public void setProjectSkillsScore(int projectSkillsScore) { this.projectSkillsScore = projectSkillsScore; }
    public int getMockInterviewScore() { return mockInterviewScore; }
    public void setMockInterviewScore(int mockInterviewScore) { this.mockInterviewScore = mockInterviewScore; }
    public int getAptitudeScore() { return aptitudeScore; }
    public void setAptitudeScore(int aptitudeScore) { this.aptitudeScore = aptitudeScore; }
    public int getTotalDsaSolved() { return totalDsaSolved; }
    public void setTotalDsaSolved(int totalDsaSolved) { this.totalDsaSolved = totalDsaSolved; }
    public int getDsaEasyCount() { return dsaEasyCount; }
    public void setDsaEasyCount(int dsaEasyCount) { this.dsaEasyCount = dsaEasyCount; }
    public int getDsaMediumCount() { return dsaMediumCount; }
    public void setDsaMediumCount(int dsaMediumCount) { this.dsaMediumCount = dsaMediumCount; }
    public int getDsaHardCount() { return dsaHardCount; }
    public void setDsaHardCount(int dsaHardCount) { this.dsaHardCount = dsaHardCount; }
    public int getRevisionQueueCount() { return revisionQueueCount; }
    public void setRevisionQueueCount(int revisionQueueCount) { this.revisionQueueCount = revisionQueueCount; }
    public int getCurrentStreakDays() { return currentStreakDays; }
    public void setCurrentStreakDays(int currentStreakDays) { this.currentStreakDays = currentStreakDays; }
    public int getActiveDaysLast14() { return activeDaysLast14; }
    public void setActiveDaysLast14(int activeDaysLast14) { this.activeDaysLast14 = activeDaysLast14; }
    public int getAvgMockScore() { return avgMockScore; }
    public void setAvgMockScore(int avgMockScore) { this.avgMockScore = avgMockScore; }
    public int getMockCount() { return mockCount; }
    public void setMockCount(int mockCount) { this.mockCount = mockCount; }
    public int getMockTrendDelta() { return mockTrendDelta; }
    public void setMockTrendDelta(int mockTrendDelta) { this.mockTrendDelta = mockTrendDelta; }
    public Map<String, Integer> getMockRubricAverages() { return mockRubricAverages; }
    public void setMockRubricAverages(Map<String, Integer> mockRubricAverages) { this.mockRubricAverages = mockRubricAverages; }
    public double getAvgAptitudeAccuracy() { return avgAptitudeAccuracy; }
    public void setAvgAptitudeAccuracy(double avgAptitudeAccuracy) { this.avgAptitudeAccuracy = avgAptitudeAccuracy; }
    public double getAvgAptitudeQpm() { return avgAptitudeQpm; }
    public void setAvgAptitudeQpm(double avgAptitudeQpm) { this.avgAptitudeQpm = avgAptitudeQpm; }
    public int getAptitudeTestsCount() { return aptitudeTestsCount; }
    public void setAptitudeTestsCount(int aptitudeTestsCount) { this.aptitudeTestsCount = aptitudeTestsCount; }
    public int getTotalProjectsCount() { return totalProjectsCount; }
    public void setTotalProjectsCount(int totalProjectsCount) { this.totalProjectsCount = totalProjectsCount; }
    public int getCompletedProjectsCount() { return completedProjectsCount; }
    public void setCompletedProjectsCount(int completedProjectsCount) { this.completedProjectsCount = completedProjectsCount; }
    public int getAvgProjectReadiness() { return avgProjectReadiness; }
    public void setAvgProjectReadiness(int avgProjectReadiness) { this.avgProjectReadiness = avgProjectReadiness; }
    public int getSkillsCount() { return skillsCount; }
    public void setSkillsCount(int skillsCount) { this.skillsCount = skillsCount; }
    public int getActiveGoalsCount() { return activeGoalsCount; }
    public void setActiveGoalsCount(int activeGoalsCount) { this.activeGoalsCount = activeGoalsCount; }
    public int getCompletedGoalsCount() { return completedGoalsCount; }
    public void setCompletedGoalsCount(int completedGoalsCount) { this.completedGoalsCount = completedGoalsCount; }
    public List<DsaTopicProgressDto> getTopicProgress() { return topicProgress; }
    public void setTopicProgress(List<DsaTopicProgressDto> topicProgress) { this.topicProgress = topicProgress; }
    public List<DailyActivityDto> getDailyActivity() { return dailyActivity; }
    public void setDailyActivity(List<DailyActivityDto> dailyActivity) { this.dailyActivity = dailyActivity; }
    public List<CategoryMetricDto> getAptitudeByCategory() { return aptitudeByCategory; }
    public void setAptitudeByCategory(List<CategoryMetricDto> aptitudeByCategory) { this.aptitudeByCategory = aptitudeByCategory; }
    public List<MockTrendPointDto> getMockHistoryTrend() { return mockHistoryTrend; }
    public void setMockHistoryTrend(List<MockTrendPointDto> mockHistoryTrend) { this.mockHistoryTrend = mockHistoryTrend; }
    public List<WeakAreaRecommendationDto> getWeakAreaDiagnostics() { return weakAreaDiagnostics; }
    public void setWeakAreaDiagnostics(List<WeakAreaRecommendationDto> weakAreaDiagnostics) { this.weakAreaDiagnostics = weakAreaDiagnostics; }
}
