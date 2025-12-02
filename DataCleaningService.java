package com.example.dataquality.service;

import com.example.dataquality.dto.CleaningResponse;
import com.example.dataquality.model.CleaningResult;
import org.apache.spark.sql.Dataset;
import org.apache.spark.sql.Row;
import org.springframework.stereotype.Service;

import java.util.*;

import static org.apache.spark.sql.functions.*;

@Service
public class DataCleaningService {

    public CleaningResponse clean(Dataset<Row> df) {
        CleaningResponse response = new CleaningResponse();
        List<CleaningResult> operations = new ArrayList<>();

        int originalRowCount = (int) df.count();
        Dataset<Row> cleanedDf = df;

        // 1. Remove null rows
        CleaningResult nullRemoval = removeNullRows(cleanedDf);
        if (nullRemoval.getRemovedRowCount() > 0) {
            cleanedDf = cleanedDf.na().drop();
            operations.add(nullRemoval);
        }

        // 2. Remove duplicate rows
        CleaningResult duplicateRemoval = removeDuplicates(cleanedDf);
        if (duplicateRemoval.getRemovedRowCount() > 0) {
            cleanedDf = cleanedDf.distinct();
            operations.add(duplicateRemoval);
        }

        // 3. Clean string columns
        CleaningResult stringCleaning = cleanStringColumns(cleanedDf);
        if (stringCleaning.getModifiedRowCount() > 0) {
            cleanedDf = applyStringCleaning(cleanedDf);
            operations.add(stringCleaning);
        }

        // 4. Handle outliers in numeric columns
        CleaningResult outlierHandling = handleOutliers(cleanedDf);
        if (outlierHandling.getModifiedRowCount() > 0) {
            cleanedDf = applyOutlierHandling(cleanedDf);
            operations.add(outlierHandling);
        }

        // Prepare response
        List<String> cleanedRows = cleanedDf.toJSON().takeAsList(20);
        int finalRowCount = (int) cleanedDf.count();

        response.setCleanedRows(cleanedRows);
        response.setTotalProcessedRows(cleanedRows.size());
        response.setOriginalRowCount(originalRowCount);
        response.setOperations(operations);
        response.setTimestamp(System.currentTimeMillis());
        response.setMessage("Data cleaning completed successfully");

        return response;
    }

    private CleaningResult removeNullRows(Dataset<Row> df) {
        long originalCount = df.count();
        long nullRowCount = df.count() - df.na().drop().count();

        Map<String, Integer> stats = new HashMap<>();
        stats.put("rows_with_nulls", (int) nullRowCount);

        return new CleaningResult(
                "Remove Null Rows",
                (int) originalCount,
                (int) (originalCount - nullRowCount),
                (int) nullRowCount,
                0,
                (nullRowCount / (double) originalCount) * 100,
                stats,
                "Removed rows containing null values"
        );
    }

    private CleaningResult removeDuplicates(Dataset<Row> df) {
        long originalCount = df.count();
        long distinctCount = df.distinct().count();
        long duplicateCount = originalCount - distinctCount;

        Map<String, Integer> stats = new HashMap<>();
        stats.put("duplicate_rows", (int) duplicateCount);
        stats.put("unique_rows", (int) distinctCount);

        return new CleaningResult(
                "Remove Duplicates",
                (int) originalCount,
                (int) distinctCount,
                (int) duplicateCount,
                0,
                (duplicateCount / (double) originalCount) * 100,
                stats,
                "Removed duplicate rows"
        );
    }

    private CleaningResult cleanStringColumns(Dataset<Row> df) {
        int modifiedCount = 0;
        Map<String, Integer> stats = new HashMap<>();

        // Identify string columns
        List<String> stringColumns = new ArrayList<>();
        for (String column : df.columns()) {
            String dataType = df.schema().apply(column).dataType().toString();
            if (dataType.contains("String")) {
                stringColumns.add(column);
            }
        }

        // Count rows that need cleaning (whitespace, etc.)
        for (String column : stringColumns) {
            try {
                long needsCleaning = df.filter(
                        col(column).isNotNull().and(
                                col(column).rlike("^\\s+.*|.*\\s+$")
                        )
                ).count();

                modifiedCount += needsCleaning;
                stats.put(column + "_cleaned", (int) needsCleaning);
            } catch (Exception e) {
                System.err.println("Error cleaning column " + column + ": " + e.getMessage());
            }
        }

        return new CleaningResult(
                "Clean String Columns",
                (int) df.count(),
                (int) df.count(),
                0,
                modifiedCount,
                (modifiedCount / (double) df.count()) * 100,
                stats,
                "Cleaned string columns by trimming whitespace"
        );
    }

    private CleaningResult handleOutliers(Dataset<Row> df) {
        int modifiedCount = 0;
        Map<String, Integer> stats = new HashMap<>();

        // Identify numeric columns
        List<String> numericColumns = new ArrayList<>();
        for (String column : df.columns()) {
            String dataType = df.schema().apply(column).dataType().toString();
            if (dataType.contains("Integer") || dataType.contains("Long") ||
                    dataType.contains("Double") || dataType.contains("Float")) {
                numericColumns.add(column);
            }
        }

        // Count outliers using IQR method
        for (String column : numericColumns) {
            try {
                double[] quantiles = df.stat().approxQuantile(column, new double[]{0.25, 0.75}, 0.001);
                if (quantiles.length >= 2) {
                    double q1 = quantiles[0];
                    double q3 = quantiles[1];
                    double iqr = q3 - q1;
                    double lowerBound = q1 - 1.5 * iqr;
                    double upperBound = q3 + 1.5 * iqr;

                    long outlierCount = df.filter(
                            col(column).lt(lowerBound).or(col(column).gt(upperBound))
                    ).count();

                    modifiedCount += outlierCount;
                    stats.put(column + "_outliers", (int) outlierCount);
                }
            } catch (Exception e) {
                System.err.println("Error handling outliers for column " + column + ": " + e.getMessage());
            }
        }

        return new CleaningResult(
                "Handle Outliers",
                (int) df.count(),
                (int) df.count(),
                0,
                modifiedCount,
                (modifiedCount / (double) df.count()) * 100,
                stats,
                "Identified and flagged outliers using IQR method"
        );
    }

    private Dataset<Row> applyStringCleaning(Dataset<Row> df) {
        Dataset<Row> cleaned = df;

        for (String column : df.columns()) {
            String dataType = df.schema().apply(column).dataType().toString();
            if (dataType.contains("String")) {
                try {
                    cleaned = cleaned.withColumn(column,
                            trim(col(column)));
                } catch (Exception e) {
                    System.err.println("Error cleaning string column " + column + ": " + e.getMessage());
                }
            }
        }

        return cleaned;
    }

    private Dataset<Row> applyOutlierHandling(Dataset<Row> df) {
        Dataset<Row> cleaned = df;

        for (String column : df.columns()) {
            String dataType = df.schema().apply(column).dataType().toString();
            if (dataType.contains("Integer") || dataType.contains("Long") ||
                    dataType.contains("Double") || dataType.contains("Float")) {

                try {
                    double[] quantiles = df.stat().approxQuantile(column, new double[]{0.25, 0.75}, 0.001);
                    if (quantiles.length >= 2) {
                        double q1 = quantiles[0];
                        double q3 = quantiles[1];
                        double iqr = q3 - q1;
                        double lowerBound = q1 - 1.5 * iqr;
                        double upperBound = q3 + 1.5 * iqr;

                        // Cap outliers at bounds
                        cleaned = cleaned.withColumn(column,
                                when(col(column).lt(lowerBound), lowerBound)
                                        .when(col(column).gt(upperBound), upperBound)
                                        .otherwise(col(column))
                        );
                    }
                } catch (Exception e) {
                    System.err.println("Error handling outliers for column " + column + ": " + e.getMessage());
                }
            }
        }

        return cleaned;
    }
}
