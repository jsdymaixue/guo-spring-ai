package com.example.springaidemo.resume;

import org.apache.tika.Tika;
import org.apache.tika.exception.TikaException;
import org.apache.tika.metadata.Metadata;
import org.apache.tika.parser.AutoDetectParser;
import org.apache.tika.parser.ParseContext;
import org.apache.tika.sax.BodyContentHandler;
import org.xml.sax.SAXException;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class ResumeParser {
    private final Tika tika;
    
    public ResumeParser() {
        this.tika = new Tika();
    }
    
    public Resume parse(File file) throws ResumeParseException {
        try {
            String content = extractContent(file);
            return parseContent(content);
        } catch (Exception e) {
            throw new ResumeParseException("Failed to parse resume: " + e.getMessage(), e);
        }
    }
    
    private String extractContent(File file) throws IOException, TikaException, SAXException {
        try (InputStream stream = new FileInputStream(file)) {
            BodyContentHandler handler = new BodyContentHandler(-1); // -1 for unlimited length
            Metadata metadata = new Metadata();
            ParseContext context = new ParseContext();
            AutoDetectParser parser = new AutoDetectParser();
            parser.parse(stream, handler, metadata, context);
            return handler.toString();
        }
    }
    
    private Resume parseContent(String content) {
        Resume resume = new Resume();
        
        // Extract basic information
        resume.setName(extractName(content));
        resume.setWorkExperienceYears(extractWorkExperienceYears(content));
        resume.setEducation(extractEducation(content));
        
        // Extract work experiences
        resume.setWorkExperiences(extractWorkExperiences(content));
        
        // Extract project experiences
        resume.setProjectExperiences(extractProjectExperiences(content));
        
        return resume;
    }
    
    private String extractName(String content) {
        // Simple regex to extract name (this can be improved)
        Pattern pattern = Pattern.compile("^[\\u4e00-\\u9fa5]{2,4}$", Pattern.MULTILINE);
        Matcher matcher = pattern.matcher(content);
        if (matcher.find()) {
            return matcher.group();
        }
        return "Unknown";
    }
    
    private int extractWorkExperienceYears(String content) {
        // Extract work experience years from content
        Pattern pattern = Pattern.compile("(\\d+)年工作经验|工作经验\\s*(\\d+)年");
        Matcher matcher = pattern.matcher(content);
        if (matcher.find()) {
            try {
                return Integer.parseInt(matcher.group(1) != null ? matcher.group(1) : matcher.group(2));
            } catch (NumberFormatException e) {
                // Ignore
            }
        }
        return 0;
    }
    
    private String extractEducation(String content) {
        // Extract education background
        Pattern pattern = Pattern.compile("(本科|硕士|博士|大专|高中)");
        Matcher matcher = pattern.matcher(content);
        if (matcher.find()) {
            return matcher.group();
        }
        return "Unknown";
    }
    
    private List<WorkExperience> extractWorkExperiences(String content) {
        List<WorkExperience> experiences = new ArrayList<>();
        // This is a simplified implementation
        // In real scenario, you would use more sophisticated NLP techniques
        Pattern pattern = Pattern.compile("(.*?)公司.*?(.*?)职位.*?(\\d{4}年\\d{1,2}月)-(\\d{4}年\\d{1,2}月|至今).*?(.*?)(?=(?:\\d{4}年|$))", Pattern.DOTALL);
        Matcher matcher = pattern.matcher(content);
        while (matcher.find()) {
            WorkExperience experience = new WorkExperience();
            experience.setCompany(matcher.group(1).trim());
            experience.setPosition(matcher.group(2).trim());
            experience.setStartDate(matcher.group(3));
            experience.setEndDate(matcher.group(4));
            experience.setDescription(matcher.group(5).trim());
            experiences.add(experience);
        }
        return experiences;
    }
    
    private List<ProjectExperience> extractProjectExperiences(String content) {
        List<ProjectExperience> experiences = new ArrayList<>();
        // This is a simplified implementation
        Pattern pattern = Pattern.compile("项目名称：(.*?)\\s*职责：(.*?)\\s*技术栈：(.*?)\\s*(?=(?:项目名称|$))", Pattern.DOTALL);
        Matcher matcher = pattern.matcher(content);
        while (matcher.find()) {
            ProjectExperience experience = new ProjectExperience();
            experience.setProjectName(matcher.group(1).trim());
            experience.setRole(matcher.group(2).trim());
            // Extract technologies
            List<String> technologies = new ArrayList<>();
            String techStr = matcher.group(3);
            for (String tech : techStr.split("[,，]".trim())) {
                if (!tech.trim().isEmpty()) {
                    technologies.add(tech.trim());
                }
            }
            experience.setTechnologies(technologies);
            experiences.add(experience);
        }
        return experiences;
    }
}


