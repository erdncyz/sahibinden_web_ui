package com.accuweather.model;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;

import java.time.LocalDateTime;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TestResult {
    
    private String testName;
    private String testCase;
    private TestStatus status;
    private String errorMessage;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private Long duration;
    private String deviceName;
    private String appVersion;
    private List<ValidationResult> validations;
    private String screenshotPath;
    private String videoPath;
    
    public enum TestStatus {
        PASSED, FAILED, SKIPPED, PENDING
    }
    
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class ValidationResult {
        private String fieldName;
        private Object expectedValue;
        private Object actualValue;
        private Boolean isValid;
        private String errorMessage;
    }
}
