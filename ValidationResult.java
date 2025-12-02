package com.example.dataquality.model;

import java.util.List;
import java.util.Map;

public class ValidationResult {
    private String ruleName;
    private String ruleType;
    private Boolean passed;
    private String message;
    private Integer violationCount;
    private Double violationPercentage;
    private List<Map<String, Object>> violationExamples;
    private String severity;

    public ValidationResult() {}

    public ValidationResult(String ruleName, String ruleType, Boolean passed,
                            String message, Integer violationCount, Double violationPercentage,
                            List<Map<String, Object>> violationExamples, String severity) {
        this.ruleName = ruleName;
        this.ruleType = ruleType;
        this.passed = passed;
        this.message = message;
        this.violationCount = violationCount;
        this.violationPercentage = violationPercentage;
        this.violationExamples = violationExamples;
        this.severity = severity;
    }

    // Getters and Setters
    public String getRuleName() { return ruleName; }
    public void setRuleName(String ruleName) { this.ruleName = ruleName; }

    public String getRuleType() { return ruleType; }
    public void setRuleType(String ruleType) { this.ruleType = ruleType; }

    public Boolean getPassed() { return passed; }
    public void setPassed(Boolean passed) { this.passed = passed; }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }

    public Integer getViolationCount() { return violationCount; }
    public void setViolationCount(Integer violationCount) { this.violationCount = violationCount; }

    public Double getViolationPercentage() { return violationPercentage; }
    public void setViolationPercentage(Double violationPercentage) { this.violationPercentage = violationPercentage; }

    public List<Map<String, Object>> getViolationExamples() { return violationExamples; }
    public void setViolationExamples(List<Map<String, Object>> violationExamples) { this.violationExamples = violationExamples; }

    public String getSeverity() { return severity; }
    public void setSeverity(String severity) { this.severity = severity; }
}
