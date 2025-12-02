package com.example.dataquality.model;

import com.fasterxml.jackson.annotation.JsonInclude;
import java.util.List;
import java.util.Map;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class ColumnProfile {
    private String dataType;
    private Double nullPct;
    private Double uniquenessPct;
    private Double completenessScore;
    private Integer nullCount;
    private Integer distinctCount;
    private Integer duplicateCount;
    private Double duplicatePct;
    private Integer emptyStringCount;

    // Numeric column statistics
    private Double mean;
    private Double stddev;
    private Double min;
    private Double max;
    private Double median;
    private Double q25;
    private Double q75;
    private Double iqr;
    private Double p95;
    private Double p99;
    private Double average;
    private Double count;
    private Integer outlierCount;
    private Double outlierPercentage;
    private Double outlierLowerBound;
    private Double outlierUpperBound;

    // String column statistics
    private Double lengthMean;
    private Double lengthStddev;
    private Double lengthMin;
    private Double lengthMax;
    private Double lengthCount;

    // Pattern analysis
    private Map<String, PatternInfo> patterns;

    // Top values
    private List<ValueFrequency> topValues;

    public ColumnProfile() {}

    // All Getters and Setters
    public String getDataType() { return dataType; }
    public void setDataType(String dataType) { this.dataType = dataType; }

    public Double getNullPct() { return nullPct; }
    public void setNullPct(Double nullPct) { this.nullPct = nullPct; }

    public Double getUniquenessPct() { return uniquenessPct; }
    public void setUniquenessPct(Double uniquenessPct) { this.uniquenessPct = uniquenessPct; }

    public Double getCompletenessScore() { return completenessScore; }
    public void setCompletenessScore(Double completenessScore) { this.completenessScore = completenessScore; }

    public Integer getNullCount() { return nullCount; }
    public void setNullCount(Integer nullCount) { this.nullCount = nullCount; }

    public Integer getDistinctCount() { return distinctCount; }
    public void setDistinctCount(Integer distinctCount) { this.distinctCount = distinctCount; }

    public Integer getDuplicateCount() { return duplicateCount; }
    public void setDuplicateCount(Integer duplicateCount) { this.duplicateCount = duplicateCount; }

    public Double getDuplicatePct() { return duplicatePct; }
    public void setDuplicatePct(Double duplicatePct) { this.duplicatePct = duplicatePct; }

    public Integer getEmptyStringCount() { return emptyStringCount; }
    public void setEmptyStringCount(Integer emptyStringCount) { this.emptyStringCount = emptyStringCount; }

    // Numeric getters/setters
    public Double getMean() { return mean; }
    public void setMean(Double mean) { this.mean = mean; }

    public Double getStddev() { return stddev; }
    public void setStddev(Double stddev) { this.stddev = stddev; }

    public Double getMin() { return min; }
    public void setMin(Double min) { this.min = min; }

    public Double getMax() { return max; }
    public void setMax(Double max) { this.max = max; }

    public Double getMedian() { return median; }
    public void setMedian(Double median) { this.median = median; }

    public Double getQ25() { return q25; }
    public void setQ25(Double q25) { this.q25 = q25; }

    public Double getQ75() { return q75; }
    public void setQ75(Double q75) { this.q75 = q75; }

    public Double getIqr() { return iqr; }
    public void setIqr(Double iqr) { this.iqr = iqr; }

    public Double getP95() { return p95; }
    public void setP95(Double p95) { this.p95 = p95; }

    public Double getP99() { return p99; }
    public void setP99(Double p99) { this.p99 = p99; }

    public Double getAverage() { return average; }
    public void setAverage(Double average) { this.average = average; }

    public Double getCount() { return count; }
    public void setCount(Double count) { this.count = count; }

    public Integer getOutlierCount() { return outlierCount; }
    public void setOutlierCount(Integer outlierCount) { this.outlierCount = outlierCount; }

    public Double getOutlierPercentage() { return outlierPercentage; }
    public void setOutlierPercentage(Double outlierPercentage) { this.outlierPercentage = outlierPercentage; }

    public Double getOutlierLowerBound() { return outlierLowerBound; }
    public void setOutlierLowerBound(Double outlierLowerBound) { this.outlierLowerBound = outlierLowerBound; }

    public Double getOutlierUpperBound() { return outlierUpperBound; }
    public void setOutlierUpperBound(Double outlierUpperBound) { this.outlierUpperBound = outlierUpperBound; }

    // String getters/setters
    public Double getLengthMean() { return lengthMean; }
    public void setLengthMean(Double lengthMean) { this.lengthMean = lengthMean; }

    public Double getLengthStddev() { return lengthStddev; }
    public void setLengthStddev(Double lengthStddev) { this.lengthStddev = lengthStddev; }

    public Double getLengthMin() { return lengthMin; }
    public void setLengthMin(Double lengthMin) { this.lengthMin = lengthMin; }

    public Double getLengthMax() { return lengthMax; }
    public void setLengthMax(Double lengthMax) { this.lengthMax = lengthMax; }

    public Double getLengthCount() { return lengthCount; }
    public void setLengthCount(Double lengthCount) { this.lengthCount = lengthCount; }

    public Map<String, PatternInfo> getPatterns() { return patterns; }
    public void setPatterns(Map<String, PatternInfo> patterns) { this.patterns = patterns; }

    public List<ValueFrequency> getTopValues() { return topValues; }
    public void setTopValues(List<ValueFrequency> topValues) { this.topValues = topValues; }

    // Inner classes
    public static class PatternInfo {
        private Double percentage;
        private Integer count;

        public PatternInfo() {}

        public PatternInfo(Double percentage, Integer count) {
            this.percentage = percentage;
            this.count = count;
        }

        public Double getPercentage() { return percentage; }
        public void setPercentage(Double percentage) { this.percentage = percentage; }

        public Integer getCount() { return count; }
        public void setCount(Integer count) { this.count = count; }
    }

    public static class ValueFrequency {
        private Object value;
        private Integer count;
        private Double percentage;

        public ValueFrequency() {}

        public ValueFrequency(Object value, Integer count, Double percentage) {
            this.value = value;
            this.count = count;
            this.percentage = percentage;
        }

        public Object getValue() { return value; }
        public void setValue(Object value) { this.value = value; }

        public Integer getCount() { return count; }
        public void setCount(Integer count) { this.count = count; }

        public Double getPercentage() { return percentage; }
        public void setPercentage(Double percentage) { this.percentage = percentage; }
    }
}
