package com.accuweather.controller;

import com.accuweather.model.TestResult;
import com.accuweather.service.ReportService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST Controller for test reporting
 * Implements MVC pattern
 */
@Slf4j
@RestController
@RequestMapping("/api/reports")
@RequiredArgsConstructor
public class ReportController {
    
    private final ReportService reportService;
    
    /**
     * Generate HTML report
     */
    @PostMapping(value = "/generate", produces = MediaType.TEXT_HTML_VALUE)
    public ResponseEntity<String> generateReport(@RequestBody List<TestResult> testResults) {
        log.info("Generating report for {} test results", testResults.size());
        
        String htmlReport = reportService.generateHtmlReport(testResults);
        
        return ResponseEntity.ok()
                .contentType(MediaType.TEXT_HTML)
                .body(htmlReport);
    }
    
    /**
     * Save report to local file
     */
    @PostMapping("/save")
    public ResponseEntity<String> saveReport(@RequestBody List<TestResult> testResults) {
        log.info("Saving report for {} test results", testResults.size());
        
        String reportPath = reportService.saveReportToFile(testResults);
        
        return ResponseEntity.ok("Report saved to: " + reportPath);
    }
    
    /**
     * Generate, save and send report
     */
    @PostMapping("/complete")
    public ResponseEntity<String> generateAndSendReport(@RequestBody List<TestResult> testResults) {
        log.info("Generating and sending complete report for {} test results", testResults.size());
        
        String reportPath = reportService.generateAndSendReport(testResults);
        
        return ResponseEntity.ok("Report generated and saved to: " + reportPath);
    }
}
