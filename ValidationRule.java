package com.example.dataquality.dto;

import javax.validation.constraints.NotBlank;
import java.util.Map;

public class ValidationRule {
    @NotBlank(message = "Rule name is required")
    private String ruleName;

    @NotBlank(message = "Rule type is required")
    private String ruleType; // "NOT_NULL", "UNIQUE", "RANGE", "PATTERN", "CUSTOM"

    private String column;
    private Map<String, Object> parameters;
    private String severity; // "ERROR", "WARNING", "INFO"
    private String description;

    public ValidationRule() {}

    // Getters and Setters
    public String getRuleName() { return ruleName; }
    public void setRuleName(String ruleName) { this.ruleName = ruleName; }

    public String getRuleType() { return ruleType; }
    public void setRuleType(String ruleType) { this.ruleType = ruleType; }

    public String getColumn() { return column; }
    public void setColumn(String column) { this.column = column; }

    public Map<String, Object> getParameters() { return parameters; }
    public void setParameters(Map<String, Object> parameters) { this.parameters = parameters; }

    public String getSeverity() { return severity; }
    public void setSeverity(String severity) { this.severity = severity; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
}
