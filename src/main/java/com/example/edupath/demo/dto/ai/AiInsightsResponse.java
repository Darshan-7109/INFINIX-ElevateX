package com.example.edupath.demo.dto.ai;

import java.time.LocalDateTime;
import java.util.List;

public class AiInsightsResponse {
    private String summary;
    private List<Insight> insights;
    private List<String> nextActions;
    private LocalDateTime generatedAt = LocalDateTime.now();

    public static class Insight {
        private String area;
        private String observation;
        private String recommendation;
        private String priority;
        public String getArea() { return area; }
        public void setArea(String area) { this.area = area; }
        public String getObservation() { return observation; }
        public void setObservation(String observation) { this.observation = observation; }
        public String getRecommendation() { return recommendation; }
        public void setRecommendation(String recommendation) { this.recommendation = recommendation; }
        public String getPriority() { return priority; }
        public void setPriority(String priority) { this.priority = priority; }
    }
    public String getSummary() { return summary; }
    public void setSummary(String summary) { this.summary = summary; }
    public List<Insight> getInsights() { return insights; }
    public void setInsights(List<Insight> insights) { this.insights = insights; }
    public List<String> getNextActions() { return nextActions; }
    public void setNextActions(List<String> nextActions) { this.nextActions = nextActions; }
    public LocalDateTime getGeneratedAt() { return generatedAt; }
    public void setGeneratedAt(LocalDateTime generatedAt) { this.generatedAt = generatedAt; }
}
