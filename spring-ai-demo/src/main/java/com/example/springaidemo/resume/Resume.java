package com.example.springaidemo.resume;

import java.util.List;
import java.util.Map;

public class Resume {
    // 基本信息
    private String name;
    private int workExperienceYears;
    private String education;
    
    // 技术能力
    private Map<String, List<String>> skills;
    
    // 职业经历
    private List<WorkExperience> workExperiences;
    private List<ProjectExperience> projectExperiences;
    
    // 评估结果
    private EvaluationResult evaluationResult;
    
    public String getName() {
        return name;
    }
    
    public void setName(String name) {
        this.name = name;
    }
    
    public int getWorkExperienceYears() {
        return workExperienceYears;
    }
    
    public void setWorkExperienceYears(int workExperienceYears) {
        this.workExperienceYears = workExperienceYears;
    }
    
    public String getEducation() {
        return education;
    }
    
    public void setEducation(String education) {
        this.education = education;
    }
    
    public Map<String, List<String>> getSkills() {
        return skills;
    }
    
    public void setSkills(Map<String, List<String>> skills) {
        this.skills = skills;
    }
    
    public List<WorkExperience> getWorkExperiences() {
        return workExperiences;
    }
    
    public void setWorkExperiences(List<WorkExperience> workExperiences) {
        this.workExperiences = workExperiences;
    }
    
    public List<ProjectExperience> getProjectExperiences() {
        return projectExperiences;
    }
    
    public void setProjectExperiences(List<ProjectExperience> projectExperiences) {
        this.projectExperiences = projectExperiences;
    }
    
    public EvaluationResult getEvaluationResult() {
        return evaluationResult;
    }
    
    public void setEvaluationResult(EvaluationResult evaluationResult) {
        this.evaluationResult = evaluationResult;
    }
}

class WorkExperience {
    private String company;
    private String position;
    private String startDate;
    private String endDate;
    private String description;
    
    // getters and setters
    public String getCompany() { return company; }
    public void setCompany(String company) { this.company = company; }
    public String getPosition() { return position; }
    public void setPosition(String position) { this.position = position; }
    public String getStartDate() { return startDate; }
    public void setStartDate(String startDate) { this.startDate = startDate; }
    public String getEndDate() { return endDate; }
    public void setEndDate(String endDate) { this.endDate = endDate; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
}

class ProjectExperience {
    private String projectName;
    private String role;
    private String startDate;
    private String endDate;
    private String description;
    private List<String> technologies;
    
    // getters and setters
    public String getProjectName() { return projectName; }
    public void setProjectName(String projectName) { this.projectName = projectName; }
    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }
    public String getStartDate() { return startDate; }
    public void setStartDate(String startDate) { this.startDate = startDate; }
    public String getEndDate() { return endDate; }
    public void setEndDate(String endDate) { this.endDate = endDate; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public List<String> getTechnologies() { return technologies; }
    public void setTechnologies(List<String> technologies) { this.technologies = technologies; }
}
