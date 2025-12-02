package com.example.dataquality.controller;

import com.example.dataquality.dto.CleaningResponse;
import com.example.dataquality.dto.FilePathRequest;
import com.example.dataquality.service.DataCleaningService;
import com.example.dataquality.service.DataQualityMetricsService;
import io.micrometer.core.instrument.Timer;
import org.apache.spark.sql.Dataset;
import org.apache.spark.sql.Row;
import org.apache.spark.sql.SparkSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/cleaning")
@CrossOrigin(origins = "*")
public class DataCleaningController {

    private final SparkSession sparkSession;
    private final DataCleaningService cleaningService;
    private final DataQualityMetricsService metricsService;

    @Autowired
    public DataCleaningController(SparkSession sparkSession,
                                  DataCleaningService cleaningService,
                                  DataQualityMetricsService metricsService) {
        this.sparkSession = sparkSession;
        this.cleaningService = cleaningService;
        this.metricsService = metricsService;
    }

    @PostMapping("/clean")
    public ResponseEntity<?> clean(@Valid @RequestBody FilePathRequest request) {
        Timer.Sample sample = metricsService.startCleaningTimer();

        try {
            metricsService.incrementCleaningRequests();

            Dataset<Row> df = sparkSession.read()
                    .format("csv")
                    .option("header", "true")
                    .option("inferSchema", "true")
                    .load(request.getFilePath());

            CleaningResponse response = cleaningService.clean(df);

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("error", "Error processing cleaning request");
            errorResponse.put("message", e.getMessage());
            errorResponse.put("timestamp", System.currentTimeMillis());

            return ResponseEntity.internalServerError().body(errorResponse);
        } finally {
            metricsService.recordCleaningTime(sample);
        }
    }

    @GetMapping("/health")
    public ResponseEntity<?> health() {
        Map<String, Object> response = new HashMap<>();
        response.put("status", "UP");
        response.put("service", "data-cleaning-api");
        response.put("timestamp", System.currentTimeMillis());

        return ResponseEntity.ok(response);
    }
}
