package com.accuweather.service;

import com.accuweather.model.TestResult;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Service for generating and sending test reports
 * Implements Service Layer pattern
 */
@Slf4j
@Service
public class ReportService {
    
    
    @Value("${reporting.local.path:/tmp/reports}")
    private String localReportPath;
    
    /**
     * Generate HTML report
     */
    public String generateHtmlReport(List<TestResult> testResults) {
        StringBuilder html = new StringBuilder();
        
        html.append("<!DOCTYPE html>");
        html.append("<html><head>");
        html.append("<title>AccuWeather Test Report</title>");
        html.append("<style>");
        html.append("body { font-family: Arial, sans-serif; margin: 20px; }");
        html.append(".header { background-color: #f0f0f0; padding: 20px; border-radius: 5px; }");
        html.append(".test-result { margin: 10px 0; padding: 10px; border: 1px solid #ddd; border-radius: 5px; }");
        html.append(".passed { background-color: #d4edda; border-color: #c3e6cb; }");
        html.append(".failed { background-color: #f8d7da; border-color: #f5c6cb; }");
        html.append(".summary { background-color: #e2e3e5; padding: 15px; border-radius: 5px; margin: 20px 0; }");
        html.append("</style>");
        html.append("</head><body>");
        
        // Header
        html.append("<div class='header'>");
        html.append("<h1>AccuWeather Test Automation Report</h1>");
        html.append("<p>Generated on: ").append(LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"))).append("</p>");
        html.append("</div>");
        
        // Summary
        long passedCount = testResults.stream().mapToLong(r -> r.getStatus() == TestResult.TestStatus.PASSED ? 1 : 0).sum();
        long failedCount = testResults.stream().mapToLong(r -> r.getStatus() == TestResult.TestStatus.FAILED ? 1 : 0).sum();
        
        html.append("<div class='summary'>");
        html.append("<h2>Test Summary</h2>");
        html.append("<p>Total Tests: ").append(testResults.size()).append("</p>");
        html.append("<p>Passed: ").append(passedCount).append("</p>");
        html.append("<p>Failed: ").append(failedCount).append("</p>");
        html.append("<p>Success Rate: ").append(String.format("%.1f%%", (double) passedCount / testResults.size() * 100)).append("</p>");
        html.append("</div>");
        
        // Test Results
        html.append("<h2>Test Results</h2>");
        for (TestResult result : testResults) {
            String statusClass = result.getStatus() == TestResult.TestStatus.PASSED ? "passed" : "failed";
            html.append("<div class='test-result ").append(statusClass).append("'>");
            html.append("<h3>").append(result.getTestName()).append("</h3>");
            html.append("<p><strong>Status:</strong> ").append(result.getStatus()).append("</p>");
            html.append("<p><strong>Test Case:</strong> ").append(result.getTestCase()).append("</p>");
            html.append("<p><strong>Device:</strong> ").append(result.getDeviceName()).append("</p>");
            html.append("<p><strong>Duration:</strong> ").append(result.getDuration()).append(" ms</p>");
            if (result.getErrorMessage() != null) {
                html.append("<p><strong>Error:</strong> ").append(result.getErrorMessage()).append("</p>");
            }
            html.append("</div>");
        }
        
        html.append("</body></html>");
        
        return html.toString();
    }
    
    /**
     * Save report to local file
     */
    public String saveReportToFile(List<TestResult> testResults) {
        try {
            String fileName = "test-report-" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd-HH-mm-ss")) + ".html";
            String filePath = localReportPath + "/" + fileName;
            
            // Create directory if it doesn't exist
            File directory = new File(localReportPath);
            if (!directory.exists()) {
                directory.mkdirs();
            }
            
            FileWriter writer = new FileWriter(filePath);
            writer.write(generateHtmlReport(testResults));
            writer.close();
            
            log.info("Report saved to: {}", filePath);
            return filePath;
            
        } catch (IOException e) {
            log.error("Error saving report to file: {}", e.getMessage());
            throw new RuntimeException("Failed to save report", e);
        }
    }
    
    /**
     * Generate and save report
     */
    public String generateAndSendReport(List<TestResult> testResults) {
        return saveReportToFile(testResults);
    }
}
