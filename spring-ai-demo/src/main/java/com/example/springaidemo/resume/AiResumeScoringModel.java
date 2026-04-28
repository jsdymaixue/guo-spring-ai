package com.example.springaidemo.resume;

import com.example.springaidemo.client.KimiApiClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Component
public class AiResumeScoringModel {

    private final KimiApiClient kimiApiClient;

    @Autowired
    public AiResumeScoringModel(KimiApiClient kimiApiClient) {
        this.kimiApiClient = kimiApiClient;
    }

    public EvaluationResult score(Resume resume, String jobDescription) {
        try {
            String resumeContent = buildResumeContent(resume);
            String promptText = buildScoringPrompt(resumeContent, jobDescription);
            String result = kimiApiClient.generateText(promptText);
            return parseEvaluationResult(result, resume);
        } catch (com.example.springaidemo.client.KimiApiException e) {
            throw new RuntimeException("Failed to call Kimi API for scoring: " + e.getMessage(), e);
        }
    }

    private String buildResumeContent(Resume resume) {
        StringBuilder content = new StringBuilder();
        
        content.append("基本信息\n");
        content.append("姓名：").append(resume.getName() != null ? resume.getName() : "未知").append("\n");
        content.append("工作年限：").append(resume.getWorkExperienceYears()).append("年\n");
        content.append("学历：").append(resume.getEducation() != null ? resume.getEducation() : "未知").append("\n\n");
        
        if (resume.getSkills() != null) {
            content.append("技术技能\n");
            for (Map.Entry<String, List<String>> entry : resume.getSkills().entrySet()) {
                content.append(entry.getKey()).append("：").append(String.join(", ", entry.getValue())).append("\n");
            }
            content.append("\n");
        }
        
        if (resume.getWorkExperiences() != null && !resume.getWorkExperiences().isEmpty()) {
            content.append("工作经历\n");
            for (WorkExperience experience : resume.getWorkExperiences()) {
                content.append("公司：").append(experience.getCompany() != null ? experience.getCompany() : "未知").append("\n");
                content.append("职位：").append(experience.getPosition() != null ? experience.getPosition() : "未知").append("\n");
                content.append("时间：").append(experience.getStartDate() != null ? experience.getStartDate() : "未知")
                       .append(" - ").append(experience.getEndDate() != null ? experience.getEndDate() : "至今").append("\n");
                content.append("描述：").append(experience.getDescription() != null ? experience.getDescription() : "").append("\n\n");
            }
        }
        
        if (resume.getProjectExperiences() != null && !resume.getProjectExperiences().isEmpty()) {
            content.append("项目经历\n");
            for (ProjectExperience project : resume.getProjectExperiences()) {
                content.append("项目名称：").append(project.getProjectName() != null ? project.getProjectName() : "未知").append("\n");
                content.append("职责：").append(project.getRole() != null ? project.getRole() : "未知").append("\n");
                content.append("时间：").append(project.getStartDate() != null ? project.getStartDate() : "未知")
                       .append(" - ").append(project.getEndDate() != null ? project.getEndDate() : "至今").append("\n");
                content.append("描述：").append(project.getDescription() != null ? project.getDescription() : "").append("\n");
                if (project.getTechnologies() != null) {
                    content.append("技术栈：").append(String.join(", ", project.getTechnologies())).append("\n");
                }
                content.append("\n");
            }
        }
        
        return content.toString();
    }

    private EvaluationResult parseEvaluationResult(String result, Resume resume) {
        EvaluationResult evaluationResult = new EvaluationResult();
        
        // 提取综合评分
        double totalScore = extractScore(result, "综合得分");
        evaluationResult.setTotalScore(totalScore);
        
        // 提取核心评价
        String overallComment = extractOverallComment(result);
        evaluationResult.setOverallComment(overallComment);
        
        // 提取多维度评分
        Map<String, Double> dimensionScores = new HashMap<>();
        dimensionScores.put("技术匹配度", extractScore(result, "技术匹配度"));
        dimensionScores.put("工作经验", extractScore(result, "工作经验"));
        dimensionScores.put("项目质量", extractScore(result, "项目质量"));
        dimensionScores.put("技术深度", extractScore(result, "技术深度"));
        dimensionScores.put("业务理解", extractScore(result, "业务理解"));
        evaluationResult.setDimensionScores(dimensionScores);
        
        // 提取优势亮点
        List<String> advantages = extractAdvantages(result);
        evaluationResult.setAdvantages(advantages);
        
        // 提取改进建议
        List<EvaluationResult.ImprovementSuggestion> suggestions = extractSuggestions(result);
        evaluationResult.setSuggestions(suggestions);
        
        return evaluationResult;
    }

    private double extractScore(String result, String scoreName) {
        Pattern pattern = Pattern.compile(scoreName + "：([\\d.]+)分");
        Matcher matcher = pattern.matcher(result);
        if (matcher.find()) {
            try {
                return Double.parseDouble(matcher.group(1));
            } catch (NumberFormatException e) {
                return 0.0;
            }
        }
        return 0.0;
    }

    private String extractOverallComment(String result) {
        int startIndex = result.indexOf("核心评价：");
        if (startIndex != -1) {
            int endIndex = result.indexOf("\n\n", startIndex);
            if (endIndex != -1) {
                return result.substring(startIndex + 5, endIndex).trim();
            }
            return result.substring(startIndex + 5).trim();
        }
        return "简历分析完成，整体表现良好。";
    }

    private List<String> extractAdvantages(String result) {
        List<String> advantages = new ArrayList<>();
        int startIndex = result.indexOf("优势亮点：");
        if (startIndex != -1) {
            int endIndex = result.indexOf("改进建议：", startIndex);
            String advantagesSection;
            if (endIndex != -1) {
                advantagesSection = result.substring(startIndex + 5, endIndex);
            } else {
                advantagesSection = result.substring(startIndex + 5);
            }
            
            String[] lines = advantagesSection.split("\n");
            for (String line : lines) {
                line = line.trim();
                if (!line.isEmpty() && (line.startsWith("- ") || line.startsWith("• ") || 
                    line.matches("\\d+\\.\\s.*") || !line.matches(".*：.*"))) {
                    // 移除列表符号
                    line = line.replaceAll("^[-•]\\s*", "").replaceAll("^\\d+\\.\\s*", "");
                    advantages.add(line);
                }
            }
        }
        return advantages;
    }

    private List<EvaluationResult.ImprovementSuggestion> extractSuggestions(String result) {
        List<EvaluationResult.ImprovementSuggestion> suggestions = new ArrayList<>();
        int startIndex = result.indexOf("改进建议：");
        if (startIndex != -1) {
            String suggestionsSection = result.substring(startIndex + 5);
            String[] items = suggestionsSection.split("(?=【)");
            
            for (String item : items) {
                item = item.trim();
                if (item.isEmpty()) continue;
                
                String priority = "中";
                String title = "";
                String detail = "";
                
                // 提取优先级
                if (item.contains("【高优先级】")) {
                    priority = "高";
                    item = item.replace("【高优先级】", "");
                } else if (item.contains("【中优先级】")) {
                    priority = "中";
                    item = item.replace("【中优先级】", "");
                } else if (item.contains("【低优先级】")) {
                    priority = "低";
                    item = item.replace("【低优先级】", "");
                }
                
                // 提取标题和详情
                String[] parts = item.split("：", 2);
                if (parts.length == 2) {
                    title = parts[0].trim();
                    detail = parts[1].trim();
                } else {
                    title = item.trim();
                }
                
                if (!title.isEmpty()) {
                    suggestions.add(new EvaluationResult.ImprovementSuggestion(priority, title, detail));
                }
            }
        }
        return suggestions;
    }

    private String buildScoringPrompt(String resumeContent, String jobDescription) {
        StringBuilder promptBuilder = new StringBuilder();
        promptBuilder.append("# 简历评估分析\n");
        promptBuilder.append("请对以下简历进行全面评估分析，按照指定格式输出结果。\n\n");
        
        if (jobDescription != null && !jobDescription.isEmpty()) {
            promptBuilder.append("## 岗位描述\n");
            promptBuilder.append(jobDescription).append("\n\n");
        }
        
        promptBuilder.append("## 简历内容\n");
        promptBuilder.append(resumeContent).append("\n\n");
        
        promptBuilder.append("## 评估要求\n");
        promptBuilder.append("1. 综合评估候选人的技术能力、工作经验、项目质量\n");
        promptBuilder.append("2. 分析候选人的优势和不足\n");
        promptBuilder.append("3. 提供具体的改进建议\n\n");
        
        promptBuilder.append("## 输出格式\n");
        promptBuilder.append("### 核心评价：\n");
        promptBuilder.append("[请在此输入对候选人的综合评价，包括技术能力、项目经验、表达能力等方面]\n\n");
        
        promptBuilder.append("### 综合得分：\n");
        promptBuilder.append("综合得分：[0-100]分\n");
        promptBuilder.append("技术匹配度：[0-100]分\n");
        promptBuilder.append("工作经验：[0-100]分\n");
        promptBuilder.append("项目质量：[0-100]分\n");
        promptBuilder.append("技术深度：[0-100]分\n");
        promptBuilder.append("业务理解：[0-100]分\n\n");
        
        promptBuilder.append("### 优势亮点：\n");
        promptBuilder.append("- [优势1：简要描述]\n");
        promptBuilder.append("- [优势2：简要描述]\n");
        promptBuilder.append("- [优势3：简要描述]\n");
        promptBuilder.append("- [优势4：简要描述]\n\n");
        
        promptBuilder.append("### 改进建议：\n");
        promptBuilder.append("【高优先级】\n");
        promptBuilder.append("建议1：[标题]：[详细描述]\n");
        promptBuilder.append("建议2：[标题]：[详细描述]\n");
        promptBuilder.append("【中优先级】\n");
        promptBuilder.append("建议3：[标题]：[详细描述]\n");
        promptBuilder.append("建议4：[标题]：[详细描述]\n");
        promptBuilder.append("【低优先级】\n");
        promptBuilder.append("建议5：[标题]：[详细描述]\n");
        
        return promptBuilder.toString();
    }
}