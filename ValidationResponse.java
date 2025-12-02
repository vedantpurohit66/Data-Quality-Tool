package com.example.dataquality.dto;

import com.example.dataquality.model.ValidationResult;
import java.util.List;

public class ValidationResponse {
    private Boolean overallPassed;
    private Integer totalRules;
    private Integer passedRules;
    private Integer failedRules;
    private Double overallScore;
    private List<ValidationResult> results;
    private Long timestamp;
    private String message;

    public ValidationResponse() {}

    // Getters and Setters
    public Boolean getOverallPassed() { return overallPassed; }
    public void setOverallPassed(Boolean overallPassed) { this.overallPassed = overallPassed; }

    public Integer getTotalRules() { return totalRules; }
    public void setTotalRules(Integer totalRules) { this.totalRules = totalRules; }

    public Integer getPassedRules() { return passedRules; }
    public void setPassedRules(Integer passedRules) { this.passedRules = passedRules; }

    public Integer getFailedRules() { return failedRules; }
    public void setFailedRules(Integer failedRules) { this.failedRules = failedRules; }

    public Double getOverallScore() { return overallScore; }
    public void setOverallScore(Double overallScore) { this.overallScore = overallScore; }

    public List<ValidationResult> getResults() { return results; }
    public void setResults(List<ValidationResult> results) { this.results = results; }

    public Long getTimestamp() { return timestamp; }
    public void setTimestamp(Long timestamp) { this.timestamp = timestamp; }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
}
