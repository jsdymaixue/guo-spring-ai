package com.example.springaidemo.controller;

import com.example.springaidemo.resume.*;
import com.example.springaidemo.resume.ResumeParseException;
import com.example.springaidemo.resume.EvaluationResult;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/resume")
public class ResumeController {
    
    private final AiResumeParser resumeParser;
    private final AiSkillTagger skillTagger;
    private final AiResumeScoringModel scoringModel;
    
    @Autowired
    public ResumeController(AiResumeParser resumeParser, AiSkillTagger skillTagger, AiResumeScoringModel scoringModel) {
        this.resumeParser = resumeParser;
        this.skillTagger = skillTagger;
        this.scoringModel = scoringModel;
    }
    
    @PostMapping("/upload")
    public ResponseEntity<?> uploadResume(@RequestParam("file") MultipartFile file, 
                                         @RequestParam(value = "jobDescription", required = false) String jobDescription) {
        try {
            // Validate file
            if (file.isEmpty()) {
                return ResponseEntity.badRequest().body(createErrorResponse("FILE_EMPTY", "File cannot be empty"));
            }
            
            // Check file type
            String contentType = file.getContentType();
            if (!isValidFileType(contentType)) {
                return ResponseEntity.badRequest().body(createErrorResponse("INVALID_FILE_TYPE", "Only PDF, Word, and TXT files are allowed"));
            }
            
            // Save file temporarily
            File tempFile = saveTempFile(file);
            
            try {
                // Parse resume
                Resume resume = resumeParser.parse(tempFile);
                
                // Tag skills
                String content = extractContentFromFile(tempFile);
                resume.setSkills(skillTagger.tagSkills(content));
                
                // Score resume
                EvaluationResult evaluationResult = scoringModel.score(resume, jobDescription);
                resume.setEvaluationResult(evaluationResult);
                
                // Return result
                return ResponseEntity.ok(createSuccessResponse(resume));
            } finally {
                // Clean up temporary file
                tempFile.delete();
            }
            
        } catch (ResumeParseException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(createErrorResponse("PARSE_ERROR", "Failed to parse resume: " + e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(createErrorResponse("INTERNAL_ERROR", "Unexpected error: " + e.getMessage()));
        }
    }
    
    @GetMapping("/health")
    public ResponseEntity<?> healthCheck() {
        return ResponseEntity.ok(createSuccessResponse("Resume evaluation service is running"));
    }
    
    private boolean isValidFileType(String contentType) {
        return contentType != null && (
            contentType.equals("application/pdf") ||
            contentType.equals("application/msword") ||
            contentType.equals("application/vnd.openxmlformats-officedocument.wordprocessingml.document") ||
            contentType.equals("text/plain")
        );
    }
    
    private File saveTempFile(MultipartFile file) throws IOException {
        Path tempPath = Files.createTempFile("resume", ".temp");
        Files.copy(file.getInputStream(), tempPath, StandardCopyOption.REPLACE_EXISTING);
        return tempPath.toFile();
    }
    
    private String extractContentFromFile(File file) throws Exception {
        // Use Tika to extract content
        org.apache.tika.Tika tika = new org.apache.tika.Tika();
        return tika.parseToString(file);
    }
    
    private Map<String, Object> createSuccessResponse(Object data) {
        Map<String, Object> response = new HashMap<>();
        response.put("status", "success");
        response.put("data", data);
        response.put("timestamp", System.currentTimeMillis());
        return response;
    }
    
    private Map<String, Object> createErrorResponse(String code, String message) {
        Map<String, Object> response = new HashMap<>();
        response.put("status", "error");
        response.put("code", code);
        response.put("message", message);
        response.put("timestamp", System.currentTimeMillis());
        return response;
    }
}
