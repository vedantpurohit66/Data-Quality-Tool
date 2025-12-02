package com.example.dataquality.service;

import com.example.dataquality.model.ColumnProfile;
import com.example.dataquality.model.DataQualityScore;
import org.apache.spark.sql.Dataset;
import org.apache.spark.sql.Row;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;
import java.util.regex.Pattern;

import static org.apache.spark.sql.functions.*;

@Service
public class DataProfilingService {

    // Email pattern
    private static final Pattern EMAIL_PATTERN = Pattern.compile(
            "^[a-zA-Z0-9_+&*-]+(?:\\.[a-zA-Z0-9_+&*-]+)*@(?:[a-zA-Z0-9-]+\\.)+[a-zA-Z]{2,7}$"
    );

    // Phone pattern (basic)
    private static final Pattern PHONE_PATTERN = Pattern.compile(
            "^[\\+]?[1-9]?[0-9]{7,15}$"
    );

    // URL pattern
    private static final Pattern URL_PATTERN = Pattern.compile(
            "^(https?|ftp|file)://[-a-zA-Z0-9+&@#/%?=~_|!:,.;]*[-a-zA-Z0-9+&@#/%=~_|]"
    );

    // Date pattern (basic)
    private static final Pattern DATE_PATTERN = Pattern.compile(
            "^\\d{4}-\\d{2}-\\d{2}|\\d{2}/\\d{2}/\\d{4}|\\d{2}-\\d{2}-\\d{4}$"
    );

    // Numeric pattern
    private static final Pattern NUMERIC_PATTERN = Pattern.compile(
            "^[+-]?\\d*\\.?\\d+([eE][+-]?\\d+)?$"
    );

    public Map<String, Object> profile(Dataset<Row> df) {
        Map<String, Object> result = new HashMap<>();

        // Basic dataset info
        Map<String, Object> datasetInfo = generateDatasetInfo(df);
        result.put("datasetInfo", datasetInfo);

        // Column profiling
        Map<String, ColumnProfile> columnProfiles = profileColumns(df);
        result.put("columns", columnProfiles);

        // Quality score calculation
        DataQualityScore qualityScore = calculateQualityScore(columnProfiles);
        result.put("qualityScore", qualityScore);

        // Consistency checks (optional, can be extended)
        Map<String, Object> consistencyChecks = performConsistencyChecks(df);
        result.put("consistencyChecks", consistencyChecks);

        result.put("timestamp", System.currentTimeMillis());
        result.put("message", "Data profiling completed successfully");

        return result;
    }

    private Map<String, Object> generateDatasetInfo(Dataset<Row> df) {
        Map<String, Object> info = new HashMap<>();

        long totalRows = df.count();
        int totalColumns = df.columns().length;
        info.put("totalRows", totalRows);
        info.put("totalColumns", totalColumns);
        info.put("profiledAt", LocalDateTime.now().toString());
        info.put("schemaHash", (long) df.schema().hashCode());

        int numericCols = 0, stringCols = 0, dateCols = 0, booleanCols = 0;

        for (String col : df.columns()) {
            String dataType = df.schema().apply(col).dataType().toString();
            if (dataType.contains("Integer") || dataType.contains("Long") ||
                    dataType.contains("Double") || dataType.contains("Float")) {
                numericCols++;
            } else if (dataType.contains("String")) {
                stringCols++;
            } else if (dataType.contains("Date") || dataType.contains("Timestamp")) {
                dateCols++;
            } else if (dataType.contains("Boolean")) {
                booleanCols++;
            }
        }

        info.put("numericColumns", numericCols);
        info.put("stringColumns", stringCols);
        info.put("dateColumns", dateCols);
        info.put("booleanColumns", booleanCols);

        return info;
    }

    private Map<String, ColumnProfile> profileColumns(Dataset<Row> df) {
        Map<String, ColumnProfile> profiles = new HashMap<>();

        for (String columnName : df.columns()) {
            ColumnProfile profile = profileColumn(df, columnName);
            profiles.put(columnName, profile);
        }

        return profiles;
    }

    private ColumnProfile profileColumn(Dataset<Row> df, String columnName) {
        ColumnProfile profile = new ColumnProfile();

        String dataType = df.schema().apply(columnName).dataType().toString();
        profile.setDataType(dataType);

        long totalCount = df.count();
        long nullCount = df.filter(col(columnName).isNull()).count();
        long distinctCount = df.select(columnName).distinct().count();

        profile.setNullCount((int) nullCount);
        profile.setDistinctCount((int) distinctCount);
        profile.setNullPct(nullCount / (double) totalCount);
        profile.setUniquenessPct(distinctCount / (double) totalCount);
        profile.setCompletenessScore(1.0 - (nullCount / (double) totalCount));

        long duplicateCount = totalCount - distinctCount;
        profile.setDuplicateCount((int) duplicateCount);
        profile.setDuplicatePct(duplicateCount / (double) totalCount);

        if (dataType.contains("String")) {
            profileStringColumn(df, columnName, profile);
        } else if (dataType.contains("Integer") || dataType.contains("Long") ||
                dataType.contains("Double") || dataType.contains("Float")) {
            profileNumericColumn(df, columnName, profile);

        }

        profile.setTopValues(getTopValues(df, columnName, 5));

        return profile;
    }

    private void profileStringColumn(Dataset<Row> df, String columnName, ColumnProfile profile) {
        long emptyCount = df.filter(col(columnName).equalTo("")).count();
        profile.setEmptyStringCount((int) emptyCount);

        Dataset<Row> nonNullDf = df.filter(col(columnName).isNotNull());
        Row lengthStats = nonNullDf.select(
                avg(length(col(columnName))).alias("mean_length"),
                stddev(length(col(columnName))).alias("stddev_length"),
                min(length(col(columnName))).alias("min_length"),
                max(length(col(columnName))).alias("max_length"),
                count(col(columnName)).alias("count_length")
        ).first();

        if (lengthStats != null) {
            profile.setLengthMean(safeGetDouble(lengthStats, 0));
            profile.setLengthStddev(safeGetDouble(lengthStats, 1));
            profile.setLengthMin(safeGetDouble(lengthStats, 2));
            profile.setLengthMax(safeGetDouble(lengthStats, 3));
            profile.setLengthCount(safeGetDouble(lengthStats, 4));
        }

        Map<String, ColumnProfile.PatternInfo> patterns = analyzePatterns(df, columnName);
        profile.setPatterns(patterns);
    }

    private void profileNumericColumn(Dataset<Row> df, String columnName, ColumnProfile profile) {
        Dataset<Row> nonNullDf = df.filter(col(columnName).isNotNull());

        Row stats = nonNullDf.select(
                avg(col(columnName)).alias("mean"),
                stddev(col(columnName)).alias("stddev"),
                min(col(columnName)).alias("min"),
                max(col(columnName)).alias("max"),
                count(col(columnName)).alias("count")
        ).first();

        if (stats != null) {
            profile.setMean(safeGetDouble(stats, 0));
            profile.setAverage(safeGetDouble(stats, 0));
            profile.setStddev(safeGetDouble(stats, 1));
            profile.setMin(safeGetDouble(stats, 2));
            profile.setMax(safeGetDouble(stats, 3));
            profile.setCount(safeGetDouble(stats, 4));
        }

        try {
            double[] quantiles = nonNullDf.stat().approxQuantile(columnName,
                    new double[]{0.25, 0.5, 0.75, 0.95, 0.99}, 0.001);

            if (quantiles != null && quantiles.length >= 5) {
                double q25 = quantiles[0];
                double median = quantiles[1];
                double q75 = quantiles[2];
                double p95 = quantiles[3];
                double p99 = quantiles[4];

                profile.setQ25(q25);
                profile.setMedian(median);
                profile.setQ75(q75);
                profile.setP95(p95);
                profile.setP99(p99);
                profile.setIqr(q75 - q25);
            }
        } catch (Exception e) {
            System.err.println("Error calculating quantiles for column " + columnName + ": " + e.getMessage());
        }

        if (profile.getQ25() != null && profile.getQ75() != null) {
            double iqr = profile.getIqr();
            double lowerBound = profile.getQ25() - 1.5 * iqr;
            double upperBound = profile.getQ75() + 1.5 * iqr;

            profile.setOutlierLowerBound(lowerBound);
            profile.setOutlierUpperBound(upperBound);

            long outlierCount = nonNullDf.filter(
                    col(columnName).lt(lowerBound).or(col(columnName).gt(upperBound))
            ).count();

            profile.setOutlierCount((int) outlierCount);
            profile.setOutlierPercentage(outlierCount / (double) nonNullDf.count());
        }
    }

    private Double safeGetDouble(Row row, int index) {
        try {
            Object value = row.get(index);
            if (value == null) return null;
            if (value instanceof Double) return (Double) value;
            if (value instanceof Number) return ((Number) value).doubleValue();
            return null;
        } catch (Exception e) {
            return null;
        }
    }

    private List<ColumnProfile.ValueFrequency> getTopValues(Dataset<Row> df, String columnName, int limit) {
        List<ColumnProfile.ValueFrequency> topValues = new ArrayList<>();
        try {
            Dataset<Row> valueCounts = df.filter(col(columnName).isNotNull())
                    .groupBy(col(columnName))
                    .count()
                    .orderBy(desc("count"))
                    .limit(limit);

            List<Row> rows = valueCounts.collectAsList();
            long totalNonNull = df.filter(col(columnName).isNotNull()).count();

            for (Row row : rows) {
                Object value = row.get(0);
                long count = row.getLong(1);
                double percentage = count / (double) totalNonNull;

                topValues.add(new ColumnProfile.ValueFrequency(value, (int) count, percentage));
            }
        } catch (Exception e) {
            System.err.println("Error getting top values for column " + columnName + ": " + e.getMessage());
        }
        return topValues;
    }

    private Map<String, ColumnProfile.PatternInfo> analyzePatterns(Dataset<Row> df, String columnName) {
        Map<String, ColumnProfile.PatternInfo> patterns = new HashMap<>();
        try {
            long totalNonNull = df.filter(col(columnName).isNotNull()).count();

            long emailCount = df.filter(col(columnName).rlike(EMAIL_PATTERN.pattern())).count();
            patterns.put("emailPattern", new ColumnProfile.PatternInfo(emailCount / (double) totalNonNull, (int) emailCount));

            long phoneCount = df.filter(col(columnName).rlike(PHONE_PATTERN.pattern())).count();
            patterns.put("phonePattern", new ColumnProfile.PatternInfo(phoneCount / (double) totalNonNull, (int) phoneCount));

            long urlCount = df.filter(col(columnName).rlike(URL_PATTERN.pattern())).count();
            patterns.put("urlPattern", new ColumnProfile.PatternInfo(urlCount / (double) totalNonNull, (int) urlCount));

            long dateCount = df.filter(col(columnName).rlike(DATE_PATTERN.pattern())).count();
            patterns.put("datePattern", new ColumnProfile.PatternInfo(dateCount / (double) totalNonNull, (int) dateCount));

            long numericCount = df.filter(col(columnName).rlike(NUMERIC_PATTERN.pattern())).count();
            patterns.put("numericPattern", new ColumnProfile.PatternInfo(numericCount / (double) totalNonNull, (int) numericCount));

        } catch (Exception e) {
            System.err.println("Error analyzing patterns for column " + columnName + ": " + e.getMessage());
        }
        return patterns;
    }

    private DataQualityScore calculateQualityScore(Map<String, ColumnProfile> profiles) {
        double totalCompleteness = 0.0;
        double totalUniqueness = 0.0;
        int columnCount = profiles.size();

        for (ColumnProfile profile : profiles.values()) {
            totalCompleteness += profile.getCompletenessScore();
            totalUniqueness += profile.getUniquenessPct();
        }

        double completenessScore = columnCount > 0 ? totalCompleteness / columnCount : 0.0;
        double uniquenessScore = columnCount > 0 ? totalUniqueness / columnCount : 0.0;
        double consistencyScore = 1.0; // Placeholder

        double overallScore = (completenessScore + uniquenessScore + consistencyScore) / 3.0;

        String grading;
        if (overallScore >= 0.9) grading = "Excellent";
        else if (overallScore >= 0.7) grading = "Good";
        else if (overallScore >= 0.5) grading = "Fair";
        else grading = "Poor";

        return new DataQualityScore(overallScore, completenessScore,
                uniquenessScore, consistencyScore, grading);
    }

    private Map<String, Object> performConsistencyChecks(Dataset<Row> df) {
        Map<String, Object> checks = new HashMap<>();
        // Placeholder for cross-column or dataset consistency checks
        return checks;
    }
}
