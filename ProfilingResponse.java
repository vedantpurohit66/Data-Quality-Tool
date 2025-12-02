package com.example.dataquality.dto;

import com.example.dataquality.model.ColumnProfile;
import com.example.dataquality.model.DataQualityScore;
import java.util.Map;

public class ProfilingResponse {
    private Map<String, ColumnProfile> columns;
    private DataQualityScore qualityScore;
    private Map<String, Object> datasetInfo;
    private Map<String, Object> consistencyChecks;
    private Long timestamp;
    private String message;

    public ProfilingResponse() {}

    // Getters and Setters
    public Map<String, ColumnProfile> getColumns() { return columns; }
    public void setColumns(Map<String, ColumnProfile> columns) { this.columns = columns; }

    public DataQualityScore getQualityScore() { return qualityScore; }
    public void setQualityScore(DataQualityScore qualityScore) { this.qualityScore = qualityScore; }

    public Map<String, Object> getDatasetInfo() { return datasetInfo; }
    public void setDatasetInfo(Map<String, Object> datasetInfo) { this.datasetInfo = datasetInfo; }

    public Map<String, Object> getConsistencyChecks() { return consistencyChecks; }
    public void setConsistencyChecks(Map<String, Object> consistencyChecks) { this.consistencyChecks = consistencyChecks; }

    public Long getTimestamp() { return timestamp; }
    public void setTimestamp(Long timestamp) { this.timestamp = timestamp; }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
}
