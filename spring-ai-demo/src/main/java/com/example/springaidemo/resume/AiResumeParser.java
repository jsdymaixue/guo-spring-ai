package com.example.springaidemo.resume;

import com.example.springaidemo.client.KimiApiClient;
import org.apache.tika.Tika;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Component
public class AiResumeParser {

    private final Tika tika;
    private final KimiApiClient kimiApiClient;

    @Autowired
    public AiResumeParser(KimiApiClient kimiApiClient) {
        this.tika = new Tika();
        this.kimiApiClient = kimiApiClient;
    }

    public Resume parse(File file) throws ResumeParseException {
        try {
            String content = extractContent(file);
            return parseContentWithAi(content);
        } catch (Exception e) {
            throw new ResumeParseException("Failed to parse resume: " + e.getMessage(), e);
        }
    }

    private String extractContent(File file) throws Exception {
        return tika.parseToString(file);
    }

    private Resume parseContentWithAi(String content) throws ResumeParseException {
        Resume resume = new Resume();

        try {
            // Use AI to extract basic information
            String basicInfoPrompt = buildBasicInfoPrompt(content);
            String basicInfoResult = kimiApiClient.generateText(basicInfoPrompt);

            // Parse basic info from AI response
            parseBasicInfo(resume, basicInfoResult);

            // Extract work experiences
            String workExpPrompt = buildWorkExperiencePrompt(content);
            String workExpResult = kimiApiClient.generateText(workExpPrompt);

            // Parse work experiences from AI response
            resume.setWorkExperiences(parseWorkExperiences(workExpResult));

            // Extract project experiences
            String projectExpPrompt = buildProjectExperiencePrompt(content);
            String projectExpResult = kimiApiClient.generateText(projectExpPrompt);

            // Parse project experiences from AI response
            resume.setProjectExperiences(parseProjectExperiences(projectExpResult));

            return resume;
        } catch (com.example.springaidemo.client.KimiApiException e) {
            throw new ResumeParseException("Failed to call Kimi API: " + e.getMessage(), e);
        }
    }

    private void parseBasicInfo(Resume resume, String basicInfoResult) {
        // Extract name
        Pattern namePattern = Pattern.compile("姓名：(.*?)$", Pattern.MULTILINE);
        Matcher nameMatcher = namePattern.matcher(basicInfoResult);
        if (nameMatcher.find()) {
            resume.setName(nameMatcher.group(1).trim());
        } else {
            resume.setName("Unknown");
        }

        // Extract work experience years
        Pattern expPattern = Pattern.compile("工作年限：(\\d+)年", Pattern.MULTILINE);
        Matcher expMatcher = expPattern.matcher(basicInfoResult);
        if (expMatcher.find()) {
            try {
                resume.setWorkExperienceYears(Integer.parseInt(expMatcher.group(1)));
            } catch (NumberFormatException e) {
                resume.setWorkExperienceYears(0);
            }
        } else {
            resume.setWorkExperienceYears(0);
        }

        // Extract education
        Pattern eduPattern = Pattern.compile("学历：(.*?)$", Pattern.MULTILINE);
        Matcher eduMatcher = eduPattern.matcher(basicInfoResult);
        if (eduMatcher.find()) {
            resume.setEducation(eduMatcher.group(1).trim());
        } else {
            resume.setEducation("Unknown");
        }
    }

    private List<WorkExperience> parseWorkExperiences(String workExpResult) {
        List<WorkExperience> experiences = new ArrayList<>();
        // Simple parsing logic, can be improved
        String[] parts = workExpResult.split("\n\n");
        for (String part : parts) {
            if (part.contains("公司：") && part.contains("职位：")) {
                WorkExperience experience = new WorkExperience();
                
                Pattern companyPattern = Pattern.compile("公司：(.*?)$", Pattern.MULTILINE);
                Matcher companyMatcher = companyPattern.matcher(part);
                if (companyMatcher.find()) {
                    experience.setCompany(companyMatcher.group(1).trim());
                }

                Pattern positionPattern = Pattern.compile("职位：(.*?)$", Pattern.MULTILINE);
                Matcher positionMatcher = positionPattern.matcher(part);
                if (positionMatcher.find()) {
                    experience.setPosition(positionMatcher.group(1).trim());
                }

                Pattern startDatePattern = Pattern.compile("开始时间：(.*?)$", Pattern.MULTILINE);
                Matcher startDateMatcher = startDatePattern.matcher(part);
                if (startDateMatcher.find()) {
                    experience.setStartDate(startDateMatcher.group(1).trim());
                }

                Pattern endDatePattern = Pattern.compile("结束时间：(.*?)$", Pattern.MULTILINE);
                Matcher endDateMatcher = endDatePattern.matcher(part);
                if (endDateMatcher.find()) {
                    experience.setEndDate(endDateMatcher.group(1).trim());
                }

                Pattern descPattern = Pattern.compile("描述：(.*?)$", Pattern.MULTILINE | Pattern.DOTALL);
                Matcher descMatcher = descPattern.matcher(part);
                if (descMatcher.find()) {
                    experience.setDescription(descMatcher.group(1).trim());
                }

                experiences.add(experience);
            }
        }
        return experiences;
    }

    private List<ProjectExperience> parseProjectExperiences(String projectExpResult) {
        List<ProjectExperience> experiences = new ArrayList<>();
        // Simple parsing logic, can be improved
        String[] parts = projectExpResult.split("\n\n");
        for (String part : parts) {
            if (part.contains("项目名称：") && part.contains("职责：")) {
                ProjectExperience experience = new ProjectExperience();
                
                Pattern namePattern = Pattern.compile("项目名称：(.*?)$", Pattern.MULTILINE);
                Matcher nameMatcher = namePattern.matcher(part);
                if (nameMatcher.find()) {
                    experience.setProjectName(nameMatcher.group(1).trim());
                }

                Pattern rolePattern = Pattern.compile("职责：(.*?)$", Pattern.MULTILINE);
                Matcher roleMatcher = rolePattern.matcher(part);
                if (roleMatcher.find()) {
                    experience.setRole(roleMatcher.group(1).trim());
                }

                Pattern startDatePattern = Pattern.compile("开始时间：(.*?)$", Pattern.MULTILINE);
                Matcher startDateMatcher = startDatePattern.matcher(part);
                if (startDateMatcher.find()) {
                    experience.setStartDate(startDateMatcher.group(1).trim());
                }

                Pattern endDatePattern = Pattern.compile("结束时间：(.*?)$", Pattern.MULTILINE);
                Matcher endDateMatcher = endDatePattern.matcher(part);
                if (endDateMatcher.find()) {
                    experience.setEndDate(endDateMatcher.group(1).trim());
                }

                Pattern descPattern = Pattern.compile("描述：(.*?)$", Pattern.MULTILINE | Pattern.DOTALL);
                Matcher descMatcher = descPattern.matcher(part);
                if (descMatcher.find()) {
                    experience.setDescription(descMatcher.group(1).trim());
                }

                Pattern techPattern = Pattern.compile("技术栈：(.*?)$", Pattern.MULTILINE);
                Matcher techMatcher = techPattern.matcher(part);
                if (techMatcher.find()) {
                    List<String> technologies = new ArrayList<>();
                    String techStr = techMatcher.group(1);
                    for (String tech : techStr.split("[,，]".trim())) {
                        if (!tech.trim().isEmpty()) {
                            technologies.add(tech.trim());
                        }
                    }
                    experience.setTechnologies(technologies);
                }

                experiences.add(experience);
            }
        }
        return experiences;
    }

    private String buildBasicInfoPrompt(String content) {
        StringBuilder promptBuilder = new StringBuilder();
        promptBuilder.append("# 简历基本信息提取\n");
        promptBuilder.append("请从以下简历内容中提取基本信息，包括姓名、工作年限和学历背景。\n");
        promptBuilder.append("\n## 简历内容\n");
        promptBuilder.append(content);
        promptBuilder.append("\n\n## 输出格式\n");
        promptBuilder.append("请按照以下格式输出：\n");
        promptBuilder.append("姓名：[姓名]\n");
        promptBuilder.append("工作年限：[X]年\n");
        promptBuilder.append("学历：[学历]\n");
        return promptBuilder.toString();
    }

    private String buildWorkExperiencePrompt(String content) {
        StringBuilder promptBuilder = new StringBuilder();
        promptBuilder.append("# 工作经历提取\n");
        promptBuilder.append("请从以下简历内容中提取工作经历，包括公司、职位、开始时间、结束时间和工作描述。\n");
        promptBuilder.append("\n## 简历内容\n");
        promptBuilder.append(content);
        promptBuilder.append("\n\n## 输出格式\n");
        promptBuilder.append("每个工作经历按照以下格式输出，多个工作经历用空行分隔：\n");
        promptBuilder.append("公司：[公司名称]\n");
        promptBuilder.append("职位：[职位名称]\n");
        promptBuilder.append("开始时间：[开始时间]\n");
        promptBuilder.append("结束时间：[结束时间]\n");
        promptBuilder.append("描述：[工作描述]\n");
        return promptBuilder.toString();
    }

    private String buildProjectExperiencePrompt(String content) {
        StringBuilder promptBuilder = new StringBuilder();
        promptBuilder.append("# 项目经历提取\n");
        promptBuilder.append("请从以下简历内容中提取项目经历，包括项目名称、职责、开始时间、结束时间、项目描述和技术栈。\n");
        promptBuilder.append("\n## 简历内容\n");
        promptBuilder.append(content);
        promptBuilder.append("\n\n## 输出格式\n");
        promptBuilder.append("每个项目经历按照以下格式输出，多个项目经历用空行分隔：\n");
        promptBuilder.append("项目名称：[项目名称]\n");
        promptBuilder.append("职责：[职责]\n");
        promptBuilder.append("开始时间：[开始时间]\n");
        promptBuilder.append("结束时间：[结束时间]\n");
        promptBuilder.append("描述：[项目描述]\n");
        promptBuilder.append("技术栈：[技术栈]\n");
        return promptBuilder.toString();
    }
}
