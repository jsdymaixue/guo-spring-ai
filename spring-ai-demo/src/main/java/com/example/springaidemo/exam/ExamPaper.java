package com.example.springaidemo.exam;

import java.util.List;

public class ExamPaper {
    
    private String id;
    private String subject;
    private int grade;
    private String difficulty;
    private String title;
    private String description;
    private String readingPassage;
    private List<Question> questions;
    private int totalScore;
    private int duration;
    private String createdAt;
    
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    
    public String getSubject() { return subject; }
    public void setSubject(String subject) { this.subject = subject; }
    
    public int getGrade() { return grade; }
    public void setGrade(int grade) { this.grade = grade; }
    
    public String getDifficulty() { return difficulty; }
    public void setDifficulty(String difficulty) { this.difficulty = difficulty; }
    
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    
    public String getReadingPassage() { return readingPassage; }
    public void setReadingPassage(String readingPassage) { this.readingPassage = readingPassage; }
    
    public List<Question> getQuestions() { return questions; }
    public void setQuestions(List<Question> questions) { this.questions = questions; }
    
    public int getTotalScore() { return totalScore; }
    public void setTotalScore(int totalScore) { this.totalScore = totalScore; }
    
    public int getDuration() { return duration; }
    public void setDuration(int duration) { this.duration = duration; }
    
    public String getCreatedAt() { return createdAt; }
    public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }
}