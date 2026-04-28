package com.example.springaidemo.resume;

public class ResumeParseException extends Exception {
    public ResumeParseException(String message) {
        super(message);
    }
    
    public ResumeParseException(String message, Throwable cause) {
        super(message, cause);
    }
}
