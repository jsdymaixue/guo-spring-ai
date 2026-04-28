package com.example.springaidemo.resume;

import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class SkillTagger {
    private final Map<String, List<String>> skillCategories;
    private final Map<String, String> synonymMap;
    
    public SkillTagger() {
        this.skillCategories = buildSkillCategories();
        this.synonymMap = buildSynonymMap();
    }
    
    public Map<String, List<String>> tagSkills(String content) {
        Map<String, List<String>> taggedSkills = new HashMap<>();
        
        // Initialize categories
        skillCategories.keySet().forEach(category -> taggedSkills.put(category, new ArrayList<>()));
        
        // Process content
        String processedContent = content.toLowerCase();
        
        // Identify skills for each category
        for (Map.Entry<String, List<String>> entry : skillCategories.entrySet()) {
            String category = entry.getKey();
            List<String> skills = entry.getValue();
            
            for (String skill : skills) {
                // Check for skill and its synonyms
                if (containsSkill(processedContent, skill)) {
                    String normalizedSkill = normalizeSkill(skill);
                    if (!taggedSkills.get(category).contains(normalizedSkill)) {
                        taggedSkills.get(category).add(normalizedSkill);
                    }
                }
            }
        }
        
        return taggedSkills;
    }
    
    private boolean containsSkill(String content, String skill) {
        // Check exact match
        if (content.contains(skill.toLowerCase())) {
            return true;
        }
        
        // Check synonyms
        for (Map.Entry<String, String> entry : synonymMap.entrySet()) {
            if (entry.getValue().equals(skill) && content.contains(entry.getKey())) {
                return true;
            }
        }
        
        return false;
    }
    
    private String normalizeSkill(String skill) {
        return synonymMap.getOrDefault(skill, skill);
    }
    
    private Map<String, List<String>> buildSkillCategories() {
        Map<String, List<String>> categories = new HashMap<>();
        
        // Language category
        categories.put("language", Arrays.asList(
            "java", "python", "javascript", "typescript", "c++", "c#", "go", "rust"
        ));
        
        // Framework category
        categories.put("framework", Arrays.asList(
            "spring boot", "spring cloud", "spring", "mybatis", "hibernate", "struts", 
            "vue", "react", "angular", "flask", "django"
        ));
        
        // Middleware category
        categories.put("middleware", Arrays.asList(
            "redis", "kafka", "rabbitmq", "activemq", "zookeeper", "nginx", "haproxy"
        ));
        
        // Database category
        categories.put("database", Arrays.asList(
            "mysql", "oracle", "postgresql", "mongodb", "elasticsearch", "redis", "hbase"
        ));
        
        // Other category
        categories.put("other", Arrays.asList(
            "docker", "kubernetes", "linux", "git", "jenkins", "ci/cd", "agile", "devops"
        ));
        
        return categories;
    }
    
    private Map<String, String> buildSynonymMap() {
        Map<String, String> synonyms = new HashMap<>();
        
        // Java related synonyms
        synonyms.put("springboot", "spring boot");
        synonyms.put("springcloud", "spring cloud");
        
        // Database synonyms
        synonyms.put("es", "elasticsearch");
        synonyms.put("sql", "mysql");
        
        // Middleware synonyms
        synonyms.put("mq", "rabbitmq");
        
        // Other synonyms
        synonyms.put("k8s", "kubernetes");
        synonyms.put("ci cd", "ci/cd");
        
        return synonyms;
    }
    
    public Map<String, List<String>> getSkillCategories() {
        return skillCategories;
    }
    
    public Map<String, String> getSynonymMap() {
        return synonymMap;
    }
}
