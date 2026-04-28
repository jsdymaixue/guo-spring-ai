package com.example.springaidemo.resume;

import com.example.springaidemo.client.KimiApiClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.*;

@Component
public class AiSkillTagger {

    private final KimiApiClient kimiApiClient;

    @Autowired
    public AiSkillTagger(KimiApiClient kimiApiClient) {
        this.kimiApiClient = kimiApiClient;
    }

    public Map<String, List<String>> tagSkills(String content) {
        try {
            // Use AI to identify skills
            String promptText = buildSkillTaggingPrompt(content);
            String result = kimiApiClient.generateText(promptText);

            // Parse the AI response
            return parseSkillTags(result);
        } catch (com.example.springaidemo.client.KimiApiException e) {
            throw new RuntimeException("Failed to call Kimi API for skill tagging: " + e.getMessage(), e);
        }
    }

    private Map<String, List<String>> parseSkillTags(String result) {
        Map<String, List<String>> skills = new HashMap<>();

        // Initialize categories
        skills.put("language", new ArrayList<>());
        skills.put("framework", new ArrayList<>());
        skills.put("middleware", new ArrayList<>());
        skills.put("database", new ArrayList<>());
        skills.put("other", new ArrayList<>());

        // Parse the response
        String[] lines = result.split("\n");
        String currentCategory = null;

        for (String line : lines) {
            line = line.trim();
            
            if (line.startsWith("语言：")) {
                currentCategory = "language";
                extractSkills(skills, currentCategory, line.substring(3));
            } else if (line.startsWith("框架：")) {
                currentCategory = "framework";
                extractSkills(skills, currentCategory, line.substring(3));
            } else if (line.startsWith("中间件：")) {
                currentCategory = "middleware";
                extractSkills(skills, currentCategory, line.substring(4));
            } else if (line.startsWith("数据库：")) {
                currentCategory = "database";
                extractSkills(skills, currentCategory, line.substring(4));
            } else if (line.startsWith("其他：")) {
                currentCategory = "other";
                extractSkills(skills, currentCategory, line.substring(3));
            } else if (currentCategory != null && !line.isEmpty()) {
                // Continue extracting skills for the current category
                extractSkills(skills, currentCategory, line);
            }
        }

        return skills;
    }

    private void extractSkills(Map<String, List<String>> skills, String category, String line) {
        // Split by commas and trim each skill
        String[] skillArray = line.split("[,，]");
        for (String skill : skillArray) {
            skill = skill.trim();
            if (!skill.isEmpty() && !skills.get(category).contains(skill)) {
                skills.get(category).add(skill);
            }
        }
    }

    private String buildSkillTaggingPrompt(String content) {
        StringBuilder promptBuilder = new StringBuilder();
        promptBuilder.append("# 技术技能识别与标签化\n");
        promptBuilder.append("请从以下简历内容中识别技术技能，并按照类别进行标签化。\n");
        promptBuilder.append("\n## 简历内容\n");
        promptBuilder.append(content);
        promptBuilder.append("\n\n## 分类标准\n");
        promptBuilder.append("- 语言：Java, Python, JavaScript, TypeScript, C++, C#, Go, Rust等\n");
        promptBuilder.append("- 框架：Spring Boot, Spring Cloud, Spring, MyBatis, Hibernate, Vue, React, Angular等\n");
        promptBuilder.append("- 中间件：Redis, Kafka, RabbitMQ, ActiveMQ, Zookeeper, Nginx等\n");
        promptBuilder.append("- 数据库：MySQL, Oracle, PostgreSQL, MongoDB, Elasticsearch, Redis等\n");
        promptBuilder.append("- 其他：Docker, Kubernetes, Linux, Git, Jenkins, CI/CD, Agile, DevOps等\n");
        promptBuilder.append("\n\n## 输出格式\n");
        promptBuilder.append("请按照以下格式输出，每个类别一行，技能之间用逗号分隔：\n");
        promptBuilder.append("语言：[技能1], [技能2], ...\n");
        promptBuilder.append("框架：[技能1], [技能2], ...\n");
        promptBuilder.append("中间件：[技能1], [技能2], ...\n");
        promptBuilder.append("数据库：[技能1], [技能2], ...\n");
        promptBuilder.append("其他：[技能1], [技能2], ...\n");
        return promptBuilder.toString();
    }
}
