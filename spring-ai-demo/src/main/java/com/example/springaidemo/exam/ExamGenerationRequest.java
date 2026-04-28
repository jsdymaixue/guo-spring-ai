package com.example.springaidemo.exam;

public class ExamGenerationRequest {
    
    private String subject;
    private int grade;
    private String difficulty;
    private int questionCount;
    private int duration;
    private String textbookVersion;
    
    public String getSubject() { return subject; }
    public void setSubject(String subject) { this.subject = subject; }
    
    public int getGrade() { return grade; }
    public void setGrade(int grade) { this.grade = grade; }
    
    public String getDifficulty() { return difficulty; }
    public void setDifficulty(String difficulty) { this.difficulty = difficulty; }
    
    public int getQuestionCount() { return questionCount; }
    public void setQuestionCount(int questionCount) { this.questionCount = questionCount; }
    
    public int getDuration() { return duration; }
    public void setDuration(int duration) { this.duration = duration; }
    
    public String getTextbookVersion() { return textbookVersion; }
    public void setTextbookVersion(String textbookVersion) { this.textbookVersion = textbookVersion; }
}