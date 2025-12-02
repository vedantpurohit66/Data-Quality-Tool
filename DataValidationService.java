package com.example.dataquality.service;

import com.example.dataquality.dto.ValidationRequest;
import com.example.dataquality.dto.ValidationResponse;
import com.example.dataquality.dto.ValidationRule;
import com.example.dataquality.model.ValidationResult;
import org.apache.spark.sql.Dataset;
import org.apache.spark.sql.Row;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.regex.Pattern;

import static org.apache.spark.sql.functions.*;

@Service
public class DataValidationService {

    public ValidationResponse validate(Dataset<Row> df, List<ValidationRule> rules) {
        List<ValidationResult> results = new ArrayList<>();

        for (ValidationRule rule : rules) {
            ValidationResult result = executeValidationRule(df, rule);
            results.add(result);
        }

        // Calculate overall statistics
        int totalRules = results.size();
        long passedRules = results.stream().mapToLong(r -> r.getPassed() ? 1 : 0).sum();
        int failedRules = totalRules - (int) passedRules;
        double overallScore = totalRules > 0 ? (passedRules / (double) totalRules) * 100 : 0.0;
        boolean overallPassed = overallScore >= 70.0; // 70% threshold

        ValidationResponse response = new ValidationResponse();
        response.setOverallPassed(overallPassed);
        response.setTotalRules(totalRules);
        response.setPassedRules((int) passedRules);
        response.setFailedRules(failedRules);
        response.setOverallScore(overallScore);
        response.setResults(results);
        response.setTimestamp(System.currentTimeMillis());
        response.setMessage("Validation completed");

        return response;
    }

    private ValidationResult executeValidationRule(Dataset<Row> df, ValidationRule rule) {
        String ruleType = rule.getRuleType() != null ? rule.getRuleType().toUpperCase() : "";

        switch (ruleType) {
            case "NOT_NULL":
                return validateNotNull(df, rule);
            case "UNIQUE":
                return validateUnique(df, rule);
            case "RANGE":
                return validateRange(df, rule);
            case "PATTERN":
                return validatePattern(df, rule);
            case "CUSTOM":
                return validateCustom(df, rule);
            default:
                return createErrorResult(rule, "Unknown rule type: " + rule.getRuleType());
        }
    }

    private ValidationResult validateNotNull(Dataset<Row> df, ValidationRule rule) {
        String column = rule.getColumn();

        if (column == null || !Arrays.asList(df.columns()).contains(column)) {
            return createErrorResult(rule, "Column '" + column + "' not found");
        }

        try {
            long totalRows = df.count();
            long nullRows = df.filter(col(column).isNull()).count();
            long violationCount = nullRows;
            double violationPercentage = totalRows > 0 ? (violationCount / (double) totalRows) * 100 : 0.0;

            boolean passed = violationCount == 0;
            String message = passed ?
                    "All values in column '" + column + "' are non-null" :
                    "Found " + violationCount + " null values in column '" + column + "'";

            List<Map<String, Object>> examples = getViolationExamples(df, col(column).isNull(), 5);

            return new ValidationResult(
                    rule.getRuleName(),
                    rule.getRuleType(),
                    passed,
                    message,
                    (int) violationCount,
                    violationPercentage,
                    examples,
                    rule.getSeverity() != null ? rule.getSeverity() : "ERROR"
            );
        } catch (Exception e) {
            return createErrorResult(rule, "Error validating NOT_NULL rule: " + e.getMessage());
        }
    }

    private ValidationResult validateUnique(Dataset<Row> df, ValidationRule rule) {
        String column = rule.getColumn();

        if (column == null || !Arrays.asList(df.columns()).contains(column)) {
            return createErrorResult(rule, "Column '" + column + "' not found");
        }

        try {
            long totalRows = df.count();
            long distinctRows = df.select(column).distinct().count();
            long violationCount = totalRows - distinctRows;
            double violationPercentage = totalRows > 0 ? (violationCount / (double) totalRows) * 100 : 0.0;

            boolean passed = violationCount == 0;
            String message = passed ?
                    "All values in column '" + column + "' are unique" :
                    "Found " + violationCount + " duplicate values in column '" + column + "'";

            // Get duplicate examples
            List<Map<String, Object>> examples = new ArrayList<>();
            try {
                Dataset<Row> duplicates = df.groupBy(col(column)).count()
                        .filter(col("count").gt(1))
                        .limit(5);

                for (Row row : duplicates.collectAsList()) {
                    Map<String, Object> example = new HashMap<>();
                    example.put(column, row.get(0));
                    example.put("count", row.getLong(1));
                    examples.add(example);
                }
            } catch (Exception e) {
                System.err.println("Error getting duplicate examples: " + e.getMessage());
            }

            return new ValidationResult(
                    rule.getRuleName(),
                    rule.getRuleType(),
                    passed,
                    message,
                    (int) violationCount,
                    violationPercentage,
                    examples,
                    rule.getSeverity() != null ? rule.getSeverity() : "ERROR"
            );
        } catch (Exception e) {
            return createErrorResult(rule, "Error validating UNIQUE rule: " + e.getMessage());
        }
    }

    private ValidationResult validateRange(Dataset<Row> df, ValidationRule rule) {
        String column = rule.getColumn();
        Map<String, Object> params = rule.getParameters();

        if (column == null || !Arrays.asList(df.columns()).contains(column)) {
            return createErrorResult(rule, "Column '" + column + "' not found");
        }

        if (params == null || (!params.containsKey("min") && !params.containsKey("max"))) {
            return createErrorResult(rule, "Range validation requires 'min' and/or 'max' parameters");
        }

        try {
            org.apache.spark.sql.Column condition = lit(true);

            if (params.containsKey("min")) {
                double minVal = ((Number) params.get("min")).doubleValue();
                condition = condition.and(col(column).geq(minVal));
            }

            if (params.containsKey("max")) {
                double maxVal = ((Number) params.get("max")).doubleValue();
                condition = condition.and(col(column).leq(maxVal));
            }

            long totalRows = df.count();
            long validRows = df.filter(condition).count();
            long violationCount = totalRows - validRows;
            double violationPercentage = totalRows > 0 ? (violationCount / (double) totalRows) * 100 : 0.0;

            boolean passed = violationCount == 0;
            String message = passed ?
                    "All values in column '" + column + "' are within specified range" :
                    "Found " + violationCount + " values outside the specified range in column '" + column + "'";

            List<Map<String, Object>> examples = getViolationExamples(df, not(condition), 5);

            return new ValidationResult(
                    rule.getRuleName(),
                    rule.getRuleType(),
                    passed,
                    message,
                    (int) violationCount,
                    violationPercentage,
                    examples,
                    rule.getSeverity() != null ? rule.getSeverity() : "WARNING"
            );
        } catch (Exception e) {
            return createErrorResult(rule, "Error validating RANGE rule: " + e.getMessage());
        }
    }

    private ValidationResult validatePattern(Dataset<Row> df, ValidationRule rule) {
        String column = rule.getColumn();
        Map<String, Object> params = rule.getParameters();

        if (column == null || !Arrays.asList(df.columns()).contains(column)) {
            return createErrorResult(rule, "Column '" + column + "' not found");
        }

        if (params == null || !params.containsKey("pattern")) {
            return createErrorResult(rule, "Pattern validation requires 'pattern' parameter");
        }

        String pattern = params.get("pattern").toString();

        try {
            // Validate pattern syntax
            Pattern.compile(pattern);

            long totalRows = df.filter(col(column).isNotNull()).count();
            long validRows = df.filter(col(column).rlike(pattern)).count();
            long violationCount = totalRows - validRows;
            double violationPercentage = totalRows > 0 ? (violationCount / (double) totalRows) * 100 : 0.0;

            boolean passed = violationCount == 0;
            String message = passed ?
                    "All values in column '" + column + "' match the specified pattern" :
                    "Found " + violationCount + " values that don't match pattern in column '" + column + "'";

            List<Map<String, Object>> examples = getViolationExamples(df,
                    col(column).isNotNull().and(not(col(column).rlike(pattern))), 5);

            return new ValidationResult(
                    rule.getRuleName(),
                    rule.getRuleType(),
                    passed,
                    message,
                    (int) violationCount,
                    violationPercentage,
                    examples,
                    rule.getSeverity() != null ? rule.getSeverity() : "WARNING"
            );

        } catch (Exception e) {
            return createErrorResult(rule, "Invalid regex pattern or error validating: " + e.getMessage());
        }
    }

    private ValidationResult validateCustom(Dataset<Row> df, ValidationRule rule) {
        // Placeholder for custom validation logic
        return createErrorResult(rule, "Custom validation not implemented yet");
    }

    private ValidationResult createErrorResult(ValidationRule rule, String errorMessage) {
        return new ValidationResult(
                rule.getRuleName(),
                rule.getRuleType(),
                false,
                errorMessage,
                0,
                0.0,
                new ArrayList<>(),
                "ERROR"
        );
    }

    private List<Map<String, Object>> getViolationExamples(Dataset<Row> df,
                                                           org.apache.spark.sql.Column condition,
                                                           int limit) {
        List<Map<String, Object>> examples = new ArrayList<>();

        try {
            List<Row> violations = df.filter(condition).limit(limit).collectAsList();

            for (Row row : violations) {
                Map<String, Object> example = new HashMap<>();
                for (int i = 0; i < df.columns().length; i++) {
                    example.put(df.columns()[i], row.get(i));
                }
                examples.add(example);
            }
        } catch (Exception e) {
            System.err.println("Error getting violation examples: " + e.getMessage());
        }

        return examples;
    }
}
