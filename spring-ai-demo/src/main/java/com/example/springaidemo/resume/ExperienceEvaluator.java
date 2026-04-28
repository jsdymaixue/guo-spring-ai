package com.example.springaidemo.resume;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ExperienceEvaluator {
    
    public Map<String, Double> evaluate(Resume resume) {
        Map<String, Double> evaluation = new HashMap<>();
        
        // Evaluate work experience years
        double experienceScore = evaluateWorkExperience(resume.getWorkExperienceYears());
        evaluation.put("experienceScore", experienceScore);
        
        // Evaluate technical depth
        double technicalScore = evaluateTechnicalDepth(resume);
        evaluation.put("technicalScore", technicalScore);
        
        // Evaluate project quality
        double projectScore = evaluateProjectQuality(resume);
        evaluation.put("projectScore", projectScore);
        
        return evaluation;
    }
    
    private double evaluateWorkExperience(int years) {
        if (years < 1) {
            return 1.0;
        } else if (years >= 1 && years < 3) {
            return 3.0;
        } else if (years >= 3 && years < 5) {
            return 5.0;
        } else {
            return 8.0;
        }
    }
    
    private double evaluateTechnicalDepth(Resume resume) {
        double score = 0.0;
        
        // Check for JVM knowledge
        if (containsTechnicalTerm(resume, "JVM")) {
            score += 2.0;
        }
        
        // Check for distributed system experience
        if (containsTechnicalTerm(resume, "分布式")) {
            score += 2.0;
        }
        
        // Check for microservices experience
        if (containsTechnicalTerm(resume, "微服务")) {
            score += 2.0;
        }
        
        // Check for Spring Boot experience
        if (containsTechnicalTerm(resume, "Spring Boot")) {
            score += 1.5;
        }
        
        // Check for database optimization
        if (containsTechnicalTerm(resume, "SQL优化")) {
            score += 1.5;
        }
        
        // Check for caching experience
        if (containsTechnicalTerm(resume, "Redis")) {
            score += 1.0;
        }
        
        return Math.min(10.0, score);
    }
    
    private double evaluateProjectQuality(Resume resume) {
        double score = 0.0;
        
        // Check for high concurrency experience
        if (containsTechnicalTerm(resume, "高并发")) {
            score += 2.5;
        }
        
        // Check for big data processing
        if (containsTechnicalTerm(resume, "大数据")) {
            score += 2.5;
        }
        
        // Check for distributed system architecture
        if (containsTechnicalTerm(resume, "分布式架构")) {
            score += 2.5;
        }
        
        // Check for business problem solving
        if (containsTechnicalTerm(resume, "解决方案")) {
            score += 2.5;
        }
        
        return Math.min(10.0, score);
    }
    
    private boolean containsTechnicalTerm(Resume resume, String term) {
        // Check in skills
        if (resume.getSkills() != null) {
            for (List<String> skills : resume.getSkills().values()) {
                for (String skill : skills) {
                    if (skill.contains(term)) {
                        return true;
                    }
                }
            }
        }
        
        // Check in work experiences
        if (resume.getWorkExperiences() != null) {
            for (WorkExperience experience : resume.getWorkExperiences()) {
                if (experience.getDescription() != null && experience.getDescription().contains(term)) {
                    return true;
                }
            }
        }
        
        // Check in project experiences
        if (resume.getProjectExperiences() != null) {
            for (ProjectExperience project : resume.getProjectExperiences()) {
                if (project.getDescription() != null && project.getDescription().contains(term)) {
                    return true;
                }
                if (project.getTechnologies() != null) {
                    for (String tech : project.getTechnologies()) {
                        if (tech.contains(term)) {
                            return true;
                        }
                    }
                }
            }
        }
        
        return false;
    }
}
