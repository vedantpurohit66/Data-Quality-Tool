package com.example.dataquality.dto;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotEmpty;
import java.util.List;

public class ValidationRequest {
    @NotBlank(message = "File path is required")
    private String filePath;

    @NotEmpty(message = "At least one validation rule is required")
    private List<ValidationRule> rules;

    public ValidationRequest() {}

    public ValidationRequest(String filePath, List<ValidationRule> rules) {
        this.filePath = filePath;
        this.rules = rules;
    }

    public String getFilePath() { return filePath; }
    public void setFilePath(String filePath) { this.filePath = filePath; }

    public List<ValidationRule> getRules() { return rules; }
    public void setRules(List<ValidationRule> rules) { this.rules = rules; }
}
