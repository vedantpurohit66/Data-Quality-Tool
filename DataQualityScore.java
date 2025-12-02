package com.example.dataquality.model;

public class DataQualityScore {
    private Double overallScore;
    private Double completenessScore;
    private Double uniquenessScore;
    private Double consistencyScore;
    private String grading;

    public DataQualityScore() {}

    public DataQualityScore(Double overallScore, Double completenessScore,
                            Double uniquenessScore, Double consistencyScore, String grading) {
        this.overallScore = overallScore;
        this.completenessScore = completenessScore;
        this.uniquenessScore = uniquenessScore;
        this.consistencyScore = consistencyScore;
        this.grading = grading;
    }

    // Getters and Setters
    public Double getOverallScore() { return overallScore; }
    public void setOverallScore(Double overallScore) { this.overallScore = overallScore; }

    public Double getCompletenessScore() { return completenessScore; }
    public void setCompletenessScore(Double completenessScore) { this.completenessScore = completenessScore; }

    public Double getUniquenessScore() { return uniquenessScore; }
    public void setUniquenessScore(Double uniquenessScore) { this.uniquenessScore = uniquenessScore; }

    public Double getConsistencyScore() { return consistencyScore; }
    public void setConsistencyScore(Double consistencyScore) { this.consistencyScore = consistencyScore; }

    public String getGrading() { return grading; }
    public void setGrading(String grading) { this.grading = grading; }
}
