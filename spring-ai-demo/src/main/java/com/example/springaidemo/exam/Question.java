package com.example.springaidemo.exam;

import java.util.List;

public class Question {
    
    private String id;
    private String type;
    private String content;
    private List<String> options;
    private String answer;
    private String analysis;
    private int score;
    
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    
    public String getType() { return type; }
    public void setType(String type) { this.type = type; }
    
    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }
    
    public List<String> getOptions() { return options; }
    public void setOptions(List<String> options) { this.options = options; }
    
    public String getAnswer() { return answer; }
    public void setAnswer(String answer) { this.answer = answer; }
    
    public String getAnalysis() { return analysis; }
    public void setAnalysis(String analysis) { this.analysis = analysis; }
    
    public int getScore() { return score; }
    public void setScore(int score) { this.score = score; }
}