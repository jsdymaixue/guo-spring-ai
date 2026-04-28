package com.example.springaidemo.controller;

import com.example.springaidemo.exam.ExamGenerationRequest;
import com.example.springaidemo.exam.ExamGeneratorService;
import com.example.springaidemo.exam.ExamPaper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/exam")
public class ExamController {

    private final ExamGeneratorService examGeneratorService;

    @Autowired
    public ExamController(ExamGeneratorService examGeneratorService) {
        this.examGeneratorService = examGeneratorService;
    }

    @PostMapping("/generate")
    public ResponseEntity<Map<String, Object>> generateExam(@RequestBody ExamGenerationRequest request) {
        Map<String, Object> response = new HashMap<>();
        try {
            ExamPaper exam = examGeneratorService.generateExam(request);
            response.put("status", "success");
            response.put("data", exam);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("status", "error");
            response.put("message", e.getMessage());
            return ResponseEntity.internalServerError().body(response);
        }
    }

    @GetMapping("/subjects")
    public ResponseEntity<Map<String, Object>> getSubjects() {
        Map<String, Object> response = new HashMap<>();
        Map<String, String> subjects = new HashMap<>();
        subjects.put("chinese", "语文");
        subjects.put("math", "数学");
        subjects.put("english", "英语");
        subjects.put("morality", "道德与法治");
        response.put("status", "success");
        response.put("data", subjects);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/grades")
    public ResponseEntity<Map<String, Object>> getGrades() {
        Map<String, Object> response = new HashMap<>();
        response.put("status", "success");
        response.put("data", new int[]{1, 2, 3, 4, 5, 6});
        return ResponseEntity.ok(response);
    }

    @GetMapping("/difficulties")
    public ResponseEntity<Map<String, Object>> getDifficulties() {
        Map<String, Object> response = new HashMap<>();
        Map<String, String> difficulties = new HashMap<>();
        difficulties.put("basic", "基础");
        difficulties.put("intermediate", "提高");
        difficulties.put("advanced", "拓展");
        response.put("status", "success");
        response.put("data", difficulties);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/textbooks")
    public ResponseEntity<Map<String, Object>> getTextbooks() {
        Map<String, Object> response = new HashMap<>();
        Map<String, Map<String, String>> textbooks = new HashMap<>();
        
        Map<String, String> chineseBooks = new HashMap<>();
        chineseBooks.put("renjiao", "人教版（部编版）");
        textbooks.put("chinese", chineseBooks);
        
        Map<String, String> mathBooks = new HashMap<>();
        mathBooks.put("sujiao", "苏教版");
        mathBooks.put("renjiao", "人教版");
        textbooks.put("math", mathBooks);
        
        Map<String, String> englishBooks = new HashMap<>();
        englishBooks.put("yilin", "译林版");
        englishBooks.put("renjiao", "人教版");
        textbooks.put("english", englishBooks);
        
        Map<String, String> moralityBooks = new HashMap<>();
        moralityBooks.put("renjiao", "人教版（部编版）");
        textbooks.put("morality", moralityBooks);
        
        response.put("status", "success");
        response.put("data", textbooks);
        return ResponseEntity.ok(response);
    }
}