package com.example.dataquality.dto;

import com.example.dataquality.model.CleaningResult;
import java.util.List;

public class CleaningResponse {
    private List<String> cleanedRows;
    private Integer totalProcessedRows;
    private Integer originalRowCount;
    private Long timestamp;
    private List<CleaningResult> operations;
    private String message;

    public CleaningResponse() {}

    // Getters and Setters
    public List<String> getCleanedRows() { return cleanedRows; }
    public void setCleanedRows(List<String> cleanedRows) { this.cleanedRows = cleanedRows; }

    public Integer getTotalProcessedRows() { return totalProcessedRows; }
    public void setTotalProcessedRows(Integer totalProcessedRows) { this.totalProcessedRows = totalProcessedRows; }

    public Integer getOriginalRowCount() { return originalRowCount; }
    public void setOriginalRowCount(Integer originalRowCount) { this.originalRowCount = originalRowCount; }

    public Long getTimestamp() { return timestamp; }
    public void setTimestamp(Long timestamp) { this.timestamp = timestamp; }

    public List<CleaningResult> getOperations() { return operations; }
    public void setOperations(List<CleaningResult> operations) { this.operations = operations; }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
}
