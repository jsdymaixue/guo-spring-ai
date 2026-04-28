package com.example.springaidemo.exam;

import com.example.springaidemo.client.KimiApiClient;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
public class ExamGeneratorService {

    private static final Logger logger = LoggerFactory.getLogger(ExamGeneratorService.class);

    private final KimiApiClient kimiApiClient;

    @Autowired
    public ExamGeneratorService(KimiApiClient kimiApiClient) {
        this.kimiApiClient = kimiApiClient;
    }

    public ExamPaper generateExam(ExamGenerationRequest request) {
        try {
            validateRequest(request);
            
            String prompt = buildPrompt(request);
            logger.info("========== 调用大模型提示词开始 ==========");
            logger.info("学科: {}, 年级: {}, 难度: {}, 题目数量: {}", 
                       request.getSubject(), request.getGrade(), 
                       request.getDifficulty(), request.getQuestionCount());
            logger.info("提示词内容:\n{}", prompt);
            logger.info("========== 调用大模型提示词结束 ==========");
            
            String result = kimiApiClient.generateText(prompt);
            logger.info("大模型返回结果长度: {} 字符", result.length());
            logger.debug("大模型返回结果:\n{}", result);
            
            ExamPaper exam = parseExamResult(result, request);
            
            if (exam.getQuestions().isEmpty()) {
                logger.warn("解析结果为空，尝试使用默认题目填充");
                exam.setQuestions(generateFallbackQuestions(request));
            }
            
            return exam;
        } catch (Exception e) {
            logger.error("试卷生成失败: {}", e.getMessage(), e);
            throw new RuntimeException("试卷生成失败: " + e.getMessage(), e);
        }
    }
    
    private void validateRequest(ExamGenerationRequest request) {
        if (request.getSubject() == null || request.getSubject().isEmpty()) {
            throw new IllegalArgumentException("学科不能为空");
        }
        if (request.getGrade() < 1 || request.getGrade() > 6) {
            throw new IllegalArgumentException("年级必须在1-6之间");
        }
        if (request.getQuestionCount() <= 0 || request.getQuestionCount() > 50) {
            throw new IllegalArgumentException("题目数量必须在1-50之间");
        }
        if (request.getDuration() <= 0 || request.getDuration() > 300) {
            throw new IllegalArgumentException("考试时长必须在1-300分钟之间");
        }
        if (request.getDifficulty() == null || request.getDifficulty().isEmpty()) {
            request.setDifficulty("basic");
        }
    }
    
    private List<Question> generateFallbackQuestions(ExamGenerationRequest request) {
        List<Question> questions = new ArrayList<>();
        String subjectName = getSubjectName(request.getSubject());
        
        for (int i = 1; i <= Math.min(request.getQuestionCount(), 10); i++) {
            Question q = new Question();
            q.setId(UUID.randomUUID().toString());
            q.setType("选择题");
            q.setContent("这是第" + i + "题，关于" + subjectName + "的" + getDifficultyName(request.getDifficulty()) + "难度题目");
            q.setOptions(List.of("选项A", "选项B", "选项C", "选项D"));
            q.setAnswer("A");
            q.setAnalysis("这是参考答案和解析");
            q.setScore(2);
            questions.add(q);
        }
        return questions;
    }

    private String buildPrompt(ExamGenerationRequest request) {
        StringBuilder prompt = new StringBuilder();
        prompt.append("# 小学生试卷生成\n\n");
        
        // 添加教材版本信息
        String subjectName = getSubjectName(request.getSubject());
        String textbookInfo = getTextbookInfo(request.getSubject(), request.getTextbookVersion());
        
        prompt.append("请为小学").append(request.getGrade()).append("年级生成一份")
              .append(subjectName).append("试卷。\n");
        prompt.append("教材版本：").append(textbookInfo).append("\n\n");
        
        prompt.append("## 难度等级：").append(getDifficultyName(request.getDifficulty())).append("\n\n");
        
        prompt.append("## 学科要求：\n");
        prompt.append(getSubjectRequirements(request.getSubject(), request.getGrade()));
        
        prompt.append("\n## 格式要求：\n");
        prompt.append("1. 题目数量：").append(request.getQuestionCount()).append("道\n");
        prompt.append("2. 语言要适合").append(request.getGrade()).append("年级学生理解\n");
        prompt.append("3. 知识点覆盖该年级核心内容\n");
        prompt.append("4. 题目难度适中，符合").append(getDifficultyName(request.getDifficulty())).append("水平\n\n");
        
        prompt.append("## 输出格式：\n");
        prompt.append(getOutputFormat(request.getSubject()));
        
        return prompt.toString();
    }

    private String getSubjectName(String subject) {
        return switch (subject) {
            case "chinese" -> "语文";
            case "math" -> "数学";
            case "english" -> "英语";
            case "morality" -> "道德与法治";
            default -> subject;
        };
    }

    private String getDifficultyName(String difficulty) {
        return switch (difficulty) {
            case "basic" -> "基础";
            case "intermediate" -> "提高";
            case "advanced" -> "拓展";
            default -> difficulty;
        };
    }

    private String getTextbookInfo(String subject, String version) {
        if (version != null && !version.isEmpty()) {
            return version;
        }
        
        // 默认教材版本
        return switch (subject) {
            case "chinese", "morality" -> "人教版（部编版）";
            case "math" -> "苏教版";
            case "english" -> "译林版";
            default -> "通用版";
        };
    }

    private String getSubjectRequirements(String subject, int grade) {
        return switch (subject) {
            case "chinese" -> getChineseRequirements(grade);
            case "math" -> getMathRequirements(grade);
            case "english" -> getEnglishRequirements(grade);
            case "morality" -> getMoralityRequirements(grade);
            default -> "";
        };
    }

    private String getChineseRequirements(int grade) {
        StringBuilder sb = new StringBuilder();
        sb.append("- 依据人教版（部编版）全国统一教材内容\n");
        sb.append("- 覆盖").append(grade).append("年级教学大纲要求的知识点和能力目标\n");
        sb.append("- 包含基础知识、阅读理解、写作表达等模块\n");
        if (grade <= 2) {
            sb.append("- 重点考察拼音、汉字书写、词语理解和简单句式\n");
        } else if (grade <= 4) {
            sb.append("- 重点考察阅读理解、段落分析和短文写作\n");
        } else {
            sb.append("- 重点考察阅读理解深度、文学鉴赏和作文写作\n");
        }
        return sb.toString();
    }

    private String getMathRequirements(int grade) {
        StringBuilder sb = new StringBuilder();
        sb.append("- 依据苏教版教材内容命题\n");
        if (grade >= 4 && grade <= 6) {
            sb.append("- 关注2026年秋季新教材变化部分\n");
        }
        sb.append("- 体现数学核心素养：计算能力、问题解决、逻辑思维\n");
        if (grade <= 2) {
            sb.append("- 重点考察20以内加减法、乘法口诀、简单应用题\n");
        } else if (grade <= 4) {
            sb.append("- 重点考察四则运算、分数、小数、图形认识\n");
        } else {
            sb.append("- 重点考察分数运算、比例、方程、几何图形\n");
        }
        return sb.toString();
    }

    private String getEnglishRequirements(int grade) {
        StringBuilder sb = new StringBuilder();
        sb.append("- 依据译林版教材内容命题\n");
        sb.append("- 注重语言运用能力考察\n");
        sb.append("- 包含听力理解、词汇、语法、阅读理解和书面表达\n");
        if (grade <= 2) {
            sb.append("- 重点考察字母、基础词汇、简单对话\n");
        } else if (grade <= 4) {
            sb.append("- 重点考察词汇积累、基本句型、简单阅读理解\n");
        } else {
            sb.append("- 重点考察语法知识、阅读理解、书面表达\n");
        }
        return sb.toString();
    }

    private String getMoralityRequirements(int grade) {
        StringBuilder sb = new StringBuilder();
        sb.append("- 依据人教版（部编版）道德与法治教材内容\n");
        sb.append("- 考察学生品德修养、行为规范、社会责任\n");
        if (grade <= 2) {
            sb.append("- 重点考察行为习惯、礼貌用语、家庭关系\n");
        } else if (grade <= 4) {
            sb.append("- 重点考察班级集体、校园生活、公共规则\n");
        } else {
            sb.append("- 重点考察社会责任、法律常识、国家意识\n");
        }
        return sb.toString();
    }

    private String getOutputFormat(String subject) {
        StringBuilder sb = new StringBuilder();
        
        switch (subject) {
            case "chinese" -> {
                sb.append("### 试卷标题：\n[试卷标题]\n\n");
                sb.append("### 考试时长：\n[时长]分钟\n\n");
                sb.append("### 满分：\n[分数]分\n\n");
                sb.append("### 一、选择题（每题2分，共Y分）\n");
                sb.append("1. [题目内容]\n   A. [选项A] B. [选项B] C. [选项C] D. [选项D]\n\n");
                sb.append("### 二、填空题（每题2分，共Y分）\n");
                sb.append("1. [题目内容] ______\n\n");
                sb.append("### 三、阅读理解（共X分）\n");
                sb.append("## 阅读短文\n");
                sb.append("[短文内容]\n\n");
                sb.append("## 根据短文回答问题\n");
                sb.append("1. [问题1]\n\n");
                sb.append("2. [问题2]\n\n");
                sb.append("### 四、写作表达（共X分）\n");
                sb.append("[写作题目]\n要求：[写作要求]\n\n");
                sb.append("### 参考答案与评分标准：\n");
                sb.append("一、选择题\n");
                sb.append("1. [答案]（2分）\n\n");
                sb.append("二、填空题\n");
                sb.append("1. [答案]（2分）\n\n");
                sb.append("三、阅读理解\n");
                sb.append("1. [答案]（X分）\n\n");
                sb.append("四、写作表达评分标准：\n");
                sb.append("- 优秀（X分）：中心明确，内容具体，语句通顺，书写工整\n");
                sb.append("- 良好（X分）：中心较明确，内容较具体，语句较通顺\n");
                sb.append("- 及格（X分）：有一定内容，语句基本通顺\n");
            }
            case "math" -> {
                sb.append("### 试卷标题：\n[试卷标题]\n\n");
                sb.append("### 考试时长：\n[时长]分钟\n\n");
                sb.append("### 满分：\n[分数]分\n\n");
                sb.append("### 一、计算题（每题X分，共Y分）\n");
                sb.append("1. [算式] = ______\n\n");
                sb.append("### 二、填空题（每题X分，共Y分）\n");
                sb.append("1. [题目内容] = ______\n\n");
                sb.append("### 三、选择题（每题X分，共Y分）\n");
                sb.append("1. [题目内容]\n   A. [选项A] B. [选项B] C. [选项C] D. [选项D]\n\n");
                sb.append("### 四、应用题（每题X分，共Y分）\n");
                sb.append("1. [题目内容]\n\n");
                sb.append("### 参考答案与评分标准：\n");
                sb.append("一、计算题\n");
                sb.append("1. [答案]（X分，过程正确得全分，结果错误扣X分）\n\n");
                sb.append("二、填空题\n");
                sb.append("1. [答案]（X分）\n\n");
                sb.append("三、选择题\n");
                sb.append("1. [答案]（X分）\n\n");
                sb.append("四、应用题\n");
                sb.append("1. [解答过程]（X分，列式正确得X分，计算正确得X分，答语完整得X分）\n");
            }
            case "english" -> {
                sb.append("### 试卷标题：\n[试卷标题]\n\n");
                sb.append("### 考试时长：\n[时长]分钟\n\n");
                sb.append("### 满分：\n[分数]分\n\n");
                sb.append("### 一、听力部分（每题X分，共Y分）\n");
                sb.append("1. [听力内容描述]\n   A. [选项A] B. [选项B] C. [选项C]\n\n");
                sb.append("### 二、词汇（每题X分，共Y分）\n");
                sb.append("1. 根据中文写英文：______\n\n");
                sb.append("### 三、语法（每题X分，共Y分）\n");
                sb.append("1. 选择正确答案：[句子]\n   A. [选项A] B. [选项B] C. [选项C]\n\n");
                sb.append("### 四、阅读理解（每题X分，共Y分）\n");
                sb.append("阅读短文，回答问题：\n[短文]\n");
                sb.append("1. [问题]\n\n");
                sb.append("### 五、书面表达（共X分）\n");
                sb.append("[写作题目]\n\n");
                sb.append("### 参考答案与评分标准：\n");
                sb.append("一、听力\n");
                sb.append("1. [答案]（X分）\n\n");
                sb.append("二、词汇\n");
                sb.append("1. [答案]（X分）\n\n");
                sb.append("三、语法\n");
                sb.append("1. [答案]（X分）\n\n");
                sb.append("四、阅读理解\n");
                sb.append("1. [答案]（X分）\n\n");
                sb.append("五、书面表达评分标准：\n");
                sb.append("- 优秀（X分）：\n");
                sb.append("- 良好（X分）：\n");
                sb.append("- 及格（X分）：\n");
            }
            case "morality" -> {
                sb.append("### 试卷标题：\n[试卷标题]\n\n");
                sb.append("### 考试时长：\n[时长]分钟\n\n");
                sb.append("### 满分：\n[分数]分\n\n");
                sb.append("### 一、填空题（每题X分，共Y分）\n");
                sb.append("1. [题目内容] ______\n\n");
                sb.append("### 二、选择题（每题X分，共Y分）\n");
                sb.append("1. [题目内容]\n   A. [选项A] B. [选项B] C. [选项C] D. [选项D]\n\n");
                sb.append("### 三、判断题（每题X分，共Y分）\n");
                sb.append("1. [题目内容]（  ）\n\n");
                sb.append("### 四、简答题（每题X分，共Y分）\n");
                sb.append("1. [问题]\n\n");
                sb.append("### 参考答案与评分标准：\n");
                sb.append("一、填空题\n");
                sb.append("1. [答案]（X分）\n\n");
                sb.append("二、选择题\n");
                sb.append("1. [答案]（X分）\n\n");
                sb.append("三、判断题\n");
                sb.append("1. [答案]（X分）\n\n");
                sb.append("四、简答题\n");
                sb.append("1. [答案要点]（X分，答出要点即可得分）\n");
            }
            default -> {
                sb.append("### 试卷标题：\n[试卷标题]\n\n");
                sb.append("### 考试时长：\n[时长]分钟\n\n");
                sb.append("### 满分：\n[分数]分\n\n");
                sb.append("### 一、选择题（每题X分，共Y分）\n");
                sb.append("1. [题目]\n   A. [A] B. [B] C. [C] D. [D]\n\n");
                sb.append("### 二、填空题（每题X分，共Y分）\n");
                sb.append("1. [题目] ______\n\n");
                sb.append("### 三、解答题（每题X分，共Y分）\n");
                sb.append("1. [题目]\n\n");
                sb.append("### 参考答案：\n");
                sb.append("一、选择题\n");
                sb.append("1. [答案]\n\n");
            }
        }
        
        return sb.toString();
    }

    private ExamPaper parseExamResult(String result, ExamGenerationRequest request) {
        ExamPaper exam = new ExamPaper();
        exam.setId(UUID.randomUUID().toString());
        exam.setSubject(request.getSubject());
        exam.setGrade(request.getGrade());
        exam.setDifficulty(request.getDifficulty());
        exam.setCreatedAt(LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
        exam.setDuration(request.getDuration());
        
        exam.setTitle(parseTitle(result, request));
        exam.setDescription(parseDescription(result));
        exam.setReadingPassage(parseReadingPassage(result));
        
        List<Question> questions = new ArrayList<>();
        questions.addAll(parseQuestions(result));
        
        Map<String, String> answers = parseAnswers(result);
        Map<String, String> analyses = parseAnalyses(result);
        
        for (Question q : questions) {
            String answer = answers.get(String.valueOf(questions.indexOf(q) + 1));
            String analysis = analyses.get(String.valueOf(questions.indexOf(q) + 1));
            if (answer != null && !answer.isEmpty()) {
                q.setAnswer(answer);
            }
            if (analysis != null && !analysis.isEmpty()) {
                q.setAnalysis(analysis);
            }
        }
        
        exam.setQuestions(questions);
        exam.setTotalScore(calculateTotalScore(questions));
        
        return exam;
    }

    private String parseTitle(String result, ExamGenerationRequest request) {
        Pattern pattern = Pattern.compile("试卷标题：\\s*(.+?)\\s*\\n");
        Matcher matcher = pattern.matcher(result);
        if (matcher.find()) {
            return matcher.group(1).trim();
        }
        return "小学" + request.getGrade() + "年级" + getSubjectName(request.getSubject()) + "试卷";
    }
    
    private String parseDescription(String result) {
        StringBuilder description = new StringBuilder();
        
        Pattern durationPattern = Pattern.compile("考试时长：\\s*(\\d+)\\s*分钟");
        Matcher durationMatcher = durationPattern.matcher(result);
        if (durationMatcher.find()) {
            description.append("考试时长：").append(durationMatcher.group(1)).append("分钟\n");
        }
        
        Pattern scorePattern = Pattern.compile("满分：\\s*(\\d+)\\s*分");
        Matcher scoreMatcher = scorePattern.matcher(result);
        if (scoreMatcher.find()) {
            description.append("满分：").append(scoreMatcher.group(1)).append("分\n");
        }
        
        return description.length() > 0 ? description.toString().trim() : null;
    }
    
    private Map<String, String> parseAnswers(String result) {
        Map<String, String> answers = new HashMap<>();
        
        int start = result.indexOf("参考答案");
        if (start == -1) {
            start = result.indexOf("答案：");
        }
        
        if (start != -1) {
            String answerSection = result.substring(start);
            Pattern pattern = Pattern.compile("(\\d+)\\.\\s*答案：\\s*([^\\n]+)");
            Matcher matcher = pattern.matcher(answerSection);
            
            while (matcher.find()) {
                answers.put(matcher.group(1), matcher.group(2).trim());
            }
            
            if (answers.isEmpty()) {
                Pattern pattern2 = Pattern.compile("(\\d+)\\.\\s*([A-Da-d])");
                matcher = pattern2.matcher(answerSection);
                while (matcher.find()) {
                    answers.put(matcher.group(1), matcher.group(2).toUpperCase());
                }
            }
        }
        
        return answers;
    }
    
    private Map<String, String> parseAnalyses(String result) {
        Map<String, String> analyses = new HashMap<>();
        
        int start = result.indexOf("评分标准");
        if (start == -1) {
            start = result.indexOf("解析：");
        }
        
        if (start != -1) {
            String analysisSection = result.substring(start);
            Pattern pattern = Pattern.compile("(\\d+)\\.\\s*(.+?)(?=\\n\\d+\\.|\\n###|$)", Pattern.DOTALL);
            Matcher matcher = pattern.matcher(analysisSection);
            
            while (matcher.find()) {
                String key = matcher.group(1);
                String value = matcher.group(2).trim().replaceAll("\\s+", " ");
                analyses.put(key, value);
            }
        }
        
        return analyses;
    }
    
    private String parseReadingPassage(String result) {
        int start = result.indexOf("## 阅读短文");
        if (start == -1) {
            start = result.indexOf("阅读短文");
        }
        
        if (start != -1) {
            int contentStart = result.indexOf("\n", start);
            if (contentStart == -1) {
                contentStart = start + "阅读短文".length();
            } else {
                contentStart++;
            }
            
            int end = result.indexOf("## 根据短文回答问题");
            if (end == -1) {
                end = result.indexOf("### 四、");
            }
            if (end == -1) {
                end = result.indexOf("### 写作");
            }
            if (end == -1) {
                end = result.length();
            }
            
            String passage = result.substring(contentStart, end).trim();
            if (passage.length() > 50) {
                return passage;
            }
        }
        
        return null;
    }

    private List<Question> parseQuestions(String result) {
        List<Question> questions = new ArrayList<>();
        
        // 解析选择题
        questions.addAll(parseChoiceQuestions(result));
        
        // 解析填空题
        questions.addAll(parseFillBlankQuestions(result));
        
        // 解析解答题/计算题/阅读理解等
        questions.addAll(parseAnswerQuestions(result));
        
        return questions;
    }

    private List<Question> parseChoiceQuestions(String result) {
        List<Question> questions = new ArrayList<>();
        Pattern pattern = Pattern.compile("(\\d+)\\.\\s([^\\n]+)\\n\\s*(?:A\\.\\s([^\\n]+)\\s+B\\.\\s([^\\n]+)\\s+C\\.\\s([^\\n]+)(?:\\s+D\\.\\s([^\\n]+))?)");
        Matcher matcher = pattern.matcher(result);
        
        while (matcher.find()) {
            Question q = new Question();
            q.setId(UUID.randomUUID().toString());
            q.setType("选择题");
            q.setContent(matcher.group(2));
            List<String> options = new ArrayList<>();
            options.add(matcher.group(3));
            options.add(matcher.group(4));
            options.add(matcher.group(5));
            if (matcher.group(6) != null) {
                options.add(matcher.group(6));
            }
            q.setOptions(options);
            q.setScore(2);
            questions.add(q);
        }
        
        return questions;
    }

    private List<Question> parseFillBlankQuestions(String result) {
        List<Question> questions = new ArrayList<>();
        Pattern pattern = Pattern.compile("(\\d+)\\.\\s([^\\n]+)______");
        Matcher matcher = pattern.matcher(result);
        
        while (matcher.find()) {
            Question q = new Question();
            q.setId(UUID.randomUUID().toString());
            q.setType("填空题");
            q.setContent(matcher.group(2));
            q.setScore(2);
            questions.add(q);
        }
        
        return questions;
    }

    private List<Question> parseAnswerQuestions(String result) {
        List<Question> questions = new ArrayList<>();
        Pattern pattern = Pattern.compile("### [一|二|三|四|五]、(\\S+)");
        Matcher matcher = pattern.matcher(result);
        
        int lastMatchEnd = 0;
        while (matcher.find()) {
            String sectionName = matcher.group(1);
            if (sectionName.contains("计算") || sectionName.contains("应用") || 
                sectionName.contains("阅读") || sectionName.contains("写作") ||
                sectionName.contains("简答")) {
                // 获取当前section的结束位置
                int sectionStart = matcher.start();
                int nextSectionStart = result.indexOf("### ", sectionStart + 4);
                if (nextSectionStart == -1) {
                    nextSectionStart = result.length();
                }
                
                String sectionContent = result.substring(sectionStart, nextSectionStart);
                Pattern qPattern = Pattern.compile("(\\d+)\\.\\s([^\\n]+)");
                Matcher qMatcher = qPattern.matcher(sectionContent);
                
                while (qMatcher.find()) {
                    Question q = new Question();
                    q.setId(UUID.randomUUID().toString());
                    q.setType(sectionName.contains("计算") ? "计算题" : 
                             sectionName.contains("应用") ? "应用题" :
                             sectionName.contains("阅读") ? "阅读理解" :
                             sectionName.contains("写作") ? "写作题" : "解答题");
                    q.setContent(qMatcher.group(2));
                    q.setScore(sectionName.contains("写作") ? 20 : 5);
                    questions.add(q);
                }
            }
            lastMatchEnd = matcher.end();
        }
        
        return questions;
    }

    private int calculateTotalScore(List<Question> questions) {
        return 100;
    }
}