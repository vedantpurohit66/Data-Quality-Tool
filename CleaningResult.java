package com.example.dataquality.model;

import java.util.Map;

public class CleaningResult {
    private String operation;
    private Integer originalRowCount;
    private Integer cleanedRowCount;
    private Integer removedRowCount;
    private Integer modifiedRowCount;
    private Double cleaningPercentage;
    private Map<String, Integer> cleaningStats;
    private String message;

    public CleaningResult() {}

    public CleaningResult(String operation, Integer originalRowCount, Integer cleanedRowCount,
                          Integer removedRowCount, Integer modifiedRowCount, Double cleaningPercentage,
                          Map<String, Integer> cleaningStats, String message) {
        this.operation = operation;
        this.originalRowCount = originalRowCount;
        this.cleanedRowCount = cleanedRowCount;
        this.removedRowCount = removedRowCount;
        this.modifiedRowCount = modifiedRowCount;
        this.cleaningPercentage = cleaningPercentage;
        this.cleaningStats = cleaningStats;
        this.message = message;
    }

    // Getters and Setters
    public String getOperation() { return operation; }
    public void setOperation(String operation) { this.operation = operation; }

    public Integer getOriginalRowCount() { return originalRowCount; }
    public void setOriginalRowCount(Integer originalRowCount) { this.originalRowCount = originalRowCount; }

    public Integer getCleanedRowCount() { return cleanedRowCount; }
    public void setCleanedRowCount(Integer cleanedRowCount) { this.cleanedRowCount = cleanedRowCount; }

    public Integer getRemovedRowCount() { return removedRowCount; }
    public void setRemovedRowCount(Integer removedRowCount) { this.removedRowCount = removedRowCount; }

    public Integer getModifiedRowCount() { return modifiedRowCount; }
    public void setModifiedRowCount(Integer modifiedRowCount) { this.modifiedRowCount = modifiedRowCount; }

    public Double getCleaningPercentage() { return cleaningPercentage; }
    public void setCleaningPercentage(Double cleaningPercentage) { this.cleaningPercentage = cleaningPercentage; }

    public Map<String, Integer> getCleaningStats() { return cleaningStats; }
    public void setCleaningStats(Map<String, Integer> cleaningStats) { this.cleaningStats = cleaningStats; }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
}
