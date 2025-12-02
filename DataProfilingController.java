package com.example.dataquality.controller;

import com.example.dataquality.dto.FilePathRequest;
import com.example.dataquality.service.DataProfilingService;
import com.example.dataquality.service.DataQualityMetricsService;
import io.micrometer.core.instrument.Timer;
import org.apache.spark.sql.Dataset;
import org.apache.spark.sql.Row;
import org.apache.spark.sql.SparkSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.Map;
import java.util.HashMap;

@RestController
@RequestMapping("/api/profiling")
@CrossOrigin(origins = "*")
public class DataProfilingController {

    private final SparkSession sparkSession;
    private final DataProfilingService profilingService;
    private final DataQualityMetricsService metricsService;

    @Autowired
    public DataProfilingController(SparkSession sparkSession,
                                   DataProfilingService profilingService,
                                   DataQualityMetricsService metricsService) {
        this.sparkSession = sparkSession;
        this.profilingService = profilingService;
        this.metricsService = metricsService;
    }

    @PostMapping("/profile")
    public ResponseEntity<?> profile(@Valid @RequestBody FilePathRequest request) {
        Timer.Sample sample = metricsService.startProfilingTimer();

        try {
            metricsService.incrementProfilingRequests();

            Dataset<Row> df = sparkSession.read()
                    .format("csv")
                    .option("header", "true")
                    .option("inferSchema", "true")
                    .load(request.getFilePath());

            Map<String, Object> profilingResults = profilingService.profile(df);

            String datasetName = extractDatasetName(request.getFilePath());
            metricsService.recordDataProfilingMetrics(datasetName, profilingResults);

            return ResponseEntity.ok(profilingResults);

        } catch (Exception e) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("error", "Error processing profiling request");
            errorResponse.put("message", e.getMessage());
            errorResponse.put("timestamp", System.currentTimeMillis());

            return ResponseEntity.internalServerError().body(errorResponse);
        } finally {
            metricsService.recordProfilingTime(sample);
        }
    }

    @GetMapping("/health")
    public ResponseEntity<?> health() {
        Map<String, Object> response = new HashMap<>();
        response.put("status", "UP");
        response.put("service", "data-profiling-api");
        response.put("timestamp", System.currentTimeMillis());

        return ResponseEntity.ok(response);
    }

    private String extractDatasetName(String filePath) {
        try {
            String fileName = filePath.substring(filePath.lastIndexOf('/') + 1);
            if (fileName.contains(".")) {
                fileName = fileName.substring(0, fileName.lastIndexOf('.'));
            }
            return fileName.replaceAll("[^a-zA-Z0-9_-]", "_");
        } catch (Exception e) {
            return "unknown_dataset";
        }
    }
}
