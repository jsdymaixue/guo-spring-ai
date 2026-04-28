package com.example.springaidemo.resume;

import java.util.List;
import java.util.Map;

public class EvaluationResult {
    private double totalScore;
    private String overallComment;
    private Map<String, Double> dimensionScores;
    private List<String> advantages;
    private List<ImprovementSuggestion> suggestions;

    public double getTotalScore() { return totalScore; }
    public void setTotalScore(double totalScore) { this.totalScore = totalScore; }
    
    public String getOverallComment() { return overallComment; }
    public void setOverallComment(String overallComment) { this.overallComment = overallComment; }
    
    public Map<String, Double> getDimensionScores() { return dimensionScores; }
    public void setDimensionScores(Map<String, Double> dimensionScores) { this.dimensionScores = dimensionScores; }
    
    public List<String> getAdvantages() { return advantages; }
    public void setAdvantages(List<String> advantages) { this.advantages = advantages; }
    
    public List<ImprovementSuggestion> getSuggestions() { return suggestions; }
    public void setSuggestions(List<ImprovementSuggestion> suggestions) { this.suggestions = suggestions; }

    public static class ImprovementSuggestion {
        private String priority;
        private String title;
        private String detail;

        public ImprovementSuggestion() {}

        public ImprovementSuggestion(String priority, String title, String detail) {
            this.priority = priority;
            this.title = title;
            this.detail = detail;
        }

        public String getPriority() { return priority; }
        public void setPriority(String priority) { this.priority = priority; }
        public String getTitle() { return title; }
        public void setTitle(String title) { this.title = title; }
        public String getDetail() { return detail; }
        public void setDetail(String detail) { this.detail = detail; }
    }
}